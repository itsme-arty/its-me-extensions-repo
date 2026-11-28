"""Generate the It's Me repo (index.pb, index.json, index.min.json) for the built Kagane extension.

Usage: make-repo.py <kagane_build_dir> <signing_cert_sha256> [--with-jar] [--replace-apk]

--with-jar     also publish the signed .jar and list it in the index (off by default)
--replace-apk  overwrite an APK that is already published under the same version
"""

import argparse
import gzip
import json
import shutil
import sys
from pathlib import Path

from google.protobuf import json_format

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "scripts"))
import index_pb2  # noqa: E402

BASE_URL = "https://raw.githubusercontent.com/itsme-arty/its-me-extensions-repo/main/repo"
REPO_DIR = ROOT / "repo"

parser = argparse.ArgumentParser()
parser.add_argument("build", type=Path)
parser.add_argument("signing_key")
parser.add_argument("--with-jar", action="store_true")
parser.add_argument("--replace-apk", action="store_true")
args = parser.parse_args()

info = json.loads((args.build / "keiyoushi-source-info.json").read_text())
apk = next((args.build / "outputs/apk/release").glob("*.apk"))
pkg = info["packageName"]
jar = None
if args.with_jar:
    jar = next((args.build / "outputs/jar/release").glob(f"{apk.stem}.jar"), None)
    if jar is None:
        sys.exit(f"--with-jar given but {apk.stem}.jar was not built")

apk_dir, icon_dir = REPO_DIR / "apk", REPO_DIR / "icon"
apk_dir.mkdir(parents=True, exist_ok=True)
icon_dir.mkdir(parents=True, exist_ok=True)

# Keep only the files for the current version
keep = {apk.name} | ({jar.name} if jar else set())
for old in apk_dir.iterdir():
    if old.name not in keep:
        old.unlink()

target = apk_dir / apk.name
if args.replace_apk or not target.exists():
    shutil.copy(apk, target)
    print("published", apk.name)
else:
    print("kept the already published", apk.name, "(bump versionCode to publish a new build)")
if jar:
    shutil.copy(jar, apk_dir / jar.name)
shutil.copy(ROOT / "src/all/kagane/res/mipmap-xhdpi/ic_launcher.png", icon_dir / f"{pkg}.png")

resources = index_pb2.Resources(
    apkUrl=f"{BASE_URL}/apk/{apk.name}",
    iconUrl=f"{BASE_URL}/icon/{pkg}.png",
)
if jar:
    resources.jarUrl = f"{BASE_URL}/apk/{jar.name}"

ext = index_pb2.Extension(
    name=info["name"],
    packageName=pkg,
    resources=resources,
    extensionLib=info["extensionLib"],
    versionCode=info["versionCode"],
    versionName=info["versionName"],
    contentWarning=info["contentWarning"],
    sources=[
        index_pb2.Source(
            id=int(s["id"]),
            name=s["name"],
            language=s["lang"],
            homeUrl=s["baseUrl"],
            mirrorUrls=s.get("mirrorUrls", []),
        )
        for s in info["sources"]
    ],
)

index = index_pb2.Index(
    name="It's Me",
    badgeLabel="ME",
    signingKey=args.signing_key,
    contact=index_pb2.Contact(website="https://github.com/itsme-arty/its-me-extensions-repo"),
    extensionList=index_pb2.ExtensionList(extensions=[ext]),
)

(REPO_DIR / "index.json").write_text(
    json_format.MessageToJson(index, always_print_fields_with_no_presence=False, preserving_proto_field_name=True) + "\n"
)
pb = bytearray(gzip.compress(index.SerializeToString(deterministic=True), mtime=0))
pb[9] = 255  # fixed OS byte, so every Python version writes identical bytes
(REPO_DIR / "index.pb").write_bytes(bytes(pb))

# Classic index for older Suwayomi versions; apk and icon are resolved next to this file
langs = {s["lang"] for s in info["sources"]}
legacy = [
    {
        "name": f"Tachiyomi: {info['name']}",
        "pkg": pkg,
        "apk": apk.name,
        "lang": langs.pop() if len(langs) == 1 else "all",
        "code": info["versionCode"],
        "version": info["versionName"],
        "nsfw": 0 if info["contentWarning"] in (0, 1) else 1,
        "sources": [
            {"name": s["name"], "lang": s["lang"], "id": str(s["id"]), "baseUrl": s["baseUrl"]}
            for s in info["sources"]
        ],
    }
]
(REPO_DIR / "index.min.json").write_text(json.dumps(legacy, separators=(",", ":"), ensure_ascii=False) + "\n")
print("updated", REPO_DIR)
