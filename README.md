# Hall of Fame

Native Android music player, built with Kotlin and AndroidX Media3.

## Starter milestone
- Native Android application structure
- Select an audio file using Android's document picker
- Play and pause audio through AndroidX Media3 ExoPlayer
- GitHub Actions workflow to build and publish a debug APK artifact

## Build
The GitHub Actions workflow builds `app-debug.apk` on pushes to `main` and on manual workflow runs.

## Current limitations
This is the first playback foundation, not the finished player. Background media-session controls, playlists, crossfade, sleep timer, artist gallery, and the custom DSP engine are not implemented yet.
