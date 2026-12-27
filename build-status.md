# Build status

| Field | Value |
|---|---|
| State | failure |
| Latest release | not published |
| Commit | `45e45db599f7e8b7714c9453ea054d430e2e2ea0` |
| Ref | `main` |
| Published (UTC) | 2026-12-27T21:15:08Z |

## Latest build

সর্বশেষ build সফল হয়নি। নিচে শেষ ৪০ লাইনের error log দেখানো হলো।

- Run: https://github.com/masum425357-lab/masum-youtube/actions/runs/52172388833

### Build error

```
> Task :app:packageReleaseResources
> Task :app:processReleaseNavigationResources
> Task :app:javaPreCompileRelease
> Task :app:parseReleaseLocalResources
> Task :app:checkReleaseAarMetadata
> Task :app:mapReleaseSourceSetPaths
> Task :app:generateReleaseRFile
> Task :app:compileReleaseNavigationResources
> Task :app:mergeReleaseResources
> Task :app:createReleaseCompatibleScreenManifests
> Task :app:extractDeepLinksRelease
> Task :app:processReleaseMainManifest
> Task :app:processReleaseManifest
> Task :app:desugarReleaseFileDependencies
> Task :app:mergeReleaseStartupProfile

> Task :app:compileReleaseKotlin
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:21:12 Unresolved reference 'bumptech'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:96:9 Unresolved reference 'Glide'.

> Task :app:compileReleaseKotlin FAILED
> Task :app:processReleaseManifestForPackage
> Task :app:mergeExtDexRelease
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798406043325.json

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

BUILD FAILED in 1m 7s
21 actionable tasks: 21 executed
```
