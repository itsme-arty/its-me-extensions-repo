# Changelog

## Kagane 1.6.34

Needs a one-time reinstall: this release is signed with the new It's Me key.

- Uses the same User-Agent as Mihon's WebView, so the cookie from the Cloudflare check you
  pass in WebView stays valid.
- Removed the extra home-page load before each reading session.
- Refreshing chapters no longer requests the title details.
- Gentle rate limit for kagane.org (2 requests per second) and up to two slow retries
  when Kagane is busy (429/5xx or timeouts). Cloudflare checks are never retried.
- Clear errors: "Cloudflare check: open WebView once, then refresh",
  "Kagane changed its API, update the extension", "This title has no chapters on Kagane",
  and a message when the image server blocks your network.
- A Cloudflare check on the image server is left to Mihon instead of fetching new page tokens.
- Unit tests for the chapter-index parser, using sample JSON.
- Repo: the index no longer lists a `.jar` that was never uploaded; the jar is optional in
  `scripts/make-repo.py` (`--with-jar`). Added `index.min.json` for older Suwayomi.

## Kagane 1.6.33

- Chapter lists come from `/api/v2/series/{id}/books/index?fields=List`, because kagane.org
  stopped returning `series_books` (based on keiyoushi PR #19986).
- A details-only refresh keeps the existing chapter list.
