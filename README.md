# Snap Wingman (Android starter MVP)

A small Kotlin Android Studio starter project for a floating, user-triggered reply helper.

## What it does
- Adds a floating `W` button using Android's Accessibility overlay.
- Reads visible accessibility text only after the user taps the button.
- Shows three offline Hinglish reply suggestions.
- Tapping a suggestion copies it to the clipboard; it never sends a Snapchat message.
- Does not store or upload chat text.

## Important limitations
- This is an MVP, not a finished AI app. Snapchat may expose little or no chat text through Android accessibility nodes; if so, suggestions will be generic.
- No OCR/MediaProjection or cloud AI is included yet.
- Accessibility access is powerful. Android displays a warning. Use only on your own device and disable the service when not using it.
- Do not use it for bulk adding, scraping profiles, or unsolicited automated messaging.

## Build
1. Open this folder in Android Studio (current stable version).
2. Let Gradle sync.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install the debug APK on your Android phone.
5. Open Snap Wingman and enable its service in Android Accessibility settings.

If Android Studio requests a newer compile SDK, install it via SDK Manager.
