# Build status

| Field | Value |
|---|---|
| State | failure |
| Latest release | not published |
| Commit | `62836ff9ccaef6f35d3b50bf33a949473f97ef59` |
| Ref | `main` |
| Published (UTC) | 2026-12-27T21:12:20Z |

## Latest build

সর্বশেষ build সফল হয়নি। নিচে শেষ ৪০ লাইনের error log দেখানো হলো।

- Run: https://github.com/masum425357-lab/masum-youtube/actions/runs/52172077023

### Build error

```
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.3.1/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 

> Configure project :app
w: file:///home/runner/work/masum-youtube/masum-youtube/app/build.gradle.kts:20:18: 'fun srcDirs(vararg srcDirs: Any): Any' is deprecated. Use `directories` mutable set instead.
w: file:///home/runner/work/masum-youtube/masum-youtube/app/build.gradle.kts:21:17: 'fun srcDirs(vararg srcDirs: Any): Any' is deprecated. Use `directories` mutable set instead.

> Task :app:preBuild UP-TO-DATE
> Task :app:preReleaseBuild UP-TO-DATE
> Task :app:mergeReleaseJniLibFolders
> Task :app:mergeReleaseNativeLibs NO-SOURCE
> Task :app:stripReleaseDebugSymbols NO-SOURCE
> Task :app:extractReleaseNativeSymbolTables NO-SOURCE
> Task :app:mergeReleaseNativeDebugMetadata NO-SOURCE
> Task :app:generateReleaseResources
> Task :app:checkReleaseDuplicateClasses

> Task :app:packageReleaseResources FAILED
ERROR: [string/app_name] /home/runner/work/masum-youtube/masum-youtube/app/src/main/res/values/strings.xml [string/app_name] /home/runner/work/masum-youtube/masum-youtube/app/src/backup/res/values/strings.xml: Resource and asset merger: Duplicate resources
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798405925415.json

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:packageReleaseResources'.
> [string/app_name] /home/runner/work/masum-youtube/masum-youtube/app/src/main/res/values/strings.xml	[string/app_name] /home/runner/work/masum-youtube/masum-youtube/app/src/backup/res/values/strings.xml: Error: Duplicate resources

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

BUILD FAILED in 16s
4 actionable tasks: 4 executed
```
