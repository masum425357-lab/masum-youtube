# Build status

| Field | Value |
|---|---|
| State | cancelled |
| Latest release | not published |
| Commit | `3a8a67ecdbee228e743694d4d8e0d01517101967` |
| Ref | `main` |
| Published (UTC) | 2026-12-27T13:39:28Z |

## Latest build

সর্বশেষ build সফল হয়নি। নিচে শেষ ৪০ লাইনের error log দেখানো হলো।

- Run: https://github.com/masum425357-lab/masum-youtube/actions/runs/52116787069

### Build error

```
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/MainActivity.kt:199:13 'fun startActivityForResult(p0: Intent, p1: Int): Unit' is deprecated. Deprecated in Java.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:44:52 'static field FLAG_FULLSCREEN: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:44:96 'static field FLAG_FULLSCREEN: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:33:52 'static field FLAG_FULLSCREEN: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:33:96 'static field FLAG_FULLSCREEN: Int' is deprecated. Deprecated in Java.

> Task :app:mergeExtDexRelease
> Task :app:compileReleaseJavaWithJavac
> Task :app:processReleaseManifestForPackage
> Task :app:mergeReleaseArtProfile
> Task :app:generateReleaseAssets UP-TO-DATE
> Task :app:mergeReleaseAssets
> Task :app:compressReleaseAssets
> Task :app:extractReleaseVersionControlInfo
> Task :app:extractProguardFiles
> Task :app:processReleaseResources
> Task :app:generateReleaseLintVitalReportModel
> Task :app:dexBuilderRelease
> Task :app:mergeReleaseGlobalSynthetics
> Task :app:mergeDexRelease
> Task :app:processReleaseJavaRes
> Task :app:optimizeReleaseResources
> Task :app:collectReleaseDependencies
> Task :app:compileReleaseArtProfile
> Task :app:sdkReleaseDependencyData
> Task :app:mergeReleaseJavaResource
> Task :app:validateSigningRelease
> Task :app:writeReleaseAppMetadata
> Task :app:writeReleaseSigningConfigVersions
> Task :app:lintVitalAnalyzeRelease
> Task :app:lintVitalReportRelease
> Task :app:lintVitalRelease
> Task :app:packageRelease
> Task :app:createReleaseApkListingFileRedirect
> Task :app:assembleRelease
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798378705791.json

BUILD SUCCESSFUL in 58s
47 actionable tasks: 47 executed
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.3.1/userguide/configuration_cache_enabling.html
```
