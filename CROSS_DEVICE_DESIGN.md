# Music: continue across devices (design, round 3)

Status: **design only**. The TV screens (`ui/tv/handoff/TvHandoff.kt`, the optional
`onContinueOn` / `devicesLine` on `TvTransport`) are stateless composables that nothing
in the app calls yet. The phone screens are mockups in the render tests
(`PhoneHandoffShots.kt`), not phone app code.

Devices: Alex's Phone (Galaxy S21 FE, `com.music.bitchord`), Main TV (Xiaomi
MiTV-MZTU0, `com.music.bitchord.tv`) and Living Room TV (Xiaomi MiTV-AESP0,
`com.music.bitchord.tv`).

## What BitChord 1.10.1 already has (from the source)

| Area | What exists | Covers "same library"? | Covers "continue a song"? |
|---|---|---|---|
| YouTube Music account | Library, playlists, likes and history live in the signed-in Google/YouTube Music account (cookie in `AuthStore`). The phone and both TVs show the same library when they are signed in to the same account. A TV can be signed in by phone QR (`TvAuthServer`, over the local network). | **Yes**, already. | No. |
| `LastPlayed` | A queue snapshot (up to 25 previous + current + 50 upcoming songs, index and position) in local prefs, so playback comes back after the app is killed. | n/a | **This device only.** It is never sent anywhere. |
| Listen Together (`ListenTogether`, `PartySync`, the Go server in `backend/`) | A party of up to 5 signed-in devices over WebSocket to the party server (default `bitchord-listen-together.onrender.com`). Devices play the same thing at the same time, and anyone can control it. | n/a | Partly: "everyone together", not "move it here". Sharing a 6-character code is manual. The UI is phone-only; the TV build includes the code and its invite links belong to the phone activity, but the TV has no Listen Together screen. Party state lasts only while the app is open. |
| Google Cast (`CastController`, `CastPlayback`) | The phone casts its queue to a Cast receiver (Google's Default Media Receiver). The phone keeps the queue. | n/a | Sends the phone's audio to a TV's built-in Chromecast. That is **not** the Music TV app, and a TV cannot hand back. |
| Google Drive backup (`DriveBackup`, `ReplaySync`, `PeerListening`) | Each phone backs up its listening stats and settings to the user's own Drive, and Replay merges every device's stats. | Stats and settings only. | No queue and no playhead. Phone UI only. |
| Watch (`WearBridge`, `RemoteSpeaker`) | The watch is a remote or speaker for the phone. | n/a | Watch only. |

Summary: **same library is already true** (same account). **Picking a song up on
another device is not.** Nothing tells one install what another is playing.

## The design (plain words)

1. **Music knows your devices.** Settings → Devices lists this TV ("Main TV"), Alex's
   Phone and Living Room TV, what each is doing, and a switch for Continue Across Devices (shot 49).
2. **Same library everywhere** is stated, not just true: a strip at the foot of Library says
   "Same library on Phone · Main TV · Living Room TV · Alex · YouTube Music" (48).
3. **Opening Music where a song is paused elsewhere** shows "Continue playing Sunset Static?
   From Alex's Phone, at 1:42", with Continue Here (red, focused), Play from the
   Beginning, or Not Now (44).
4. **Listen Now** shows the song playing on another device at the top: "Playing on Living
   Room TV" with a progress bar and Continue Here (43). The phone has the same card (51).
5. **Now Playing** says where else the song can go and has a red devices button (45). That
   button opens **Continue On**, with the cover, where it will start, and each device; this
   one is ticked (46). Choosing one moves the queue and position there and pauses this one.
   A notice confirms "Now Playing on Living Room TV", with Bring It Back (47).
6. **Phone:** the same Continue On sheet from Now Playing (50), and a mini player that
   shows "Main TV" while a TV is playing (51).

Handoff moves **the queue and the position, not audio**. Each device streams the song
itself from the same account. That is why the library must be the same.

## What true continuation would need (not built)

All three apps would need to publish a small state record and read the others':
`{deviceId, name, kind, queue (video ids, ~75), index, positionMs, isPlaying, updatedAt}`,
plus a "take over" message, so the old device pauses when the new one starts.
`LastPlayed` already holds exactly that record locally, so the app side is mostly
publishing it and consuming it.

Two ways to carry it:

- **Local network / Tailscale (no account cloud).** The devices find each other on home
  Wi-Fi (NSD/mDNS), or across networks over a Tailscale tailnet by MagicDNS name. Each runs a
  tiny HTTP endpoint, like `TvAuthServer` already does for QR sign-in. Pros: no server, no
  new account, private. Cons: a device that is off or asleep cannot be asked, so "resume
  later" needs the last record cached on each device. Needs pairing so only the owner's
  devices accept a takeover. Tailscale must be installed on the TVs for away-from-home use.
- **Account cloud.** Store the record somewhere all three can reach: a small server keyed
  by the signed-in account (the Listen Together server has the identity plumbing), or the
  user's own Google Drive app folder (`DriveBackup` already has Drive auth on the phone; the
  TVs don't). Pros: works when devices are on different networks or off. Cons: a hosted
  service to run, or Drive sign-in on the TVs, plus a latency of seconds rather than instant.

A small-scope option: extend Listen Together's server with a private, single-user
"session" per account, so devices join automatically instead of by code, and only one
device plays at a time. That reuses the most existing code.

None of this was built, deployed or connected. No accounts were created. No device was
contacted.
