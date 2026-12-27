# Build status

| Field | Value |
|---|---|
| State | failure |
| Latest release | not published |
| Commit | `88c5a614120b9fb39c9f3c8f4bccbce9e26c4c45` |
| Ref | `main` |
| Published (UTC) | 2026-12-27T21:09:52Z |

## Latest build

সর্বশেষ build সফল হয়নি। নিচে শেষ ৪০ লাইনের error log দেখানো হলো।

- Run: https://github.com/masum425357-lab/masum-youtube/actions/runs/52171786658

### Build error

```
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/9.3.1/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
Warning: SDK processing. This version only understands SDK XML versions up to 3 but an SDK XML file of version 4 was encountered. This can happen if you use versions of Android Studio and the command-line tools that were released at different times.
> Task :app:buildKotlinToolingMetadata
> Task :app:checkKotlinGradlePluginConfigurationErrors
> Task :app:preBuild UP-TO-DATE
> Task :app:preReleaseBuild UP-TO-DATE
> Task :app:checkReleaseAarMetadata FAILED
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798405752701.json

[Incubating] Problems report is available at: file:///home/runner/work/masum-youtube/masum-youtube/build/reports/problems/problems-report.html

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:checkReleaseAarMetadata'.
> Could not resolve all files for configuration ':app:releaseRuntimeClasspath'.
   > Could not find com.github.REAndroid:APKEditor:1.4.2.
     Searched in the following locations:
       - https://dl.google.com/dl/android/maven2/com/github/REAndroid/APKEditor/1.4.2/APKEditor-1.4.2.pom
       - https://repo.maven.apache.org/maven2/com/github/REAndroid/APKEditor/1.4.2/APKEditor-1.4.2.pom
       - https://jitpack.io/com/github/REAndroid/APKEditor/1.4.2/APKEditor-1.4.2.pom
     Required by:
         project ':app'

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights from a Build Scan (powered by Develocity).
> Get more help at https://help.gradle.org.

Deprecated Gradle features were used in this build, making it incompatible with Gradle 10.

You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.

For more on this, please refer to https://docs.gradle.org/9.3.1/userguide/command_line_interface.html#sec:command_line_warnings in the Gradle documentation.

BUILD FAILED in 41s
3 actionable tasks: 3 executed
```
