# Masum Voice

A real-time Bengali voice companion and storyteller for Android, powered by the Gemini Live API through Firebase AI Logic.

## What it does

- Talk naturally with Masum, a warm and expressive Bengali storyteller.
- Ask for a story, continue it across turns, or have an open conversation.
- Uses Gemini Live native audio for low-latency, emotional speech.
- Keeps the Gemini API key off the device. Firebase AI Logic authorizes requests server-side.
- Runs on Android 7 (API 24) through Android 17 (API 37).

## Firebase setup

This app needs a Firebase project before it can connect to Gemini Live:

1. Create a Firebase project and register the Android app with package name `com.masum.voice`.
2. Enable AI Logic and choose the Gemini Developer API backend.
3. Turn on App Check. For local development, register the debug App Check token shown in Logcat.
4. Download `google-services.json` and place it in the `app/` directory.
5. Enable the Gemini Developer API and verify that the `gemini-4-live` model is available to your project.

No Gemini API key is placed in the Android app. Firebase AI Logic handles authorization with a Google-managed backend service.

## Privacy and requirements

- An internet connection is required for every voice session.
- Microphone audio is streamed to Gemini Live while a conversation is active.
- The app requests only internet, network-state and microphone permissions.

## Build

```bash
./gradlew assembleDebug
```
