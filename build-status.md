# Build status

| Field | Value |
|---|---|
| State | failed |
| Current step | failed |
| Commit | `0e6358e2232d28eca9a766483fad91d29d233ebe` |
| Ref | `main` |
| Updated (UTC) | 2026-12-25T20:54:40Z |
| Run | https://github.com/masum425357-lab/masum-youtube/actions/runs/51846555649 |

## What is happening
The APK build failed. See the log tail below.

## Build log tail (last 120 lines)
\`\`\`text
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/8.7/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798232061401.json

FAILURE: Build failed with an exception.

* Where:
Build file '/home/runner/work/masum-youtube/masum-youtube/app/build.gradle.kts' line: 1

* What went wrong:
An exception occurred applying plugin request [id: 'com.android.application']
> Failed to apply plugin 'com.android.internal.version-check'.
   > Minimum supported Gradle version is 9.3.1. Current version is 8.7.
     Try updating the 'distributionUrl' property in /home/runner/work/masum-youtube/masum-youtube/gradle/wrapper/gradle-wrapper.properties to 'gradle-9.3.1-bin.zip'.

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights.
> Get more help at https://help.gradle.org.

BUILD FAILED in 21s
\`\`\`
