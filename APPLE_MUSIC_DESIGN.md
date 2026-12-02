# BitChord TV — Apple Music design copy (based on official v1.10.1)

**Design copy only. Do not install over the TV's signed app.**

- Base: tag `v1.10.1` (commit f4170ce2e101b8550592bd301bc367dc74984a9a, 2026-11-28),
  versionName 1.10.1 / versionCode 43 — matches the official
  `BitChordTV-v1.10.1_armeabi-v7a.official.apk` (aapt: com.music.bitchord.tv 43 / 1.10.1).
  origin/main differs from the tag only by SECURITY.md.
- Branch: `applemusic-design` (local only; push URL disabled).
- applicationId stays `com.music.bitchord.tv`, but any build of this copy is signed
  with the box's debug key, NOT BitChord's release key — Android will refuse to
  install it over the official app. Installing it would require uninstalling the
  official app first (wipes library cache, logins, settings).

## What changed (UI only)
- Theme: Apple Music near-black canvas, Apple Music red (#FA2D48) accent; Inter / Inter
  Display (SIL OFL, `tv/src/main/res/font/inter_*`, licence in `tv/INTER_FONT_LICENSE.txt`)
  replace SF Pro in the TV UI; heavier large-title type ramp.
- Tab bar: "Music" wordmark + red mark; Now Playing (with artwork + equalizer), Home,
  Browse (was "Explore"), Library, Search capsule; Settings + avatar at the right.
- Home: "Home" large title + editorial hero cards (first 3 cards of the first shelf),
  shelf headings with chevrons, slightly squarer artwork corners.
- Browse: large title + "Browse Categories".
- Library: large title, red category glyphs, per-category pane title.
- Search: large title + full-width field.
- Now Playing: transport artwork thumbnail, red favourite star, Inter lyrics.
- Settings: "Settings" title under the app mark.

Stateless `*Content` composables were split out of Library, Search, Settings and the tab
bar so they can be rendered; the stateful screens call them with the same view-model
state and callbacks as before. No playback, data, account, lyrics-provider or network
code was changed.

## Renders
`./gradlew :tv:testProdDebugUnitTest --tests com.music.bitchord.ui.tv.AppleMusicDesignShots -PlibusbSourceDir=<extracted libusb-1.0.27>`
writes PNGs to `/workspace/bitchord-applemusic-shots/raw` (Robolectric + Roborazzi,
960x540dp @ xhdpi = 1920x1080). All content is sample data.

`-PlibusbSourceDir` exists only because CMake's downloader can't reach GitHub from the box;
it points FetchContent at the same pinned libusb 1.0.27 (SHA-256 verified).

## Round 2 — album / playlist / artist pages, pop-ups, setup

Look and layout only; no playback, library, search, sign-in or data behaviour changed.

- `TvDialog` is now the Apple Music alert/sheet: dim scrim, rounded dark card, capsule buttons
  (`TvButton(accent = true)` is the Apple-red primary). `TvModalWindow` wraps the platform
  `Dialog`; `LocalTvDialogInline` (only turned on by the design renders) draws it in place.
- Song menu: cover + title/artist header, red leading glyphs (`TvSongActionMenuContent`).
- Add to Playlist, Sleep Timer, Equalizer (red fills), Update (red progress), Theme, Refresh Rate,
  About, Scrobble, Discord, Lyrics Sources pick the new look from the shared primitives. Ticks are red.
- Sign-in choose (`TvSignInChooseContent`), phone QR (`TvPhoneSignInContent`), profile switcher
  ("Who's Listening?"), account settings and the PIN pad restyled. The Google WebView page itself
  cannot be restyled (it is Google's page).
- Album / playlist: two panes (`TvReleaseContent`) — cover, title, artist, Play/Shuffle capsules fixed
  on the left; roomy track list, About blurb, suggestions and shelves scroll on the right.
- Artist: capsule Play / Shuffle / Follow, rounded Latest Release ("New release") and About cards.
- First-time setup (`TvSetupStepContent`): red glow, red primary capsules, red ticks.
- Browse category pages reuse the Home shelf feed + large title, already restyled in round 1.

D-pad focus order is unchanged (same focusable widgets; the album page now goes Right from the
Play/Shuffle capsules into the tracks and Left back). Not tested on a real TV.
