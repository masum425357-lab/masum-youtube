package com.masum.youtube

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeBackend
import com.google.firebase.ai.ai
import com.google.firebase.ai.liveModel
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.liveGenerationConfig
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var talkButton: Button
    private lateinit var hintText: TextView

    private var liveSession: LiveSession? = null
    private var isConnected = false
    private var isBusy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (BuildConfig.DEBUG) {
            FirebaseAppCheck.getInstance()
                .installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
        }

        buildInterface()
        requestMicrophonePermissionIfNeeded()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(34), dp(24), dp(26))
            setBackgroundColor(Color.rgb(12, 13, 20))
        }

        val title = TextView(this).apply {
            text = "মাসুম"
            setTextColor(Color.WHITE)
            textSize = 36f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "আপনার আবেগপূর্ণ ভয়েস গল্পের সঙ্গী"
            setTextColor(Color.rgb(167, 160, 196))
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(30))
        }
        root.addView(subtitle)

        val orb = TextView(this).apply {
            text = "মাসুম\nশুনছে না"
            setTextColor(Color.WHITE)
            textSize = 21f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(38, 31, 77))
                setStroke(dp(2), Color.rgb(124, 92, 255))
            }
        }
        root.addView(
            orb,
            LinearLayout.LayoutParams(dp(210), dp(210)).apply { bottomMargin = dp(28) }
        )

        statusText = TextView(this).apply {
            text = "টিপে কথা শুরু করুন"
            setTextColor(Color.rgb(124, 92, 255))
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(8))
        }
        root.addView(statusText)

        hintText = TextView(this).apply {
            text = "কথা বলুন যেমন— \"একটা ভৌতিক গল্প বলো\" অথবা \"আজ কী নিয়ে গল্প করি?\""
            setTextColor(Color.rgb(143, 139, 163))
            textSize = 13f
            gravity = Gravity.CENTER
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(dp(12), 0, dp(12), dp(26))
        }
        root.addView(hintText)

        val spacer = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
        root.addView(TextView(this), spacer)

        talkButton = Button(this).apply {
            text = "কথা শুরু করুন"
            textSize = 18f
            setTextColor(Color.WHITE)
            isAllCaps = false
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(28).toFloat()
                setColor(Color.rgb(124, 92, 255))
            }
            setOnClickListener { toggleConversation(orb) }
        }
        root.addView(
            talkButton,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(60)
            )
        )

        setContentView(root)
    }

    private fun toggleConversation(orb: TextView) {
        if (isBusy) return
        if (isConnected) stopConversation(orb) else startConversation(orb)
    }

    private fun startConversation(orb: TextView) {
        if (!hasMicrophonePermission()) {
            requestMicrophonePermissionIfNeeded()
            return
        }

        isBusy = true
        talkButton.isEnabled = false
        statusText.text = "Gemini-এর সঙ্গে সংযোগ হচ্ছে…"
        hintText.text = "অনলাইন ভয়েস মোড • API key অ্যাপে নেই"

        lifecycleScope.launch {
            try {
                val liveModel = Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
                    modelName = "gemini-4-live",
                    generationConfig = liveGenerationConfig {
                        responseModality = ResponseModality.AUDIO
                    }
                )
                val session = liveModel.connect()
                liveSession = session
                isConnected = true
                isBusy = false
                talkButton.isEnabled = true
                talkButton.text = "কথা শেষ করুন"
                orb.text = "মাসুম\nশুনছে"
                statusText.text = "কথা বলুন… মাসুম শুনছে"

                session.startAudioConversation()

                runOnUiThread {
                    isConnected = false
                    talkButton.text = "আবার কথা শুরু করুন"
                    orb.text = "মাসুম\nশুনছে না"
                    statusText.text = "কথোপকথন শেষ হয়েছে"
                }
            } catch (error: Exception) {
                runOnUiThread {
                    isConnected = false
                    isBusy = false
                    talkButton.isEnabled = true
                    talkButton.text = "আবার চেষ্টা করুন"
                    orb.text = "মাসুম\nশুনছে না"
                    statusText.text = "সংযোগ করা যায়নি"
                    hintText.text = error.message ?: "ইন্টারনেট ও Firebase সেটআপ পরীক্ষা করুন।"
                }
            }
        }
    }

    private fun stopConversation(orb: TextView) {
        isBusy = true
        talkButton.isEnabled = false
        statusText.text = "কথোপকথন বন্ধ হচ্ছে…"

        lifecycleScope.launch {
            try {
                liveSession?.stopAudioConversation()
                liveSession?.close()
            } catch (_: Exception) {
            } finally {
                liveSession = null
                isConnected = false
                isBusy = false
                talkButton.isEnabled = true
                talkButton.text = "আবার কথা শুরু করুন"
                orb.text = "মাসুম\nশুনছে না"
                statusText.text = "কথোপকথন বন্ধ হয়েছে"
            }
        }
    }

    private fun hasMicrophonePermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    private fun requestMicrophonePermissionIfNeeded() {
        if (!hasMicrophonePermission()) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 41)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onStop() {
        if (isConnected) {
            lifecycleScope.launch {
                try {
                    liveSession?.stopAudioConversation()
                    liveSession?.close()
                } catch (_: Exception) {
                } finally {
                    liveSession = null
                    isConnected = false
                }
            }
        }
        super.onStop()
    }
}
