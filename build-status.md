# Build status

| Field | Value |
|---|---|
| State | failure |
| Latest release | not published |
| Commit | `493938aaf6484e21f90e3c214f5acee5284009ea` |
| Ref | `main` |
| Published (UTC) | 2026-12-26T18:12:11Z |

## Latest build

সর্বশেষ build সফল হয়নি। নিচে শেষ ৪০ লাইনের error log দেখানো হলো।

- Run: https://github.com/masum425357-lab/masum-youtube/actions/runs/51987803592

### Build error

```
> Task :app:mergeReleaseStartupProfile
> Task :app:processReleaseManifestForPackage
> Task :app:processReleaseResources
> Task :app:generateReleaseAssets UP-TO-DATE
> Task :app:mergeReleaseArtProfile
> Task :app:mergeReleaseAssets
> Task :app:compressReleaseAssets
> Task :app:extractReleaseVersionControlInfo
> Task :app:extractProguardFiles
> Task :app:collectReleaseDependencies
> Task :app:sdkReleaseDependencyData
> Task :app:validateSigningRelease
> Task :app:optimizeReleaseResources
> Task :app:writeReleaseAppMetadata
> Task :app:writeReleaseSigningConfigVersions
> Task :app:mergeExtDexRelease

> Task :app:compileReleaseKotlin FAILED
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:131:29 Suspend function 'suspend fun checkStatus(): @FeatureStatus() Int' can only be called from a coroutine or another suspend function.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:153:17 'when' expression must be exhaustive. Add the 'is DownloadStarted' branch or an 'else' branch.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:171:23 Suspend function 'suspend fun checkStatus(): @FeatureStatus() Int' can only be called from a coroutine or another suspend function.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/MainActivity.kt:197:44 Unresolved reference 'PROXY_URL'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/MainActivity.kt:203:44 Unresolved reference 'PROXY_TOKEN'.
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798308712678.json

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:compileReleaseKotlin'.
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
   > Compilation error. See log for more details

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

BUILD FAILED in 20s
34 actionable tasks: 34 executed
```
