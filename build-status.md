# Build status

| Field | Value |
|---|---|
| State | cancelled |
| Latest release | not published |
| Commit | `90b958f626e1d9dbda1fe60a03cc8cef21efcbc3` |
| Ref | `main` |
| Published (UTC) | 2026-12-27T13:35:21Z |

## Latest build

সর্বশেষ build সফল হয়নি। নিচে শেষ ৪০ লাইনের error log দেখানো হলো।

- Run: https://github.com/masum425357-lab/masum-youtube/actions/runs/52116327093

### Build error

```
> Task :app:createReleaseCompatibleScreenManifests
> Task :app:extractDeepLinksRelease
> Task :app:generateReleaseRFile
> Task :app:mergeReleaseResources
> Task :app:processReleaseMainManifest
> Task :app:processReleaseManifest
> Task :app:desugarReleaseFileDependencies
> Task :app:processReleaseManifestForPackage
> Task :app:mergeReleaseStartupProfile
> Task :app:mergeReleaseArtProfile
> Task :app:generateReleaseAssets UP-TO-DATE
> Task :app:processReleaseResources
> Task :app:mergeReleaseAssets
> Task :app:compressReleaseAssets
> Task :app:extractReleaseVersionControlInfo
> Task :app:extractProguardFiles
> Task :app:collectReleaseDependencies
> Task :app:sdkReleaseDependencyData
> Task :app:validateSigningRelease
> Task :app:writeReleaseAppMetadata
> Task :app:optimizeReleaseResources
> Task :app:writeReleaseSigningConfigVersions
> Task :app:mergeExtDexRelease

> Task :app:compileReleaseKotlin
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/MainActivity.kt:46:43 'constructor(p0: String!, p1: String!): Locale' is deprecated. Deprecated in Java.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/MainActivity.kt:199:13 'fun startActivityForResult(p0: Intent, p1: Int): Unit' is deprecated. Deprecated in Java.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:44:52 'static field FLAG_FULLSCREEN: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:44:96 'static field FLAG_FULLSCREEN: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:33:52 'static field FLAG_FULLSCREEN: Int' is deprecated. Deprecated in Java.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:33:96 'static field FLAG_FULLSCREEN: Int' is deprecated. Deprecated in Java.

> Task :app:compileReleaseJavaWithJavac
> Task :app:dexBuilderRelease
> Task :app:mergeReleaseGlobalSynthetics
> Task :app:generateReleaseLintVitalReportModel
> Task :app:processReleaseJavaRes
> Task :app:mergeReleaseJavaResource
> Task :app:mergeDexRelease
> Task :app:compileReleaseArtProfile
```
