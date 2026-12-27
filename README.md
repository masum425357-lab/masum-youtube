# Masum Voice

An Android Bengali voice assistant that talks to Gemini through your own proxy (for example a Cloudflare Worker).

## Features

- Opens directly into a Bengali voice assistant.
- No API key or app token is required inside the app.
- You only need to set a Proxy URL once in Settings.
- The proxy (server side) holds the Gemini API key; the app never sees it.
- Speech is recognised on the device, answered through the proxy, and spoken aloud with Android TTS.
- Conversation data stays on the device.

## Setup

1. Open the app.
2. Tap "Proxy সেটিংস".
3. Enter your Worker URL (for example https://your-worker.workers.dev).
4. Optionally set an app token if your worker requires one.
5. Start chatting by text or voice.

## Build

```bash
./gradlew assembleDebug
```

No Gradle properties or repository secrets are needed.

## Package

- Application ID: `com.masum.voice`
- Kotlin package: `com.masum.youtube`
