******

### Release history

******

# v1.0.2

###### 2026/12/05

* `Fix` Issue where, with the appearance following AutoJs6 and a system language or night mode different from AutoJs6, the screens sometimes showed the system language and night mode for a moment (such as a black flash) when a screen of the plugin opened or was returned to, or after the appearance changed in the settings; after an appearance change is confirmed in the settings, the choice dialog now closes before the screen refreshes instead of staying over the refreshed screen for about two seconds
* `Fix` When the plugin appearance differs from the system (for example a light system with the plugin following a dark AutoJs6), the splash screen of a cold start was drawn in the system's night mode and then jumped to the plugin's. The plugin now tells the system its appearance, so on Android 12 and later, from the second start after installation, the splash screen uses it right away (on Android 11 and earlier the splash screen still follows the system). When AutoJs6's night mode is set to follow the system, the splash screen also changes with the system after it switches between light and dark, instead of keeping the night mode from before the switch
* `Improvement` Links on the release history page now show as link text that opens in the browser when tapped, instead of their raw markup
* `Improvement` Updated the links to autojs6.com to their GitHub addresses (the domain expires in March 2027)

# v1.0.1

###### 2026/11/20

* `Improvement` The release history page now expands and collapses by version: a collapsed version shows its date and the number of entries per category, an expanded one names each category once; all versions can be expanded or collapsed at once, and the newest one opens expanded; the page is titled "Release history" (formerly "Version history") with the plugin name as the subtitle, and its entries in the "About" section of the settings and in the update dialog are renamed to match

# v1.0.0

###### 2026/11/08

* `Hint` Processing media with video / audio in scripts needs AutoJs6 6.8.1 (internal build 6641) or later; the plugin screens, the timeline editor and the Studio recorder do not depend on AutoJs6
* `Hint` See the [video](https://supermonster003.github.io/AutoJs6-Documentation/#/video) and [audio](https://supermonster003.github.io/AutoJs6-Documentation/#/audio) chapters of the AutoJs6 documentation for the script API
* `Feature` Video processing: trim, join, speed (0.25x - 8x), scale, rotate, crop and flip, text or image watermarks, audio track extraction or removal, and transcoding (H.264, or H.265 where the device supports it)
* `Feature` Frames, thumbnails and GIF: PNG / JPG files or Image objects, and a built-in GIF encoder (palette, dithering, looping)
* `Feature` Audio processing: trim, join, mix (scaled down automatically when it would clip), volume and fades, speed, and conversion to M4A / WAV / FLAC / OGG (OGG needs Android 10+)
* `Feature` Multi-track composition with video.compose: up to 8 video tracks and 16 audio tracks, 7 transitions, text / image overlays and subtitles
* `Feature` Subtitles: SRT reading and writing and a basic subset of ASS, burned into the picture with video.burnSubtitles, and video.subtitles.parse / write for subtitle files
* `Feature` AutoJs6 script modules video / audio (AutoJs6 6.8.1, Rhino, Node.js and Bun): every processing method has an xxxAsync form and a progress callback, and stopping the script cancels its tasks
* `Feature` Studio screens: media library, toolbox, task queue and settings; the appearance follows AutoJs6 or uses its own language, night mode and theme color, and the settings guide you to all files access and unrestricted battery use
* `Feature` Toolbox wizards: one wizard per processing feature, with forms that show defaults and ranges, and a result page with the output, the media information and the equivalent script
* `Feature` Timeline editor: multi-track editing, transitions, overlay and subtitle editing, live preview, undo / redo, projects saved as .slate.json, and export into the task queue
* `Feature` Code generation: the wizards, the timeline and the recorder show the equivalent complete script, ready to copy or to open in AutoJs6 as a new script
* `Feature` Studio recorder: microphone, device audio (Android 10+) or both, M4A / WAV, pause / resume, recording with the screen off and controls in the notification
* `Feature` Long tasks run in a foreground service with a progress notification; the settings choose the hardware encoder preference and how many tasks run at once (1 - 2)
* `Feature` Outputs without a path go to the 3-Slate Studio folders under Movies, Music and Pictures and are registered in the media library
* `Feature` Update check: reads the official plugin index at most once every 12 hours when the home screen opens, and a release can be ignored
* `Feature` A single APK for every ABI: the only native library comes from Jetpack Compose and is aligned to 16 KB memory pages
* `Feature` Screens, README, Plugin Center instructions and changelog in 10 languages
* `Dependency` Attach Jetpack Media3 1.10.1 (Transformer, Effect, Muxer, ExoPlayer and UI, for processing and previews)
* `Dependency` Attach Jetpack Compose BOM 2026.09.00 (the plugin screens)
* `Dependency` Attach AndroidX Activity Compose 1.13.0
* `Dependency` Attach Navigation Compose 2.10.2
* `Dependency` Attach AndroidX Core KTX 1.18.0
* `Dependency` Attach Material Color Utilities (MaterialKolor) 4.1.1 (theme color of the plugin screens)
