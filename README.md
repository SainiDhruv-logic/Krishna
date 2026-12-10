# KRISHNA — independent Android anime app

Native Android / Kotlin / Jetpack Compose app scaffold with a premium dark UI.

## Current project contents
- Home, Browse, details, watchlist, downloads, account and extension repository browser.
- Starter DataStore preferences plus Room entities/DAOs for library state, episode progress and download records.
- Media3 ExoPlayer playback surface for direct HTTP(S) media URLs supported by Media3.
- Media3 `DownloadService` infrastructure with a persistent download index/cache and an enqueue helper for progressive, HLS and DASH media manifests.
- CloudStream repository metadata browsing and `.cs3` archive inspection (not execution).
- GitHub Actions workflow to build and upload a debug APK artifact automatically.

## Build locally
Use Android Studio, JDK 17 and Android SDK platform 36. Open the project root, sync Gradle, then run the `app` configuration. Or run:

```bash
./gradlew :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Automatic GitHub APK builds
Push this project to a GitHub repository. The workflow `.github/workflows/android-ci.yml` runs on pushes to `main`, `master`, or `develop`, pull requests to those branches, and manual dispatch. When it succeeds, open **Actions → Android CI - Build APK → latest run → Artifacts** and download `KRISHNA-debug-*`.

The release workflow currently produces an unsigned release APK. A signed installable release needs a keystore and GitHub Actions secrets; do not commit a keystore or passwords to the repository.

## CloudStream compatibility
The repository browser can read repository metadata and inspect `.cs3` archives. It does **not** execute arbitrary CloudStream DEX plugins and is not binary compatible with the CloudStream runtime. The official CloudStream plugin library is the API surface for its extensions. A true runtime port requires matching API classes, lifecycle, provider models, extractor handling and a security/trust design. See https://github.com/recloudstream/cloudstream/tree/master/library.

## Downloads
The Media3 service foundation is present for progressive/HLS/DASH downloads. The app still needs a complete download UI, adaptive track/quality selection via `DownloadHelper`, progress/list management, playback from the download cache, and device verification. Use only media you are authorized to download; some services prohibit offline copying.

## Persistence and sync
Room database entities and DAOs provide local persistence foundations. Full UI migration and account-backed cloud sync are not included because no backend/account service or conflict-resolution policy has been specified.

## Build verification status
A local build was attempted but Gradle could not download its distribution because `services.gradle.org` was unreachable in this environment. Therefore this source update is **not yet compile-verified**. GitHub Actions is configured to run the real build and report compilation errors.
