# Gemini বাংলা

An Android Bengali voice assistant with real-time Gemini Live conversation through a secure Cloudflare Worker proxy.

## What it does

- Opens directly into a live voice conversation with Gemini.
- Streams microphone audio and plays Gemini's spoken reply in real time.
- Falls back to a text chat screen for typed conversation.
- The Gemini API key stays on the server and is never stored in the APK.
- Uses short-lived ephemeral tokens for each Live session.

## Proxy setup

1. Create a Gemini API key in Google AI Studio.
2. Deploy the Worker in the `worker` directory by following `worker/README.md`.
3. Add these repository secrets in GitHub under Settings > Secrets and variables > Actions:
   - `GEMINI_PROXY_URL` - the deployed Worker URL
   - `GEMINI_PROXY_TOKEN` - the same app token you set in the Worker
4. Push to `main` or run the Build Gemini APK workflow manually.

## Privacy and requirements

- An internet connection is required.
- Microphone permission is required for Live voice mode.
- Audio is streamed to Gemini through the Worker, which mints short-lived tokens.
- The Gemini API key is stored only as a Cloudflare Worker secret.

## Build

```bash
./gradlew assembleDebug -PPROXY_URL="https://your-worker.workers.dev" -PPROXY_TOKEN="your-app-token"
```

## Package

- Application ID: `com.masum.voice`
- Kotlin package: `com.masum.youtube`
