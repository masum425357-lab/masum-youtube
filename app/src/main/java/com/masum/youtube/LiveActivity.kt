package com.masum.youtube

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit

class LiveActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var statusText: TextView
    private lateinit var chatText: TextView
    private lateinit var scroll: ScrollView
    private lateinit var talkButton: Button
    private var tts: TextToSpeech? = null
    private var isBusy = false
    private val history = JSONArray()
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildInterface()
        requestMicrophone()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) configureFemaleVoice()
    }

    private fun configureFemaleVoice() {
        val engine = tts ?: return
        val locales = listOf(
            Locale("bn", "BD"),
            Locale("bn", "IN"),
            Locale.US,
            Locale.UK
        )

        for (locale in locales) {
            if (engine.isLanguageAvailable(locale) < TextToSpeech.LANG_AVAILABLE) continue
            val result = engine.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) continue

            val femaleVoice = engine.voices
                ?.filter { it.locale.language == locale.language }
                ?.firstOrNull { voice ->
                    val name = voice.name.lowercase(Locale.ROOT)
                    "female" in name || "woman" in name || "girl" in name ||
                        name.contains("sfg") || name.contains("tpf")
                }

            if (femaleVoice != null) engine.voice = femaleVoice
            engine.setPitch(1.12f)
            engine.setSpeechRate(0.95f)
            return
        }

        engine.setLanguage(Locale.US)
        engine.setPitch(1.12f)
        engine.setSpeechRate(0.95f)
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(28), dp(18), dp(18))
            setBackgroundColor(Color.rgb(10, 12, 18))
        }

        val title = TextView(this).apply {
            text = "Masum Voice"
            setTextColor(Color.WHITE)
            textSize = 28f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        root.addView(title)

        statusText = TextView(this).apply {
            text = "প্রস্তুত হচ্ছি…"
            setTextColor(Color.rgb(157, 180, 255))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(12))
        }
        root.addView(statusText)

        scroll = ScrollView(this).apply { isFillViewport = true }
        chatText = TextView(this).apply {
            text = "মাইক পারমিশন দিন, তারপর নিচের বাটনে চাপুন।\n\n"
            setTextColor(Color.rgb(232, 234, 242))
            textSize = 16f
            setTextIsSelectable(true)
            setLineSpacing(dp(4).toFloat(), 1f)
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        scroll.addView(chatText)
        root.addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))

        talkButton = Button(this).apply {
            text = "🎙 কথা বলা শুরু করুন"
            isAllCaps = false
            textSize = 16f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setBackgroundColor(Color.rgb(76, 110, 245))
            setOnClickListener { startListening() }
        }
        root.addView(talkButton, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(56)))

        setContentView(root)
    }

    private fun requestMicrophone() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 201)
        } else {
            statusText.text = "প্রস্তুত—বাটনে চাপুন"
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 201 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            statusText.text = "প্রস্তুত—বাটনে চাপুন"
        } else if (requestCode == 201) {
            statusText.text = "মাইক পারমিশন ছাড়া কথা বলা যাবে না"
        }
    }

    private fun startListening() {
        if (isBusy) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestMicrophone()
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "বাংলায় বলুন…")
        }
        try {
            startActivityForResult(intent, 77)
        } catch (_: Exception) {
            Toast.makeText(this, "এই ডিভাইসে ভয়েস রেকগনিশন পাওয়া যায়নি", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 77 && resultCode == RESULT_OK) {
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!text.isNullOrBlank()) sendPrompt(text)
        }
    }

    private fun sendPrompt(prompt: String) {
        if (isBusy) return
        appendLine("আপনি: $prompt")
        statusText.text = "উত্তর তৈরি হচ্ছে…"
        isBusy = true
        talkButton.isEnabled = false
        history.put(JSONObject().put("role", "user").put("content", prompt))

        Thread {
            try {
                val reply = callAi(prompt)
                history.put(JSONObject().put("role", "assistant").put("content", reply))
                runOnUiThread {
                    appendLine("সহকারী: $reply")
                    statusText.text = "উত্তর দিচ্ছি…"
                    tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "reply")
                    isBusy = false
                    talkButton.isEnabled = true
                    statusText.text = "আবার কথা বলতে বাটনে চাপুন"
                }
            } catch (error: Exception) {
                runOnUiThread {
                    appendLine("ত্রুটি: ${error.message ?: "সংযোগ করা যায়নি"}")
                    statusText.text = "সংযোগ ব্যর্থ হয়েছে"
                    isBusy = false
                    talkButton.isEnabled = true
                }
            }
        }.start()
    }

    private fun callAi(prompt: String): String {
        val messages = JSONArray()
        messages.put(
            JSONObject()
                .put("role", "system")
                .put("content", "আপনি একজন সহায়ক বাংলা ভয়েস সহকারী। সংক্ষেপে, সহজ বাংলায় উত্তর দিন।")
        )
        for (i in 0 until history.length()) {
            messages.put(history.getJSONObject(i))
        }

        val payload = JSONObject()
            .put("model", "openai-fast")
            .put("messages", messages)
            .put("temperature", 0.7)

        val request = Request.Builder()
            .url("https://text.pollinations.ai/openai")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            val root = JSONObject(raw)
            val reply = root.optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content")
                ?.trim()
                .orEmpty()
            if (reply.isBlank()) throw IllegalStateException("কোনো উত্তর পাওয়া যায়নি")
            return reply
        }
    }

    private fun appendLine(line: String) {
        chatText.append(line + "\n\n")
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
