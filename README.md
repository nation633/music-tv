# Music

A music player for Android TV (and phone) with an Apple Music-inspired design. It plays from YouTube Music.

This is a modified version of **[BitChord](https://github.com/kushagrasinghx/BitChord)** by Kushagra Singh and contributors, licensed under the **GNU GPL v3** (see `LICENSE`). Changes in this fork: new Apple Music-style TV and phone design, renamed to "Music", updates and BitChord branding removed from the visible UI, and a continue-across-devices design (see `APPLE_MUSIC_DESIGN.md`, `CROSS_DEVICE_DESIGN.md`). The original README is kept as `UPSTREAM_README.md`. This project is not affiliated with the BitChord authors.

- Package: `com.music.bitchord` · version 1.10.1

## Install on an Android TV

1. On the TV, install the free **Downloader** app (by AFTVnews) from the Play Store.
2. Open Downloader and type the short link or code given in the latest release notes, or the direct link:
   `https://github.com/nation633/music-tv/releases/latest/download/Music-TV.apk`
3. Choose **Install**. If asked, allow Downloader to install unknown apps.

The TV APK is for 32-bit ARM TVs (armeabi-v7a), which covers most Android TV boxes and TVs. A phone APK (arm64) is also attached to each release as `Music-phone.apk`.

Both APKs are debug-signed. If you already have a build signed with a different key installed, uninstall it first.

## Build from source
See `UPSTREAM_README.md` and `CONTRIBUTING.md` for the full toolchain. In short: install the Android SDK and JDK 17, set `sdk.dir` in `local.properties`, then build the `:tv` (TV) or `:app` (phone) module with Gradle's `assembleDebug` task.
