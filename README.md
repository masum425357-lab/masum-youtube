# Masum Voice

An Android Bengali voice assistant powered entirely on-device by Gemini Nano.

## Features

- Opens directly into a Bengali voice assistant.
- No API key, proxy URL, or app token is required.
- Speech is recognised on the device, answered by Gemini Nano, and spoken aloud with Android TTS.
- The model downloads automatically on supported devices at first launch.
- Conversation data stays on the device.

## Requirements

- Android 8.0 (API 26) or newer.
- A device that supports Gemini Nano through Android AICore.
- Bengali speech recognition and TTS support are recommended for the best voice experience.

## Build

```bash
./gradlew assembleDebug
```

No Gradle properties or repository secrets are needed.

## Package

- Application ID: `com.masum.voice`
- Kotlin package: `com.masum.youtube`
