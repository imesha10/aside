# Aside

Text yourself. Each topic is a thread, and each thought is a text you can come back to later.

<img src="docs/home.png" width="320" alt="The main list of threads">

## Install on a Galaxy S23

1. On the phone, open this repo's **Releases** page and download the `.apk`.
2. Samsung blocks apps from outside its stores while Auto Blocker is on. Turn it off in Settings, Security and privacy, Auto Blocker. You can turn it back on afterwards, but it has to be off again for each update.
3. Open the file, and allow your browser to install unknown apps when asked.
4. In some countries, and in more from 2027, Android asks for a one-time setup before it installs apps from developers who have not registered with Google. If that appears, follow it once.

## Update

Download the newer APK and open it. Your texts are kept. Do not uninstall first, because that deletes them.

## Back up

In the app: Settings, Save a backup file. Restoring only adds what is missing.

## Privacy

Aside asks for no permissions at all, not even internet. Your texts stay on the phone, apart from Android's own encrypted backup if you use it, and any backup file you save yourself.

## Build it yourself

You need JDK 21 and the Android SDK. Run `./gradlew assembleDebug`. The APK lands in `app/build/outputs/apk/debug`.

## Credits

Google Sans (SIL Open Font License 1.1) and Material Symbols (Apache 2.0). Both licenses are in `licenses/`.
