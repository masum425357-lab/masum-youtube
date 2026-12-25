# Build status

| Field | Value |
|---|---|
| State | failed |
| Current step | failed |
| Commit | `29709be1175fb4e94709aa782da18a35721fe1f0` |
| Ref | `main` |
| Updated (UTC) | 2026-12-25T18:41:44Z |
| Run | https://github.com/masum425357-lab/masum-youtube/actions/runs/51830794723 |

## What is happening
The APK build failed. See the log tail below.

## Build log tail (last 120 lines)
\`\`\`text
To honour the JVM settings for this build a single-use Daemon process will be forked. For more on this, please refer to https://docs.gradle.org/8.7/userguide/gradle_daemon.html#sec:disabling_the_daemon in the Gradle documentation.
Daemon will be stopped at the end of the build 
> Task :app:buildKotlinToolingMetadata
> Task :app:checkKotlinGradlePluginConfigurationErrors
> Task :app:preBuild UP-TO-DATE
> Task :app:preReleaseBuild UP-TO-DATE
> Task :app:generateReleaseResValues
> Task :app:checkReleaseAarMetadata
> Task :app:mapReleaseSourceSetPaths
> Task :app:generateReleaseResources
> Task :app:packageReleaseResources
> Task :app:createReleaseCompatibleScreenManifests
> Task :app:extractDeepLinksRelease
> Task :app:mergeReleaseResources
> Task :app:parseReleaseLocalResources
> Task :app:processReleaseMainManifest
> Task :app:processReleaseManifest
> Task :app:javaPreCompileRelease
> Task :app:extractProguardFiles
> Task :app:mergeReleaseJniLibFolders
> Task :app:mergeReleaseNativeLibs NO-SOURCE
> Task :app:stripReleaseDebugSymbols NO-SOURCE
> Task :app:extractReleaseNativeSymbolTables NO-SOURCE
> Task :app:mergeReleaseNativeDebugMetadata NO-SOURCE
> Task :app:checkReleaseDuplicateClasses
> Task :app:desugarReleaseFileDependencies
> Task :app:mergeReleaseStartupProfile
> Task :app:processReleaseManifestForPackage
> Task :app:mergeReleaseArtProfile
> Task :app:mergeReleaseShaders
> Task :app:compileReleaseShaders NO-SOURCE
> Task :app:generateReleaseAssets UP-TO-DATE
> Task :app:mergeReleaseAssets
> Task :app:compressReleaseAssets
> Task :app:extractReleaseVersionControlInfo
> Task :app:collectReleaseDependencies
> Task :app:processReleaseResources
> Task :app:sdkReleaseDependencyData
> Task :app:validateSigningRelease
> Task :app:optimizeReleaseResources
> Task :app:writeReleaseAppMetadata
> Task :app:writeReleaseSigningConfigVersions
> Task :app:mergeExtDexRelease

> Task :app:compileReleaseKotlin FAILED
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/MainActivity.kt:200:13 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.EditText
public open fun setTextColor(p0: Int): Unit defined in android.widget.EditText
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:118:13 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:155:13 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:177:13 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:184:13 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/PlayerActivity.kt:212:9 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:77:74 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:94:67 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:98:74 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:120:43 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:147:47 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:161:72 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
e: file:///home/runner/work/masum-youtube/masum-youtube/app/src/main/java/com/masum/youtube/SettingsActivity.kt:165:70 None of the following functions can be called with the arguments supplied: 
public open fun setTextColor(p0: ColorStateList!): Unit defined in android.widget.TextView
public open fun setTextColor(p0: Int): Unit defined in android.widget.TextView
gradle/actions: Writing build results to /home/runner/work/_temp/.gradle-actions/build-results/__run_2-1798224081958.json

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:compileReleaseKotlin'.
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
   > Compilation error. See log for more details

* Try:
> Run with --stacktrace option to get the stack trace.
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights.
> Get more help at https://help.gradle.org.

BUILD FAILED in 27s
34 actionable tasks: 34 executed
\`\`\`
