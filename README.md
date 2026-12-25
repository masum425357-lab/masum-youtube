# Gemini বাংলা

An Android Bengali voice assistant and chat app powered by the Gemini API.

## What it does

- Chat with Gemini in Bengali using text or voice input.
- Reads Gemini replies aloud using Android Text-to-Speech in Bengali (bn-BD) when available.
- Uses the Gemini 2.5 Flash model through the Gemini REST API.
- Stores the Gemini API key locally on the device.

## API key setup

This app requires a Gemini API key. The app does not use Firebase AI Logic and does not include a server-side proxy.

1. Open Google AI Studio and create a Gemini API key.
2. Install and open the app.
3. Tap the **API Key** button.
4. Paste the key and tap **সেভ করুন**.

The key is stored in the app's private SharedPreferences storage and is sent directly to the Gemini API with each request. Do not commit a real API key to this repository.

## Privacy and requirements

- An internet connection is required for every Gemini request.
- Voice input uses Android's speech recognition and requires microphone permission.
- Prompts are sent to Google's Gemini API for processing.

## Build

```bash
./gradlew assembleDebug
```

## Package

- Application ID: `com.masum.voice`
- Kotlin package: `com.masum.youtube`
