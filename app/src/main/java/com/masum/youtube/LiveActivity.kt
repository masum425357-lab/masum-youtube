package com.masum.youtube

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Bundle
import android.util.Base64
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class LiveActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private val client = OkHttpClient.Builder()
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private var recordingThread: Thread? = null

    @Volatile private var streaming = false
    @Volatile private var setupComplete = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
        requestMicrophoneOrStart()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(32), dp(24), dp(24))
            setBackgroundColor(Color.rgb(10, 12, 18))
        }

        val title = TextView(this).apply {
            text = "Gemini Live"
            setTextColor(Color.WHITE)
            textSize = 30f
            gravity = Gravity.CENTER
        }
        root.addView(title)

        statusText = TextView(this).apply {
            text = "সংযোগ করা হচ্ছে…"
            setTextColor(Color.rgb(157, 180, 255))
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(28))
        }
        root.addView(statusText)

        val stopButton = Button(this).apply {
            text = "কথা বলা বন্ধ করুন"
            isAllCaps = false
            setOnClickListener { finish() }
        }
        root.addView(stopButton)

        val chatButton = Button(this).apply {
            text = "টেক্সট চ্যাট"
            isAllCaps = false
            setOnClickListener {
                startActivity(Intent(this@LiveActivity, MainActivity::class.java))
            }
        }
        root.addView(chatButton)

        setContentView(root)
    }

    private fun requestMicrophoneOrStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 201)
        } else {
            startSession()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 201 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startSession()
        } else if (requestCode == 201) {
            statusText.text = "মাইক permission ছাড়া Live মোড চলবে না"
        }
    }

    private fun startSession() {
        statusText.text = "সংযোগ করা হচ্ছে…"
        Thread {
            try {
                val token = fetchToken()
                runOnUiThread { connectWebSocket(token) }
            } catch (error: Exception) {
                showError(error.message ?: "সংযোগ করা যায়নি")
            }
        }.start()
    }

    private fun fetchToken(): String {
        val proxyUrl = BuildConfig.PROXY_URL.trim().trimEnd('/')
        if (proxyUrl.isBlank()) throw IllegalStateException("Proxy URL কনফিগার করা হয়নি")

        val request = Request.Builder()
            .url("$proxyUrl/token")
            .header("X-App-Token", BuildConfig.PROXY_TOKEN)
            .post("{}".toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val message = try {
                    JSONObject(raw).optString("error", "HTTP ${response.code}")
                } catch (_: Exception) {
                    "HTTP ${response.code}"
                }
                throw IllegalStateException(message)
            }
            val token = JSONObject(raw).optString("token").trim()
            if (token.isBlank()) throw IllegalStateException("Live token পাওয়া যায়নি")
            return token
        }
    }

    private fun connectWebSocket(token: String) {
        val encoded = URLEncoder.encode(token, "UTF-8")
        val url = "wss://generativelanguage.googleapis.com/ws/" +
            "google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent" +
            "?access_token=$encoded"

        val request = Request.Builder().url(url).build()
        webSocket = client.newWebSocket(request, socketListener)
    }

    private val socketListener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            sendSetup(webSocket)
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            handleServerMessage(text)
        }

        override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
            handleServerMessage(bytes.utf8())
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            showError(t.message ?: "Live সংযোগ বিচ্ছিন্ন হয়েছে")
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            stopMicrophone()
        }
    }

    private fun sendSetup(webSocket: WebSocket) {
        val setup = JSONObject().put(
            "setup",
            JSONObject()
                .put("model", "models/gemini-live-2.5-flash-native-audio")
                .put(
                    "generationConfig",
                    JSONObject().put("responseModalities", JSONArray().put("AUDIO"))
                )
                .put(
                    "systemInstruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put(
                                "text",
                                "আপনি একজন সহায়ক বাংলা ভয়েস সহকারী। সংক্ষেপে বাংলায় উত্তর দিন।"
                            )
                        )
                    )
                )
        )
        webSocket.send(setup.toString())
    }

    private fun handleServerMessage(text: String) {
        try {
            val message = JSONObject(text)
            if (message.has("setupComplete")) {
                setupComplete = true
                statusText.text = "শুনছি… বাংলায় কথা বলুন"
                startMicrophone()
                return
            }

            val content = message.optJSONObject("serverContent") ?: return
            if (content.optBoolean("interrupted")) {
                stopPlayback()
            }

            if (content.optBoolean("turnComplete")) {
                statusText.text = "শুনছি… বাংলায় কথা বলুন"
            }

            val turn = content.optJSONObject("modelTurn") ?: return
            val parts = turn.optJSONArray("parts") ?: return
            for (index in 0 until parts.length()) {
                val part = parts.optJSONObject(index) ?: continue
                val inline = part.optJSONObject("inlineData")
                    ?: part.optJSONObject("inline_data")
                    ?: continue
                val data = inline.optString("data")
                if (data.isNotBlank()) {
                    playPcm(Base64.decode(data, Base64.DEFAULT))
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun startMicrophone() {
        if (streaming) return
        val minBuffer = AudioRecord.getMinBufferSize(
            16000,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = maxOf(minBuffer, 3200)

        val record = AudioRecord.Builder()
            .setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(16000)
                    .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .build()

        if (record.state != AudioRecord.STATE_INITIALIZED) {
            record.release()
            showError("মাইক চালু করা যায়নি")
            return
        }

        audioRecord = record
        record.startRecording()
        streaming = true

        recordingThread = Thread {
            val samples = ShortArray(1600)
            while (streaming) {
                val count = record.read(samples, 0, samples.size)
                if (count <= 0) continue
                val bytes = ByteArray(count * 2)
                for (i in 0 until count) {
                    val value = samples[i].toInt()
                    bytes[i * 2] = (value and 0xFF).toByte()
                    bytes[i * 2 + 1] = ((value shr 8) and 0xFF).toByte()
                }
                val payload = JSONObject().put(
                    "realtimeInput",
                    JSONObject().put(
                        "mediaChunks",
                        JSONArray().put(
                            JSONObject()
                                .put("mimeType", "audio/pcm;rate=16000")
                                .put("data", Base64.encodeToString(bytes, Base64.NO_WRAP))
                        )
                    )
                )
                webSocket?.send(payload.toString())
            }
        }.apply { start() }
    }

    private fun playPcm(data: ByteArray) {
        if (data.isEmpty()) return
        if (audioTrack == null) {
            val minBuffer = AudioTrack.getMinBufferSize(
                24000,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(24000)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(maxOf(minBuffer, 4096))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            audioTrack?.play()
        }
        audioTrack?.write(data, 0, data.size)
    }

    private fun stopPlayback() {
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.play()
        } catch (_: Exception) {
        }
    }

    private fun stopMicrophone() {
        streaming = false
        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }
        try {
            audioRecord?.release()
        } catch (_: Exception) {
        }
        audioRecord = null
        recordingThread = null
    }

    private fun showError(message: String) {
        runOnUiThread { statusText.text = message }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        streaming = false
        webSocket?.close(1000, "bye")
        webSocket = null
        stopMicrophone()
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null
        super.onDestroy()
    }
}
