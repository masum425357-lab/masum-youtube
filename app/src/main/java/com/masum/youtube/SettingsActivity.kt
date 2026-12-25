package com.masum.youtube

import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private val PREFS = "yt_prefs"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(18, 18, 18))
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        root.addView(TextView(this).apply {
            text = "সেটিংস"
            setTextColor(Color.WHITE)
            textSize = 22f
        }, LinearLayout.LayoutParams(WRAP, WRAP).apply { bottomMargin = dp(16) })

        addToggle(root, prefs, "autoplay", "অটোপ্লে", true)
        addToggle(root, prefs, "autonext", "অটো-নেক্সট", true)
        addToggle(root, prefs, "adblock", "অ্যাড-ব্লক", true)
        addToggle(root, prefs, "datasaver", "ডেটা সেভার", false)
        addToggle(root, prefs, "dark", "ডার্ক থিম", true)

        val clear = Button(this).apply {
            text = "হিস্টোরি ও ক্যাশ পরিষ্কার"
            setOnClickListener {
                cacheDir?.deleteRecursively()
                prefs.edit().remove("history").apply()
                Toast.makeText(this@SettingsActivity, "ক্যাশ ও হিস্টোরি পরিষ্কার হয়েছে", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(clear, LinearLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(16) })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun addToggle(root: LinearLayout, prefs: android.content.SharedPreferences, key: String, label: String, def: Boolean) {
        val cb = CheckBox(this).apply {
            text = label
            setTextColor(Color.WHITE)
            isChecked = prefs.getBoolean(key, def)
            setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean(key, v).apply() }
        }
        root.addView(cb, LinearLayout.LayoutParams(MATCH, WRAP))
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    companion object {
        private const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT
        private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    }
}
