# Build status

| Field | Value |
|---|---|
| State | cancelled |
| Latest release | not published |
| Commit | `71e62ce6303154d111d55fa42353c7174e8102c0` |
| Ref | `main` |
| Published (UTC) | 2026-12-27T13:42:28Z |

## Latest build

সর্বশেষ build সফল হয়নি। নিচে শেষ ৪০ লাইনের error log দেখানো হলো।

- Run: https://github.com/masum425357-lab/masum-youtube/actions/runs/52117123918

### Build error

```
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.3.1/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :app:preBuild UP-TO-DATE
> Task :app:preReleaseBuild UP-TO-DATE
> Task :app:mergeReleaseJniLibFolders
> Task :app:mergeReleaseNativeLibs NO-SOURCE
> Task :app:stripReleaseDebugSymbols NO-SOURCE
> Task :app:extractReleaseNativeSymbolTables NO-SOURCE
> Task :app:mergeReleaseNativeDebugMetadata NO-SOURCE
> Task :app:checkReleaseDuplicateClasses
> Task :app:generateReleaseBuildConfig
> Task :app:generateReleaseResources
> Task :app:packageReleaseResources
> Task :app:processReleaseNavigationResources
> Task :app:javaPreCompileRelease
> Task :app:mapReleaseSourceSetPaths
> Task :app:checkReleaseAarMetadata
> Task :app:parseReleaseLocalResources
> Task :app:compileReleaseNavigationResources
> Task :app:generateReleaseRFile
> Task :app:mergeReleaseResources
> Task :app:createReleaseCompatibleScreenManifests
> Task :app:extractDeepLinksRelease
> Task :app:processReleaseMainManifest
> Task :app:processReleaseManifest
> Task :app:desugarReleaseFileDependencies
> Task :app:mergeReleaseStartupProfile
```
