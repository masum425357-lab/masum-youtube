# Gemini বাংলা

An Android Bengali voice assistant and chat app powered by Gemini through a secure Cloudflare Worker proxy.

## What it does

- Chat with Gemini in Bengali using text or voice input.
- Reads Gemini replies aloud using Android Text-to-Speech in Bengali (bn-BD) when available.
- Uses the Gemini 2.5 Flash model through a Cloudflare Worker proxy.
- The Gemini API key stays on the server and is never stored in the APK.

## Proxy setup

1. Create a Gemini API key in Google AI Studio.
2. Deploy the Worker in the `worker` directory by following `worker/README.md`.
3. Add these repository secrets in GitHub under Settings > Secrets and variables > Actions:
   - `GEMINI_PROXY_URL` - the deployed Worker URL
   - `GEMINI_PROXY_TOKEN` - the same app token you set in the Worker
4. Push to `main` or run the Build Gemini APK workflow manually.

## Privacy and requirements

- An internet connection is required for every Gemini request.
- Voice input uses Android's speech recognition and requires microphone permission.
- Prompts are sent to your Worker, which forwards them to Google's Gemini API.
- The Gemini API key is stored only as a Cloudflare Worker secret.

## Build

```bash
./gradlew assembleDebug -PPROXY_URL="https://your-worker.workers.dev" -PPROXY_TOKEN="your-app-token"
```

## Package

- Application ID: `com.masum.voice`
- Kotlin package: `com.masum.youtube`
