# Thor Watch and Play

A small app for the **AYN Thor** dual-screen handheld: play a game on one screen while a video plays on the other.

Pick a video app (YouTube, Netflix, Prime Video, Disney+, Paramount+, Plex, Twitch, VLC, Chrome and others, whichever are installed), then a layout. Disney+, Paramount+ and Prime Video have a "Get" tile that opens the Play Store while they are not installed.

- **Game on top, video below**: best for most games.
- **Video on top, game below**: best for Game Boy, Game Gear and other small-screen games.
- **Back to normal**: [ES-DE](https://es-de.org) on top, ES-DE Companion below.

It works with touch or the controller.

## Install

Get `WatchAndPlay.apk` from the [latest release](https://github.com/Airwhale/thor-watch-and-play/releases/latest) and open it on the Thor. `ScreenVolume.apk` is optional, see below.

## Volume

With the helper app Thor Screen Volume (`ScreenVolume.apk`), two sliders set the top and bottom screen's volume separately. The bottom level is AYN's own setting (0 to 15); the normal media volume is the top screen's.

The helper has no screen of its own and needs one setup step from a PC, see [screenvolume](screenvolume/README.md). Without it the sliders are simply not shown.

With [Thor Focus Guard](https://github.com/Airwhale/thor-focus-guard) 3.8 or newer, touching the video while a game runs shows the same two sliders as **Game** and **Video**, without taking the controller away from the game.

## How it works

ES-DE opens each game on the screen it is on itself, so the app starts the video app on one display and moves ES-DE to the other with `ActivityOptions.setLaunchDisplayId`. ES-DE is started last because Android gives the controller to the screen that was started or touched last. Both apps keep their own sound.

[Thor Focus Guard](https://github.com/Airwhale/thor-focus-guard) 3.4 or newer goes well with it: it stops stray touches on the video screen from taking the controller away from the game.

From a PC: `adb shell am start -n local.thor.watchandplay/.MainActivity --es layout game_bottom --es video com.google.android.youtube` (`layout` is `game_top`, `game_bottom` or `normal`).

## Video apps that turn the screen sideways

YouTube, Netflix and others ask for portrait, as on a phone. Make both screens ignore that once, from a PC:

```
adb shell cmd window set-ignore-orientation-request -d 0 true
adb shell cmd window set-ignore-orientation-request -d 4 true
```

`4` is the bottom screen. `false` puts it back.

## Build

`build.sh` builds and signs the APK (`screenvolume/build.sh` does the helper) without Gradle, using the Android SDK command-line tools. It expects a portable JDK 17 and SDK under `C:\game\tools\android-build`; change the `T=` line to point at yours. A signing key is created on the first build and is never committed.

## Licence

MIT
