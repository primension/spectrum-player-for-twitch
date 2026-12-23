<div align="center">
  <img src="docs/screenshots/spectrum-player-banner.jpg" alt="Spectrum Player for Twitch — Android Beta 0.6 banner with real live streams, chat and Settings shown inside iPhone 17 Pro showcase frames on a colourful background" width="100%" />
</div>

<h1 align="center">Spectrum Player for Twitch</h1>
<p align="center"><strong>Android Beta 0.6 · v0.6-beta</strong></p>
<p align="center">A fullscreen Twitch viewer for Android with live video, chat, Following, VODs, on-screen gesture hints and a hue slider that themes the whole app.</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android%20beta-0.6%C2%B7beta-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android Beta 0.6" />
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/build%20versionCode-348-0E0E10?style=flat-square" alt="versionCode 348" />
</p>

---

## Download

| Platform | Release | APK | Requirements |
|---|---|---|---|
| **Android** | **Beta 0.6** (`0.6-beta`) | [SpectrumPlayerForTwitch-Android-v0.6-beta.apk](https://github.com/primension/spectrum-player-for-twitch/releases/download/v0.6-beta/SpectrumPlayerForTwitch-Android-v0.6-beta.apk) | Android 8.0 or newer |

The APK is signed with the existing Spectrum / Primetime release key and installs as an update over earlier v2 builds of the Android app. No account is required to browse or watch.

---

## Contents

- [Highlights](#highlights)
- [Screenshots](#screenshots)
- [Setup and first start](#setup-and-first-start)
- [How to use the app](#how-to-use-the-app)
  - [Landing page and discovery](#landing-page-and-discovery)
  - [Portrait player](#portrait-player)
  - [Landscape player and gestures](#landscape-player-and-gestures)
  - [Chat](#chat)
  - [Speech-to-text](#speech-to-text)
  - [VODs, channel page and user profiles](#vods-channel-page-and-user-profiles)
  - [Picture-in-Picture](#picture-in-picture)
  - [Landing page gestures and panels](#landing-page-gestures-and-panels)
  - [Hints and color themes](#hints-and-color-themes)
- [Settings reference](#settings-reference)
- [Defaults](#defaults)
- [Privacy and data](#privacy-and-data)
- [Build from source](#build-from-source)
- [Troubleshooting](#troubleshooting)
- [Notes and trademarks](#notes-and-trademarks)

---

## Highlights

- **Live streams in portrait or landscape** — 16:9 portrait video with Chat/Following underneath, or fullscreen landscape video with a resizable side panel over the right edge.
- **Adaptive smooth playback** — lightweight injected player cleanup, hardware WebView layer, 128px pre-blur background rendering, configurable blur/rate/zoom, and a built-in TestUFO performance test with **Apply to stream**.
- **Full Twitch chat** — Twitch badges and emotes, native emotes, plus **7TV**, **BetterTTV** and **FrankerFaceZ** emotes/badges; animated emotes and GIFs; searchable emote picker, autocomplete, recently used emotes and reply support.
- **Guided gestures and hints** — on-screen accent bubbles show swipe, drag-to-resize, fullscreen, rotate and SPECTRUM controls in portrait and landscape, one hint at a time; toggle them in **Settings → Video → Show hints**.
- **Hue accent slider and border opacity** — one hue slider recolors buttons, borders, switches, LIVE labels, the header/footer accents, player hints, speech bubble and settings previews; **Portrait border opacity** fades the accent border from 100% down to 0% for a clean, square-cornered portrait player.
- **VODs and previous streams** — open a streamer's channel sheet from the **LIVE WATCHING … ›** label or Chat Settings and play recent VODs/archives right in the embedded player.
- **Channel page and user cards** — open the streamer's Twitch home page, or tap a username in chat to view their avatar, live status, followers, join date and bio, with actions to watch live or open their page/videos.
- **In-app mini PiP and system PiP** — swipe down on the portrait video to shrink it into a draggable mini player over the landing page; tap it to restore or use its **X** to close. System PiP can open automatically when you swipe up to minimize.
- **Optional speech-to-text** — hold the video or hold **SPECTRUM** to dictate, release for the result bubble with **Send** and **Undo**; stream volume ducks automatically while you speak.
- **Dark, fullscreen UI** — edge-to-edge immersive layout, custom rounded panel seams, pull-to-refresh landing page and a static **SPECTRUMPLAYER** header.

---

## Screenshots

All screenshots below are **real captures from Spectrum Player for Twitch** running live Twitch streams on Android. The landing page and player showcase images place those captures inside an **iPhone 17 Pro showcase frame** with a background matched to the app's accent colors. Channels, stream titles, games, chat messages and emotes shown belong to their creators and were live at capture time.

**Landing pages** — fresh real captures in iPhone 17 Pro frames, each with its own accent color and matching background: **Following (green)**, **Discover (magenta)**, **Categories (cyan)** and **Live Channels (orange)**:

<p align="center">
  <img src="docs/screenshots/android-showcase-landing-following.jpg" alt="Following landing page in an iPhone 17 Pro frame with a cool green and teal background — green accent, live followed channels, stream thumbnails, viewer counts and frosted bottom navigation" width="44%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-landing-discover.jpg" alt="Discover landing page in an iPhone 17 Pro frame with a cool magenta and purple background — magenta accent, live channels, recommended channels and categories with preview pictures" width="44%" />
</p>
<p align="center"><sub><b>Following (green)</b> &nbsp;·&nbsp; <b>Discover (magenta)</b></sub></p>

<p align="center">
  <img src="docs/screenshots/android-showcase-landing-categories.jpg" alt="Browse Categories landing page in an iPhone 17 Pro frame with a cool cyan, blue and purple background — cyan accent and grid of real Twitch game artworks" width="44%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-landing-live-channels.jpg" alt="Browse Live Channels landing page in an iPhone 17 Pro frame with a cool orange, pink and purple background — orange accent and live Twitch channels sorted by viewers" width="44%" />
</p>
<p align="center"><sub><b>Categories (cyan)</b> &nbsp;·&nbsp; <b>Live Channels (orange)</b></sub></p>

**Settings and hue themes** — Playback, Video, Performance, Portrait, Chat and Integrations, shown in magenta and purple accents:

<p align="center">
  <img src="docs/screenshots/android-showcase-settings-top.jpg" alt="Settings page in an iPhone 17 Pro frame — Playback, Video, Performance and Portrait previews in magenta accent with Show hints enabled" width="30%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-settings-opacity0.jpg" alt="Settings page in an iPhone 17 Pro frame — Portrait border opacity at 0%, Accent color #F247FF, Chat toggles and Integrations" width="30%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-settings-integrations.jpg" alt="Settings page in an iPhone 17 Pro frame — purple accent with Chat toggles, emote size and Integrations" width="30%" />
</p>
<p align="center"><sub><b>Settings — Playback / Video / Performance</b> &nbsp;·&nbsp; <b>Portrait border opacity 0% + Accent color</b> &nbsp;·&nbsp; <b>Chat &amp; Integrations</b></sub></p>

**Portrait player — LIVE CHAT** — real live channels with chat and on-screen hints:

<p align="center">
  <img src="docs/screenshots/android-showcase-portrait-quin69-green.jpg" alt="Portrait player in an iPhone 17 Pro frame — Quin69 live Path of Exile 2 stream with LIVE CHAT, Twitch badges and emotes in green accent" width="30%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-portrait-jokerd-hint.jpg" alt="Portrait player in an iPhone 17 Pro frame — JokerdTV live World of Warcraft stream with the Swipe up to show followed channels hint, magenta accent and 0% border opacity" width="30%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-portrait-itskatchii-cyan.jpg" alt="Portrait player in an iPhone 17 Pro frame — itsKatchii live IRL stream with LIVE CHAT and Swipe down to go back hint in cyan accent" width="30%" />
</p>
<p align="center"><sub><b>Quin69 — LIVE CHAT (green)</b> &nbsp;·&nbsp; <b>JokerdTV — swipe hint, 0% border opacity (magenta)</b> &nbsp;·&nbsp; <b>itsKatchii — swipe hint (cyan)</b></sub></p>

**Portrait player — FOLLOWED CHANNELS** — the Following box active in portrait, with the live followed-channel list, viewer counts, quick Unfollow button and the **Swipe up again to show Chat** hint across magenta, cyan, orange and green accents:

<p align="center">
  <img src="docs/screenshots/android-showcase-portrait-following-quin69-magenta.jpg" alt="Portrait player in an iPhone 17 Pro frame — Quin69 live Path of Exile 2 stream with Followed Channels box active, 30 live channels list, Swipe up again to show Chat hint and magenta accent" width="44%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-portrait-following-jokerd-cyan.jpg" alt="Portrait player in an iPhone 17 Pro frame — JokerdTV live World of Warcraft stream with Followed Channels box active, live followed-channel list, Swipe up again to show Chat hint and cyan accent" width="44%" />
</p>
<p align="center"><sub><b>Quin69 — FOLLOWED CHANNELS (magenta)</b> &nbsp;·&nbsp; <b>JokerdTV — FOLLOWED CHANNELS (cyan)</b></sub></p>

<p align="center">
  <img src="docs/screenshots/android-showcase-portrait-following-itskatchii-orange.jpg" alt="Portrait player in an iPhone 17 Pro frame — itsKatchii live IRL stream with Followed Channels box active, live followed-channel list, Swipe up again to show Chat hint and orange accent" width="44%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-portrait-following-zizaran-green.jpg" alt="Portrait player in an iPhone 17 Pro frame — Zizaran live Path of Exile 2 stream with Followed Channels box active, live followed-channel list, Swipe up again to show Chat hint and green accent" width="44%" />
</p>
<p align="center"><sub><b>itsKatchii — FOLLOWED CHANNELS (orange)</b> &nbsp;·&nbsp; <b>Zizaran — FOLLOWED CHANNELS (green)</b></sub></p>

**Landscape player** — Following, Chat, fullscreen and gesture hints:

<p align="center">
  <img src="docs/screenshots/android-showcase-landscape-jokerd-following.jpg" alt="Landscape player in an iPhone 17 Pro frame — JokerdTV live World of Warcraft gameplay with FOLLOWING panel and Swipe up to rotate hint in magenta accent" width="48%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-landscape-jokerd-chat.jpg" alt="Landscape player in an iPhone 17 Pro frame — JokerdTV live World of Warcraft gameplay with LIVE CHAT panel and Swipe right to hide chat hint in magenta accent" width="48%" />
</p>
<p align="center"><sub><b>JokerdTV — FOLLOWING + rotate hint</b> &nbsp;·&nbsp; <b>JokerdTV — LIVE CHAT + hide-chat hint</b> (magenta)</sub></p>

<p align="center">
  <img src="docs/screenshots/android-showcase-landscape-itskatchii-following.jpg" alt="Landscape player in an iPhone 17 Pro frame — itsKatchii live IRL stream with FOLLOWING panel and Swipe up to rotate hint in cyan accent" width="48%" />
  &nbsp;
  <img src="docs/screenshots/android-showcase-landscape-itskatchii-fullscreen.jpg" alt="Landscape player in an iPhone 17 Pro frame — itsKatchii live stream in fullscreen with blurred side bars and Swipe left to show Chat/Following hint in cyan accent" width="48%" />
</p>
<p align="center"><sub><b>itsKatchii — FOLLOWING + rotate hint</b> &nbsp;·&nbsp; <b>itsKatchii — fullscreen with blurred bars + swipe-left hint</b> (cyan)</sub></p>

<p align="center">
  <img src="docs/screenshots/android-showcase-landscape-zizaran-orange.jpg" alt="Landscape player in an iPhone 17 Pro frame — Zizaran live Path of Exile 2 stream with FOLLOWING panel and Swipe up to rotate hint in orange accent" width="76%" />
</p>
<p align="center"><sub><b>Zizaran — FOLLOWING + rotate hint</b> (orange)</sub></p>

> **What the showcase covers:** five accent hues driven by **Settings → Portrait → Accent color** — green `#51FF47`, magenta `#F247FF`, cyan `#47DEFF`, orange `#FF7D47` and purple `#9947FF` — with the four landing pages shown in green, magenta, cyan and orange, plus **Portrait border opacity** at both 100% and 0%, **Show hints** enabled, live Chat with Twitch and third-party emotes, following lists in portrait and landscape, landscape panels and fullscreen with blurred bars. The iPhone 17 Pro frames are presentation mockups; Spectrum Player for Twitch is an Android app.

---

## Setup and first start

1. **Install the APK.** On your phone, open `SpectrumPlayerForTwitch-Android-v0.6-beta.apk`. If Android asks, allow installation from the browser/file manager used to open it. The app is named **Spectrum Player for Twitch** on the launcher.
2. **Open the app.** It starts on the portrait landing page. No Twitch login is needed to browse or watch live streams, VODs or clips.
3. **Log in (optional).** Go to **Home → Profile** or **Settings → Profile** and choose **Log in with Twitch**. A short activation code is copied to the clipboard. Tap **Open browser** to sign in on Twitch's activation page in the in-app browser (the code is filled in automatically). Approve the login and return to the app; it updates automatically. You can also use the **Chrome** fallback button if needed. The app never asks for or stores your Twitch password.
4. **Pick a stream.** Tap any channel on **Home**, **Browse → Live Channels**, or in a category. Streams open in portrait first; rotate your phone (or use the **Rotate** button when auto-rotate is off) to enter landscape.
5. **Allow microphone access (optional).** The first time you hold **SPECTRUM** or hold on the video to dictate, Android asks for microphone permission. Speech-to-text requires a speech recognition service on the device.
6. **Choose your accent color.** Open **Settings → Portrait → Accent color** and drag the hue slider. Everything themed with the accent color updates live.
7. **Enable/disable background and PiP options.** Open **Settings → Playback**; see the [Settings reference](#settings-reference) below.
8. **Keep the phone phone-friendly.** **Settings → Video → Show hints** controls the in-app gesture and SPECTRUM hints.

**Updating:** install a newer APK over the existing app. The package name and signing key stay the same, so your settings, login, followed channels and saved colors are kept.

---

## How to use the app

### Landing page and discovery

The app opens on the portrait landing page with the static **SPECTRUMPLAYER** header (accent-colored `SPECTRUM`, white `PLAYER`, and `MADE FOR TWITCH.TV` below), a floating bottom navigation bar and a **SPECTRUM** footer.

- **Home** has three tabs:
  - **Following** — live followed channels, followed categories and an expandable Offline Channels list. Requires Twitch login.
  - **Discover** — recommended shelves, live channels, categories and **More** pages.
  - **Clips** — popular clips; more clips load as you scroll.
- **Browse** has:
  - **Categories** — three-column category grid with sorting.
  - **Live Channels** — viewer-sorted live channels with filtering and a **Search** option for live channels.
- **Activity** — notifications when followed channels go live (requires login).
- **Profile** — account status, log in / log out and app version.
- **Settings** — the gear at the right of the bottom navigation opens the full-screen settings page.
- **Pull down to refresh** — drag down from the top of the landing list to refresh the current tab; the list bounces smoothly as feedback.
- **Clips** open in your phone's default browser. Offline followed channels open their channel; if they have recent VODs, you can watch them from the channel sheet.

### Portrait player

- Top: 16:9 video. Below it: the active **LIVE CHAT** or **FOLLOWED CHANNELS** header with streamer actions, viewer count, stream title and uptime, followed by the Chat or Following panel and the **SPECTRUM** footer.
- Portrait always starts on **Chat** when you open a stream.
- Tap the **LIVE WATCHING &lt;streamer&gt; ›** label (or use **Chat Settings → Channel**) to open the streamer channel sheet with **Channel page** and **Videos & previous streams**.
- Tap **SPECTRUM** in the footer to open the floating chat input box; tap it again or close the keyboard to hide it. Hold **SPECTRUM** to dictate with speech-to-text when Chat is active.
- Swipe **up/down on the video** to switch between **Chat** and **Following**.
- Swipe **down on the video** to shrink it into the in-app mini PiP player and return to the landing page. The mini player stays above the landing page: drag it to move, tap it to restore the stream, or tap the **X** at its top-right to close it.
- When a stream opens from the landing page, the portrait swipe-up hints replay automatically.

### Landscape player and gestures

- Landscape opens with the video fullscreen and a full-height panel on the right. Landscape starts on **Following**; use the injected **Chat** / **Following** buttons beside the player cogwheel or swipe up/down on the video to switch.
- **Swipe right** in panel view to enter **fullscreen with blurred bars** (fit mode); **swipe left** in fullscreen to return to the active panel.
- **Pinch out/in** in landscape fullscreen/stretch modes: spread two fingers in fit mode to switch to **Stretched** (cover) mode, pinch in from Stretched to return to Fit.
- **Drag the panel seam** (the thin grip on the left edge of the side panel) to resize the Chat or Following panel. Widths are remembered for the session.
- **Injected player buttons** beside the player cogwheel (visible after tapping the video):
  - **Following** — open the Following panel
  - **Chat** — open the Chat panel
  - **Fullscreen** — fit mode with blurred bars
  - **Stretch** — zoomed cover mode
  - **Rotate** — appears only when phone auto-rotate is off
- The player cogwheel keeps Twitch quality/playback/audio controls plus the app **Blurred background** row. Player controls and pane overlays are hidden until you tap the video; swiping hides them again until the next tap.
- Stream title (top-left, up to 3 lines) and LIVE timer (top-right) stay inside the visible video area. In fullscreen fit mode the background bars use the blurred stream fill.

### Chat

- Chat connects to the streamer's Twitch IRC channel. Badges, colored usernames (with **Readable chat colors**), native Twitch emotes, **7TV**, **BetterTTV** and **FrankerFaceZ** emotes/badges are supported, including animated emotes and GIFs.
- **Tap a username** to open a Twitch user card with avatar, live/offline status, followers, join date, bio and actions (**Watch live**, **Channel page**, **Videos**).
- **Tap a link** in a message to open it. **Long-press a message** to reply with `@username`.
- **Emote picker:** tap the emoji button in the chat input. Sections include **LAST USED**, **CURRENT STREAMER**, **7TV**, **BTTV** and **FFZ**; headers are collapsible and search expands matching sections. Selecting an emote reopens the input box/keyboard.
- **Emote autocomplete** appears while typing; select with a tap.
- **Chat paused:** scroll up to pause auto-scroll; new messages wait behind a **Chat paused** pill. Tap the pill or scroll back to the bottom to resume.
- **Pinch** with two fingers in chat to resize chat text; the size is saved.
- Your sent messages appear immediately with your badge and username.
- Portrait input: tap **SPECTRUM** in the footer. Landscape input: tap **SPECTRUM** in the floating Chat footer. The box floats over the chat with a frosted backdrop; Send hides it after sending.

### Speech-to-text

Speech-to-text works in both orientations and is designed to be used without leaving the video:

- **Portrait:** Chat active → hold on the **video area** (or hold **SPECTRUM** in the footer). **Landscape:** hold anywhere on the video (or hold **SPECTRUM** in the Chat footer).
- Keep holding while you speak; stream volume is automatically lowered by 60% while listening and restored when you release.
- Release when done. A compact **speech bubble** appears over the video with a glowing accent border. The dictation result is shown with **Send** and **Undo** buttons; the first letter is capitalized automatically.
- **Send** posts the message to the open chat channel; **Undo** discards it. Rotation is locked while listening or while the speech bubble is active.
- Android shows the microphone privacy indicator on Android 12+ while speech recognition is active. If speech recognition is unavailable, check the device language/speech service in Android settings.
- A short SPECTRUM hint sequence appears after gesture hints in portrait (and after a stream loads in landscape): **Tap SPECTRUM to open chat**, then **Hold SPECTRUM to activate Speech-to-Text**; only one hint is shown at a time.

### VODs, channel page and user profiles

- **Streamer channel sheet:** tap the **LIVE WATCHING &lt;name&gt; ›** label in the player header, or open **Chat Settings (three dots) → Channel**:
  - **Watch live** — return to the live stream.
  - **Channel page** — opens `https://www.twitch.tv/<streamer>` in your default browser.
  - **Videos & previous streams** — lists recent VODs/archives with thumbnails, title, game, date and duration. Tap any video to play it in the embedded Twitch player; the chat stays connected to that channel. Hints and labels update to `VOD`.
- **Chat user card:** tap any username in chat for a quick profile. It fetches Twitch public info (avatar, live status, followers, join date, bio). Use **Channel page**, **Videos** or **Watch live** from the card.
- **Clips** from the landing page open in your browser; **Subscribe** opens the streamer's Twitch subscription page in the browser.

### Picture-in-Picture

- **In-app mini PiP:** portrait only — swipe down on the video to shrink it into a small player above the landing page. Drag it to move it, tap to restore the stream, or tap the **X** at the top-right to close it (returns to the plain landing page without playback).
- **System PiP when minimizing:** enabled by default in **Settings → Playback → PiP when minimizing**. Swipe up to go home and the whole app shrinks into a floating PiP window. On Android 12+ auto-enter PiP is used; the app keeps the landing page visible when minimized from the landing screen and shows the video when watching a stream.
- **PiP on links:** **Settings → Playback → Picture-in-picture on links** pops the stream into PiP when a link is opened from chat.
- **Background play:** keeps the stream running with a foreground playback service when the app is in the background or the screen is locked. Disable it in **Settings → Playback** if you prefer playback to stop.

### Landing page gestures and panels

- Pull down at the top of the landing list to refresh the current tab. The list does a quick down/up bounce as refresh feedback.
- The landing header is static (no gradient animation): solid `#0E0E10`, rounded bottom corners with an accent bottom border connected to the **Accent color** slider, `SPECTRUMPLAYER` (accent `SPECTRUM` + white `PLAYER`) and `MADE FOR TWITCH.TV` (`TWITCH.TV` in the accent color).
- The landing footer uses the same solid dark style with accent border and the `SPECT` / `RUM` wordmark in white/accent.

### Hints and color themes

- All hints use the same rounded dark bubble style as the SPECTRUM hint: solid dark fill, accent border, white text with the key word in the accent color, and a blinking arrow (bubble itself stays steady).
- Only one hint is visible at a time across gesture and SPECTRUM hints. Gesture hints show for a fixed ~3 seconds.
- Portrait: **Swipe up to show followed channels** (Chat active), **Swipe up again to show Chat** (Following active), and **Swipe down to go back** after the swipe-up hint; hints sit inside the video area bottom-right.
- Landscape: **Swipe up to rotate between Following/Chat** (Following active, once per launch / replayed when changing stream from Following), **Drag to resize** → **Swipe right to hide chat** (Chat active), **Swipe left to show Chat/Following** (fullscreen, once per launch, drawn over the actual video area).
- Every hint bubble is sized ~20% larger than the earliest beta hints for legibility.
- Accent hue slider is in **Settings → Portrait → Accent color**. It recolors the landing header/footer border, buttons, switches, active Following row, LIVE labels, player hints, speech bubble border and both live previews. The default accent is `#9147FF`; the palette slider runs hue in 0.1° steps with endpoints `#FF4747`.

---

## Settings reference

Open **Settings** from the gear at the right end of the landing page bottom bar. Changes save automatically.

| Section | Setting | What it does |
|---|---|---|
| **Playback** | Background play | Keeps the stream playing while the app is in the background or the screen is locked. |
| **Playback** | Picture-in-picture on links | Puts the stream into a small floating window when opening links from chat. |
| **Playback** | PiP when minimizing | Always shrinks the whole app into a floating PiP window when you swipe up to minimize it. |
| **Playback** | Only allow video on Wi-Fi | Blocks video playback when not connected to Wi-Fi. |
| **Playback** | Disable video rendering on mobile data | Does not load/render video while on mobile data. |
| **Video** | Blurred background | Enables the blurred fill behind the video in fullscreen/fit mode. |
| **Video** | Rounded landscape panel seam | Rounds the corner where the video meets the landscape side panel. |
| **Video** | Show hints | Shows SPECTRUM hints, gesture hints, the landscape drag hint and the swipe-up/rotate hints. |
| **Performance** | Test video performance | Launches the in-app TestUFO 60 FPS video test in the same WebView engine. Includes a **Blurred background** preview switch, sliders for **Blur** (0–36, default **20**), **Rate** (2–60 fps, default **60**), **Zoom** (1.00×–2.00×, default **2.00×**), and an **Apply to stream** button that saves the parameters as stream defaults and clearly shows **Applied ✓** (green button + toast) when pressed. |
| **Portrait** | Live previews | Side-by-side portrait and landscape previews update as you adjust the sliders. |
| **Portrait** | Portrait border opacity | Fades accent borders/panel outlines and blends portrait header/chat backgrounds from black (100%) to `#0E0E10` (0%); footers stay fully rounded/visible. |
| **Portrait** | Accent color | Hue palette slider (default `#9147FF`) that recolors the entire app accent system: borders, labels, switches, highlights, hints and previews. |
| **Chat** | Readable chat colors | Brightens dark usernames for readability. |
| **Chat** | Animated emotes | Allows animated third-party emotes. |
| **Chat** | Animated GIFs | Allows animated GIF emotes. |
| **Chat** | Show GIFs in chat | Renders GIF emotes and images in chat messages. |
| **Chat** | Emote & GIF size | Scales chat emotes/GIFs from 50% to 200% (default 100%). |
| **Integrations** | 7TV emotes & badges | Loads global/channel 7TV assets. |
| **Integrations** | BetterTTV emotes & badges | Loads BetterTTV global/channel assets. |
| **Integrations** | FrankerFaceZ emotes & badges | Loads FrankerFaceZ global/channel assets. |

---

## Defaults

- **Blur engine:** Canvas pre-blur only (GPU-style) — no Pixel-stretch mode.
- **Blur strength:** **20** (slider range 0–36). Existing installs migrate old defaults to 20 once.
- **Capture rate:** **60 fps**.
- **Background zoom:** **2.00×**.
- **Blurred background:** **on**.
- **Accent color:** `#9147FF`.
- **Portrait border opacity:** `100%`.
- **Hints:** on.
- **Background play:** on.
- **PiP when minimizing:** on.
- **PiP on links:** on.
- **Readable chat colors / Animated emotes / Animated GIFs / Show GIFs:** on.
- **7TV / BetterTTV / FrankerFaceZ integrations:** on.
- **Landscape panel defaults:** Chat ~31% of width capped at 252dp + 1.5 cm; Following at the minimum width (fully dragged right). Panel widths are remembered per session and reset on app restart.

---

## Privacy and data

- **No account needed to watch.** Login is only required for your Following feed/notifications, follow/unfollow and sending chat messages.
- **Twitch login uses OAuth device flow** in an in-app browser dialog. The app never asks for or stores your Twitch password; the access token and settings stay on your device.
- **Speech recognition** uses Android's speech recognition service; microphone permission is requested only when you first dictate. Android 12+ displays the system microphone indicator while listening.
- **Local storage:** preferences (accent hue, opacity, blur defaults, hints, playback/PiP toggles, chat settings, recent emotes, recent watched) are stored in the app's private shared preferences. Uninstalling or clearing app storage removes them.
- **External requests:** streams load from Twitch's embedded player (`player.twitch.tv`), followed-channel/status/VOD/profile data from Twitch's public GQL endpoint, and third-party emotes/badges from 7TV, BetterTTV and FrankerFaceZ APIs. Links and Twitch channel pages open in your default browser.

---

## Build from source

Requirements: JDK 17+ and Android SDK Platform 35 / Build Tools 34.

```powershell
cd android
$env:JAVA_HOME = 'C:\path\to\jdk'
$env:ANDROID_HOME = 'C:\path\to\android-sdk'
.\gradlew.bat assembleRelease --no-daemon --console=plain
```

APK output: `android/app/build/outputs/apk/release/app-release.apk`.

- `applicationId`: `com.primension.primetime.v2` (kept for upgrade compatibility with earlier releases)
- `versionName`: `0.6-beta`
- `versionCode`: `348`
- `minSdk`: 26 (Android 8.0)
- `targetSdk`: 34, `compileSdk`: 35

Signing: `android/app/build.gradle` reads an optional `android/keystore.properties` pointing to your release keystore. Release keys are not committed to this repository. For local builds use your own keystore or a debug build.

Run static checks before shipping:

```powershell
.\gradlew.bat lintRelease --no-daemon --console=plain
```

---

## Troubleshooting

- **Video doesn't load:** check the connection, then try **Settings → Playback → Only allow video on Wi-Fi** / **Disable video rendering on mobile data** and confirm they are not blocking your current network. Twitch embeds require a working network connection.
- **Can't send chat messages:** make sure you are logged in (Profile → Log in with Twitch) and that the channel chat is reachable.
- **Speech-to-text does nothing:** grant microphone permission, ensure an Android speech recognition service is installed and the device language is supported, and hold the video/SPECTRUM long enough to trigger listening. On Android 12+ the microphone indicator should appear while listening.
- **Mini PiP won't move:** drag the mini window itself (not the **X** button). Tap without dragging to restore the stream.
- **System PiP doesn't open when minimizing:** enable **Settings → Playback → PiP when minimizing** and check that Android's system PiP is allowed for the app in system settings.
- **Hints disappear too fast or cover the video:** turn them off in **Settings → Video → Show hints**.
- **Blur looks too strong/weak:** open **Settings → Performance → Test video performance**, adjust **Blur**, **Rate** and **Zoom**, then tap **Apply to stream**. Blur settings are separate from the **Blurred background** on/off toggle.
- **Emotes are missing:** check **Settings → Integrations** (7TV, BetterTTV, FrankerFaceZ) and the **Chat** toggles for animated/GIF emotes.
- **Wrong accent color or too much border:** open **Settings → Portrait** to adjust **Accent color** and **Portrait border opacity**.

---

## Notes and trademarks

- **Spectrum Player for Twitch** is an unofficial companion viewer and is not affiliated with, endorsed by, or sponsored by Twitch Interactive, Inc.
- Streams, clips, chat messages, channel names, categories, badges, emotes and Twitch trademarks belong to Twitch and their respective owners and creators.
- 7TV, BetterTTV and FrankerFaceZ emotes, badges and names belong to their respective projects.
- The screenshots in this README are real captures from the Android app showing live Twitch streams at capture time. Player showcase images place those captures inside an iPhone 17 Pro style presentation frame with colour-matched backgrounds; live channels, stream titles, chat messages, badges and emotes belong to their creators and may change over time.
- This repository contains the Android beta. The legacy Windows desktop player remains in the previous `primension/primetime-twitch-player` repository.
