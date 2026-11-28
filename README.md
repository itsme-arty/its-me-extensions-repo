# It's Me Extensions

[![Build](https://github.com/itsme-arty/its-me-extensions-repo/actions/workflows/build.yml/badge.svg)](https://github.com/itsme-arty/its-me-extensions-repo/actions/workflows/build.yml)
![Kagane](https://img.shields.io/badge/Kagane-1.6.34-blue)
![Mihon](https://img.shields.io/badge/Mihon-supported-green)
![Suwayomi](https://img.shields.io/badge/Suwayomi-supported-green)
[![License](https://img.shields.io/badge/license-Apache--2.0-lightgrey)](LICENSE)

My personal extension repo for [Mihon](https://mihon.app) and [Suwayomi](https://github.com/Suwayomi/Suwayomi-Server).
It has one extension: a patched **Kagane** that loads chapter lists reliably on kagane.org.

## Install in Mihon

1. Open **More → Settings → Browse → Extension repos → Add**.
2. Paste this link and tap **Add**:

   ```
   https://raw.githubusercontent.com/itsme-arty/its-me-extensions-repo/main/repo/index.pb
   ```

3. Go to **Browse → Extensions** and pull down to refresh.
4. Install **Kagane** (it has the badge **ME**).

> **Coming from an older Kagane?** Uninstall Kagane first, then install it from this repo.
> Extensions signed with a different key can't be updated in place. Your library and
> reading progress stay safe.

## Install in Suwayomi

- **Recent Suwayomi:** Settings → Browse → Extension repositories → add the same `index.pb` link as above.
- **Older Suwayomi:** add this link instead:

  ```
  https://raw.githubusercontent.com/itsme-arty/its-me-extensions-repo/main/repo/index.min.json
  ```

Suwayomi runs on a computer or server, so Cloudflare may check it more often than a phone.
Set up Suwayomi's own Cloudflare/WebView options (for example FlareSolverr) in Suwayomi.

## Extensions

| Extension | Version | Languages | Site       |
|-----------|---------|-----------|------------|
| Kagane    | 1.6.34  | 18        | kagane.org |

## What's different from the official Kagane

- Chapter lists come from Kagane's chapter index, so "No chapters found" is fixed.
- Uses the same browser identity (User-Agent) as Mihon's WebView, so after you pass the
  Cloudflare check once in WebView, the extension keeps working with that cookie.
- Fewer requests: no extra home-page load, and a chapter refresh no longer downloads the
  title details too.
- Gentle speed limit and a couple of slow retries when Kagane is busy.
- Clear error messages that tell you what to do (see below).

This extension **never tries to get around Cloudflare**. It only uses the check you pass
yourself in WebView.

Full list of changes: [CHANGELOG.md](CHANGELOG.md).

## Error messages

| Message | What to do |
|---------|------------|
| Cloudflare check: open WebView once, then refresh | Tap the globe (WebView) icon on the title, wait until the Kagane page loads, go back and refresh. |
| Kagane changed its API, update the extension | Kagane changed something. Check this repo for a newer Kagane, or open an issue. |
| This title has no chapters on Kagane | The title really has no chapters on Kagane right now. Check again later. |
| … is blocking this network, try Wi-Fi or mobile data with VPN off | The image server blocks your current network. Switch network or turn the VPN off. |

## Troubleshooting

### Play Protect warns about the app
Extensions are small apps, so Google Play Protect may say it's from an unknown developer.
Tap **More details → Install anyway**. The APK is built from the source in this repo by
GitHub Actions. If Play Protect removed it, install it again from Mihon.

### "No chapters found"
1. Pull down on the title to refresh the chapter list.
2. If you see "Cloudflare check: …", follow the Cloudflare steps below.
3. Make sure you have **Kagane 1.6.34** from this repo (Browse → Extensions).
4. Open the title in WebView. If the site shows no chapters either, the title has none yet.

### Cloudflare keeps asking again (WebView loop)
1. Open WebView **once**, wait until the Kagane page fully loads, then go back and refresh.
   Don't keep WebView open and refresh over and over.
2. **Turn off your VPN** and any private DNS or ad blocker for a moment.
3. **Try Wi-Fi instead of mobile data, or the other way round.** Some mobile networks share
   one address between many people, which makes Cloudflare ask more often.
4. Update **Android System WebView** (and Chrome) from the Play Store.
5. Still looping? **Settings → Advanced → Clear cookies**, then do step 1 again.

Cloudflare decides when to show a check, so on some networks it can't be avoided.

## FAQ

**Why do I need to uninstall the old Kagane?**
This repo uses a new signing key. Android only updates an app signed with the same key,
so Kagane needs one reinstall. After that, updates install normally.

**Why kagane.org and not kagane.moe?**
This repo stays on kagane.org on purpose. The official keiyoushi extension follows
kagane.moe.

**Does it work with other Mihon forks?**
It should work with forks that support Mihon extension repos (Komikku, etc.). Only Mihon is the main target.

**How do I know when the official Kagane changes?**
A weekly GitHub Action compares upstream `src/all/kagane` with the pinned commit and opens
an issue here when it changed. Nothing is changed automatically.

## Repo layout

```
src/all/kagane/  Extension source (tests in src/all/kagane/test)
patches/         The changes as patches against upstream
scripts/         Repo index generator, pinned upstream commit, signing certificate
repo/            Files Mihon and Suwayomi download (index.pb, index.json, index.min.json, apk/, icon/)
```

## Building

GitHub Actions builds, tests and signs Kagane on every push and regenerates the index.
To build by hand:

1. Check out [keiyoushi/extensions-source](https://github.com/keiyoushi/extensions-source)
   at the commit in [`scripts/upstream-commit.txt`](scripts/upstream-commit.txt).
2. Replace its `src/all/kagane` with the one from this repo.
3. Put `signingkey.jks` in the project root and set `KEY_STORE_PASSWORD`, `ALIAS` and `KEY_PASSWORD`.
4. Run `./gradlew :src:all:kagane:testDebugUnitTest :src:all:kagane:assembleRelease`
   (needs JDK 21, Android platform 37 and build-tools 37.0.0).
5. Run `pip install "protobuf>=7.35.1"` and
   `python scripts/make-repo.py <checkout>/src/all/kagane/build <certificate-sha256>`.
   Add `--with-jar` to also publish the `.jar`.

Bump `versionCode` in `src/all/kagane/build.gradle.kts` for every release, otherwise Mihon
won't offer the update and the published APK stays the same.

Signing certificate SHA-256:
`cd77f28b6b48107fcc4192d43c425915c3efe52a0a2adcdeee3fc63f132c36c3`

## Credits

Kagane extension by [keiyoushi](https://github.com/keiyoushi/extensions-source) and its
contributors, including the chapter fix from
[#19986](https://github.com/keiyoushi/extensions-source/pull/19986). This repo only adds a
few patches on top. Please support the upstream project.

## License

[Apache License 2.0](LICENSE), same as upstream.
