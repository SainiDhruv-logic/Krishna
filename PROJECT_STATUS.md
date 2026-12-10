# KRISHNA project status (updated)

## Implemented in source
- Native Compose app shell and demo catalogue screens.
- DataStore-based preferences from the starter.
- Room database schema and DAO for local library/watchlist state, episode progress, and download records.
- Media3 DownloadService + persistent download index/cache infrastructure and an enqueue helper that accepts HTTP(S) HLS (`.m3u8`) and DASH (`.mpd`) manifests as well as progressive media requests.
- GitHub Actions workflow builds `:app:assembleDebug` on push, pull request, or manual dispatch and uploads the APK artifact.

## Not yet implemented / not verified
- CloudStream arbitrary `.cs3` binary runtime compatibility. The app can inspect repository metadata/packages, but it does not execute downloaded DEX code. CloudStream extensions are executable Android code; implementing that safely requires the matching upstream API/runtime, lifecycle and extractor stack plus a deliberate trust/security model. The official CloudStream library describes itself as the API surface for its plugins: https://github.com/recloudstream/cloudstream/tree/master/library.
- UI wiring for Room-backed history/watchlist/download records and migration from the starter DataStore records.
- Account-backed cloud sync. There is no sync server, account model, conflict policy, or credentials configured; Room is the local persistence foundation only.
- HLS/DASH download UI integration, track/quality selection via `DownloadHelper`, download listing/progress UI, playback from the download cache, and device testing. The service/request foundation is present, not an end-to-end verified user flow.
- Signed release APK. The CI workflow creates a debug APK artifact. Release workflow currently creates an unsigned release APK; signing requires user-owned keystore and GitHub secrets.
- Successful Android build. This environment could not resolve `services.gradle.org` (DNS/network unavailable), so compilation has not been verified here. GitHub Actions is configured to perform the build once pushed.

## Important safety boundary
Do not install arbitrary `.cs3` packages from unknown repositories as trusted code. A `.cs3` package contains executable DEX code. A checksum verifies integrity, not publisher identity or safety.
