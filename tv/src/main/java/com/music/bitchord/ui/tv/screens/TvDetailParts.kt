package com.music.bitchord.ui.tv.screens

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.music.bitchord.ui.icons.BitChordIcons
import com.music.bitchord.ui.tv.components.TvButton
import com.music.bitchord.ui.tv.components.tvClick
import com.music.bitchord.ui.tv.components.tvInitialFocus
import com.music.bitchord.ui.tv.components.tvLift
import com.music.bitchord.ui.tv.components.tvPlatter
import com.music.bitchord.ui.tv.theme.TvGlass

/**
 * Apple Music's action row: a red "Play" capsule and a grey "Shuffle" capsule —
 * on an artist, a "Follow" capsule too. Play carries the initial focus; focus
 * turns whichever capsule it is on white.
 *
 * [onFocused] fires as focus arrives in the row, so the page can scroll home:
 * the row sits at the top of the page, and the page should be at its top too.
 */
@Composable
internal fun TvActionRow(
    canPlay: Boolean,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") playColor: Color? = null,
    subscribed: Boolean? = null,
    onToggleSubscription: () -> Unit = {},
    onFocused: () -> Unit = {},
) {
    Row(
        modifier = modifier.onFocusChanged { if (it.hasFocus) onFocused() },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TvButton(
            text = "Play",
            icon = BitChordIcons.Play,
            accent = true,
            enabled = canPlay,
            onClick = onPlay,
            modifier = Modifier.tvInitialFocus(canPlay),
        )
        TvButton(
            text = "Shuffle",
            icon = BitChordIcons.Shuffle,
            enabled = canPlay,
            onClick = onShuffle,
        )
        if (subscribed != null) {
            TvButton(
                text = if (subscribed) "Following" else "Follow",
                icon = if (subscribed) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                onClick = onToggleSubscription,
            )
        }
    }
}
