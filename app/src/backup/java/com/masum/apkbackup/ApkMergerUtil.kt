package com.masum.apkbackup

import android.content.Context
import com.reandroid.apkeditor.merge.ApkBundle
import java.io.File

object ApkMergerUtil {

    fun merge(context: Context, baseApk: String, splits: List<String>, output: File) {
        val workDir = File(context.cacheDir, "splits_${System.currentTimeMillis()}")
        workDir.mkdirs()
        try {
            File(baseApk).copyTo(File(workDir, "base.apk"), overwrite = true)
            for (split in splits) {
                val src = File(split)
                src.copyTo(File(workDir, src.name), overwrite = true)
            }

            val bundle = ApkBundle()
            bundle.loadApkDirectory(workDir, false)
            val merged = bundle.mergedApk
            merged.writeApk(output)
        } finally {
            workDir.deleteRecursively()
        }
    }
}
