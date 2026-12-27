# Build status

| Field | Value |
|---|---|
| State | failure |
| Latest release | not published |
| Commit | `817d91d08eee67e8d1a9e994527789126dbd97e1` |
| Ref | `main` |
| Published (UTC) | 2026-12-27T12:08:37Z |

## Latest build

সর্বশেষ build সফল হয়নি। নিচে শেষ ৪০ লাইনের error log দেখানো হলো।

- Run: https://github.com/masum425357-lab/masum-youtube/actions/runs/52106111603

### Build error

```
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:133:21 Unresolved reference 'FeatureStatus'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:134:21 Unresolved reference 'FeatureStatus'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:149:38 Unresolved reference 'GenerativeModel'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:151:9 Cannot infer type for this parameter. Specify it explicitly.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:152:19 Unresolved reference 'download'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:152:40 Cannot infer type for this parameter. Specify it explicitly.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:154:24 Unresolved reference 'DownloadStatus'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:157:24 Unresolved reference 'DownloadStatus'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:158:49 Unresolved reference 'totalBytesDownloaded'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:161:21 Unresolved reference 'DownloadStatus'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:162:24 Unresolved reference 'DownloadStatus'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:164:63 Unresolved reference 'e'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:171:37 Unresolved reference 'GenerativeModel'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:174:17 Cannot infer type for this parameter. Specify it explicitly.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:174:37 Unresolved reference 'checkStatus'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:174:56 Unresolved reference 'FeatureStatus'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:275:24 Cannot infer type for this parameter. Specify it explicitly.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:275:44 Unresolved reference 'generateContent'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:276:30 Unresolved reference 'candidates'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:276:56 Unresolved reference 'text'.
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/LiveActivity.kt:403:26 Unresolved reference 'close'.

> Task :app:compileReleaseKotlin FAILED
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798373286086.json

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

BUILD FAILED in 33s
34 actionable tasks: 34 executed
```
