package com.masum.apkbackup

import android.content.Context
import android.os.Environment
import android.os.Handler
import android.os.Looper
import java.io.File

object ApkBackupManager {

    fun backup(context: Context, app: AppInfo, onResult: (String?) -> Unit) {
        Thread { onResult(backupSync(context, app)) }.start()
    }

    fun backupAll(
        context: Context,
        apps: List<AppInfo>,
        onProgress: (index: Int, total: Int, label: String) -> Unit,
        onFinish: (success: Int, failed: Int) -> Unit
    ) {
        Thread {
            var success = 0
            var failed = 0
            apps.forEachIndexed { index, app ->
                Handler(Looper.getMainLooper()).post { onProgress(index, apps.size, app.label) }
                val path = backupSync(context, app)
                if (path != null) success++ else failed++
            }
            Handler(Looper.getMainLooper()).post { onFinish(success, failed) }
        }.start()
    }

    private fun backupSync(context: Context, app: AppInfo): String? {
        return try {
            val outDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "APKBackup"
            )
            if (!outDir.exists()) outDir.mkdirs()

            val safeName = app.label.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val outFile = File(outDir, "$safeName.apk")

            if (!app.isSplit) {
                File(app.sourceDir).copyTo(outFile, overwrite = true)
            } else {
                val mergedTmp = File(context.cacheDir, "merged_${System.currentTimeMillis()}.apk")
                ApkMergerUtil.merge(context, app.sourceDir, app.splitSourceDirs, mergedTmp)
                ApkSignerUtil.sign(context, mergedTmp, outFile)
                mergedTmp.delete()
            }
            outFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
