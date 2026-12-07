# Depth Clock

Android live wallpaper with a clock and a foreground subject layer.

## Build on GitHub (no Android Studio required)

1. Upload this project to your private GitHub repository, keeping the `.github/workflows/android.yml` file.
2. Open the repository's **Actions** tab.
3. Select **Build Depth Clock APK** and choose **Run workflow**. A push to `main` or `master` also starts a build.
4. When the run finishes, open it and download the `DepthClock-debug-apk` artifact.
5. Extract the downloaded artifact ZIP on your Android phone. It contains `app-debug.apk`.

The workflow uses JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3, and Android SDK 35.

## App use

1. Install the APK.
2. Open **Depth Clock** and choose the background wallpaper image.
3. Choose a transparent PNG of the foreground subject. It should have the same dimensions/aspect ratio and alignment as the background image.
4. Tap **Activar live wallpaper** and confirm it in Android's wallpaper picker.

Minimum Android version: 8.0 (API 26). The target device, Android 12, is supported.
