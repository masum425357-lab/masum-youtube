package com.masum.apkbackup

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: AppAdapter
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        val recyclerView = findViewById<RecyclerView>(R.id.appList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = AppAdapter { app -> showBackupDialog(app) }
        recyclerView.adapter = adapter

        if (!hasStoragePermission()) {
            requestStoragePermission()
        } else {
            loadApps()
        }
    }

    private fun hasStoragePermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = Uri.parse("package:$packageName")
                startActivity(intent)
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                REQ_STORAGE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_STORAGE) {
            if (hasStoragePermission()) loadApps()
            else statusText.text = "সেভ করার জন্য স্টোরেজ পারমিশন দরকার।"
        }
    }

    override fun onResume() {
        super.onResume()
        if (hasStoragePermission() && adapter.itemCount == 0) {
            loadApps()
        }
    }

    private fun loadApps() {
        statusText.text = "অ্যাপ লোড হচ্ছে..."
        Thread {
            val pm = packageManager
            val installed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0))
            } else {
                pm.getInstalledApplications(0)
            }
            val myPackage = packageName
            val list = installed.mapNotNull { info ->
                try {
                    val splits = info.splitSourceDirs?.toList() ?: emptyList()
                    AppInfo(
                        label = pm.getApplicationLabel(info).toString(),
                        packageName = info.packageName,
                        sourceDir = info.sourceDir,
                        splitSourceDirs = splits,
                        icon = info.loadIcon(pm),
                        isSplit = splits.isNotEmpty()
                    )
                } catch (e: Exception) {
                    null
                }
            }.filter { it.packageName != myPackage }
                .sortedBy { it.label.lowercase() }

            Handler(Looper.getMainLooper()).post {
                adapter.submit(list)
                statusText.text = "${list.size}টি অ্যাপ পাওয়া গেছে"
            }
        }.start()
    }

    private fun showBackupDialog(app: AppInfo) {
        AlertDialog.Builder(this)
            .setTitle(app.label)
            .setMessage("এই অ্যাপের APK সেভ করবেন?")
            .setPositiveButton("Backup") { _, _ -> startBackup(app) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun startBackup(app: AppInfo) {
        statusText.text = "${app.label} ব্যাকআপ হচ্ছে..."
        ApkBackupManager.backup(this, app) { path ->
            if (path != null) {
                statusText.text = "সেভ হয়েছে: $path"
                Toast.makeText(this, "Backup successful", Toast.LENGTH_SHORT).show()
            } else {
                statusText.text = "ব্যাকআপ ব্যর্থ হয়েছে: ${app.label}"
                Toast.makeText(this, "Backup failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        private const val REQ_STORAGE = 100
    }
}
