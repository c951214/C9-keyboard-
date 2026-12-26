# C9 Keyboard (GitHub-ready Android Studio project)

This project is a starter implementation for the C9 Keyboard app. It includes:
- Android Input Method (IME) keyboard service.
- Quick-message saving and controlled character-by-character typing.
- Typing delay setting.
- A C9 control screen with the supplied 22-second video looping as its full-screen background.
- Sound ON/OFF control for the background video.
- A configurable number-completion threshold saved in app preferences.

## Open/build
1. Upload the complete `C9Keyboard` folder to a GitHub repository.
2. Open the folder in Android Studio (Giraffe or newer recommended).
3. Let Gradle sync, then select **Build > Build APK(s)**.
4. Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

A GitHub Actions workflow is included at `.github/workflows/android.yml`; it builds a debug APK and uploads it as an Actions artifact.

## Important Android limitation
A third-party keyboard can commit text into the currently focused input field. It cannot reliably press another app's Send button or silently send messages across apps. The user must review and tap Send. This project does not bypass app protections or automate sending messages.

## Current implementation status
This is a starter source project, not a tested release APK. The number threshold is stored in settings; full live auto-number detection, a true system-wide floating overlay, and per-character auto-submit behavior still need implementation and device testing. The supplied video is shown in the C9 app control screen; it is not injected over another app's UI.
