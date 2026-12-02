package com.music.bitchord.ui.tv.handoff

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.model.Song
import com.music.bitchord.ui.tv.components.TvArtwork
import com.music.bitchord.ui.tv.components.TvButton
import com.music.bitchord.ui.tv.components.TvDialog
import com.music.bitchord.ui.tv.components.TvDialogButton
import com.music.bitchord.ui.tv.components.TvListRow
import com.music.bitchord.ui.tv.components.tvClick
import com.music.bitchord.ui.tv.components.tvInitialFocus
import com.music.bitchord.ui.tv.components.tvLift
import com.music.bitchord.ui.tv.components.tvPlatter
import com.music.bitchord.ui.tv.theme.TvDimensions
import com.music.bitchord.ui.tv.theme.TvGlass
import com.music.bitchord.ui.tv.theme.TvType

/*
 * DESIGN ONLY — "Continue across devices".
 *
 * These surfaces are drawn, not wired: nothing in the app creates a
 * [MusicDevice] or calls them yet, because BitChord 1.10.1 has no channel that
 * tells one install what another is playing. See CROSS_DEVICE_DESIGN.md for
 * what would have to exist first. Everything here is stateless; the caller
 * passes devices in and gets choices back.
 */

enum class MusicDeviceKind { Phone, Tv }

/** What another install of Music last said about itself. */
sealed interface MusicDeviceState {
    data class Playing(val song: Song, val positionMs: Long) : MusicDeviceState
    data class Paused(val song: Song, val positionMs: Long, val ago: String) : MusicDeviceState
    data object Idle : MusicDeviceState
    data class Offline(val lastSeen: String) : MusicDeviceState
}

data class MusicDevice(
    val id: String,
    val name: String,
    val model: String,
    val kind: MusicDeviceKind,
    val isThisDevice: Boolean,
    val state: MusicDeviceState,
)

private val MusicDeviceKind.icon: ImageVector
    get() = when (this) {
        MusicDeviceKind.Phone -> Icons.Rounded.PhoneAndroid
        MusicDeviceKind.Tv -> Icons.Rounded.Tv
    }

/** "1:42". */
fun formatPosition(ms: Long): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

private fun MusicDevice.statusLine(): String = when (val s = state) {
    is MusicDeviceState.Playing -> "Playing ${s.song.title} · ${formatPosition(s.positionMs)}"
    is MusicDeviceState.Paused -> "Paused ${s.song.title} at ${formatPosition(s.positionMs)} · ${s.ago}"
    MusicDeviceState.Idle -> "Ready · ${model}"
    is MusicDeviceState.Offline -> "Not reachable · seen ${s.lastSeen}"
}

/**
 * "Continue On": the song on top, then every device signed in to this library.
 * Choosing one moves the queue and the playhead there and pauses this one.
 */
@Composable
fun TvContinueOnSheet(
    song: Song,
    positionMs: Long,
    devices: List<MusicDevice>,
    onChoose: (MusicDevice) -> Unit,
    onDismiss: () -> Unit,
) {
    TvDialog(
        title = "Continue On",
        width = 520.dp,
        onDismissRequest = onDismiss,
        header = {
            Text(
                text = "CONTINUE ON",
                style = TvType.Eyebrow,
                color = TvGlass.AppleRed,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                TvArtwork(url = song.thumbnailUrl, px = 320, shape = RoundedCornerShape(8.dp), modifier = Modifier.size(64.dp))
                Column(Modifier.weight(1f)) {
                    Text(song.title, style = TvType.Title.copy(fontSize = 18.sp, lineHeight = 22.sp), color = TvGlass.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${song.artist} · from ${formatPosition(positionMs)}", style = TvType.Callout, color = TvGlass.TextSecondary, maxLines = 1)
                }
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            devices.forEach { device ->
                TvListRow(
                    title = if (device.isThisDevice) "${device.name} (This TV)" else device.name,
                    subtitle = device.statusLine(),
                    leadingIcon = device.kind.icon,
                    leadingTint = TvGlass.AppleRed,
                    trailingIcon = if (device.isThisDevice) Icons.Rounded.Check else null,
                    enabled = device.state !is MusicDeviceState.Offline,
                    modifier = Modifier.tvInitialFocus(enabled = device.isThisDevice),
                    onClick = { onChoose(device) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "The same library and queue, picked up where you left off.",
            style = TvType.Caption,
            color = TvGlass.TextTertiary,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Shown as Music opens on a TV while another device has a song paused or
 * playing: "Continue playing Sunset Static from Alex's Phone?".
 */
@Composable
fun TvHandoffPrompt(
    from: MusicDevice,
    song: Song,
    positionMs: Long,
    durationMs: Long,
    onContinueHere: () -> Unit,
    onFromStart: () -> Unit,
    onNotNow: () -> Unit,
) {
    TvDialog(
        title = "Continue Listening?",
        width = 560.dp,
        onDismissRequest = onNotNow,
        header = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                val shape = RoundedCornerShape(12.dp)
                TvArtwork(url = song.thumbnailUrl, px = 480, shape = shape, modifier = Modifier.size(132.dp).shadow(18.dp, shape))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(from.kind.icon, null, tint = TvGlass.AppleRed, modifier = Modifier.size(14.dp))
                        Text(
                            text = "  FROM ${from.name.uppercase()}",
                            style = TvType.Eyebrow,
                            color = TvGlass.AppleRed,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Continue playing ${song.title}?",
                        style = TvType.Title.copy(fontSize = 21.sp, lineHeight = 26.sp),
                        color = TvGlass.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(song.artist, style = TvType.Callout, color = TvGlass.TextSecondary, maxLines = 1)
                    Spacer(Modifier.height(12.dp))
                    TvProgressLine(positionMs = positionMs, durationMs = durationMs)
                }
            }
        },
    ) {
        TvDialogButton(text = "Continue Here at ${formatPosition(positionMs)}", primary = true, initialFocus = true, onClick = onContinueHere)
        Spacer(Modifier.height(6.dp))
        TvDialogButton(text = "Play from the Beginning", onClick = onFromStart)
        Spacer(Modifier.height(6.dp))
        TvDialogButton(text = "Not Now", onClick = onNotNow)
    }
}

/** A thin bar with the times either side, as the transport draws them. */
@Composable
private fun TvProgressLine(positionMs: Long, durationMs: Long, modifier: Modifier = Modifier) {
    val fraction = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    Column(modifier) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .drawBehind {
                    drawRoundRect(Color.White.copy(alpha = 0.18f), cornerRadius = CornerRadius(size.height / 2))
                    drawRoundRect(TvGlass.AppleRed, size = Size(size.width * fraction, size.height), cornerRadius = CornerRadius(size.height / 2))
                },
        )
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            Text(formatPosition(positionMs), style = TvType.Caption, color = TvGlass.TextSecondary, modifier = Modifier.weight(1f))
            Text("-" + formatPosition((durationMs - positionMs).coerceAtLeast(0)), style = TvType.Caption, color = TvGlass.TextSecondary)
        }
    }
}

/**
 * Top of Listen Now when another device is playing: the song, where it is, and
 * one button to bring it here.
 */
@Composable
fun TvContinueBanner(
    device: MusicDevice,
    song: Song,
    positionMs: Long,
    durationMs: Long,
    onContinueHere: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .padding(horizontal = TvDimensions.SafeMarginHorizontal)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TvGlass.Sheet)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TvArtwork(url = song.thumbnailUrl, px = 320, shape = RoundedCornerShape(9.dp), modifier = Modifier.size(76.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(device.kind.icon, null, tint = TvGlass.AppleRed, modifier = Modifier.size(13.dp))
                Text("  PLAYING ON ${device.name.uppercase()}", style = TvType.Eyebrow, color = TvGlass.AppleRed)
            }
            Spacer(Modifier.height(3.dp))
            Text(song.title, style = TvType.Headline, color = TvGlass.TextPrimary, maxLines = 1)
            Text(song.artist, style = TvType.Callout, color = TvGlass.TextSecondary, maxLines = 1)
            Spacer(Modifier.height(7.dp))
            TvProgressLine(positionMs, durationMs, Modifier.widthIn(max = 360.dp))
        }
        TvButton(text = "Continue Here", accent = true, onClick = onContinueHere)
    }
}

/**
 * The small notice in the corner after a song has moved away: it is playing
 * somewhere else now, and can be brought back.
 */
@Composable
fun TvMovedNotice(device: MusicDevice, song: Song, onBringBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .shadow(24.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(TvGlass.Sheet)
            .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(TvGlass.AppleRed), contentAlignment = Alignment.Center) {
            Icon(device.kind.icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Column {
            Text("Now Playing on ${device.name}", style = TvType.Body.copy(fontWeight = FontWeight.W700), color = TvGlass.TextPrimary)
            Text("${song.title} · this TV is paused", style = TvType.Caption, color = TvGlass.TextSecondary)
        }
        TvButton(text = "Bring It Back", onClick = onBringBack, modifier = Modifier.tvInitialFocus())
    }
}

/**
 * "Same library everywhere": the account the library comes from and the
 * devices sharing it. Sits at the foot of Library.
 */
@Composable
fun TvSameLibraryStrip(account: String, devices: List<MusicDevice>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(TvGlass.Sheet.copy(alpha = 0.92f))
            .border(1.dp, Color.White.copy(alpha = 0.07f), CircleShape)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Rounded.LibraryMusic, null, tint = TvGlass.AppleRed, modifier = Modifier.size(16.dp))
        Text("Same library on", style = TvType.Caption.copy(fontWeight = FontWeight.W600), color = TvGlass.TextPrimary)
        devices.forEach { d ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(d.kind.icon, null, tint = TvGlass.TextSecondary, modifier = Modifier.size(14.dp))
                Text(" ${d.name}", style = TvType.Caption, color = TvGlass.TextSecondary)
            }
        }
        Text("· $account", style = TvType.Caption, color = TvGlass.TextTertiary)
    }
}

/** Settings → Devices: the switch, this device's name, and the others. */
@Composable
fun TvDevicesSettings(
    thisDevice: MusicDevice,
    others: List<MusicDevice>,
    account: String,
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxSize().padding(top = TvDimensions.ContentTop + 8.dp)) {
        Column(
            Modifier.width(360.dp).fillMaxHeight().padding(horizontal = TvDimensions.SafeMarginHorizontal),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.size(120.dp).clip(RoundedCornerShape(27.dp)).background(TvGlass.AppleRed), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Devices, null, tint = Color.White, modifier = Modifier.size(64.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("Devices", style = TvType.LargeTitle, color = TvGlass.TextPrimary)
            Spacer(Modifier.height(8.dp))
            Text(
                "Play the same library on your phone and TVs, and pick up a song on another one right where it stopped.",
                style = TvType.Callout, color = TvGlass.TextSecondary, textAlign = TextAlign.Center,
            )
        }
        Column(Modifier.weight(1f).padding(end = TvDimensions.SafeMarginHorizontal), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            SectionLabel("This TV")
            TvListRow(title = "Continue Across Devices", value = if (enabled) "On" else "Off", onClick = onToggle, modifier = Modifier.tvInitialFocus())
            TvListRow(title = "Name", value = thisDevice.name, subtitle = thisDevice.model, onClick = {})
            SectionLabel("Signed In as $account")
            others.forEach { d ->
                TvListRow(title = d.name, subtitle = d.statusLine(), leadingIcon = d.kind.icon, leadingTint = TvGlass.AppleRed, onClick = {})
            }
            SectionLabel("Connection")
            TvListRow(title = "How Devices Find Each Other", value = "Home Wi-Fi or Tailscale", onClick = {})
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = TvType.Callout, color = TvGlass.TextSecondary, modifier = Modifier.padding(start = 17.dp, top = 10.dp, bottom = 2.dp))
}
