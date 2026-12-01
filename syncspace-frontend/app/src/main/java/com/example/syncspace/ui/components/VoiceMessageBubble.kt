package com.example.syncspace.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.syncspace.R
import com.example.syncspace.audio.RecordedAudio
import com.example.syncspace.audio.VoicePlayer
import kotlinx.coroutines.delay

private val Violet = Color(0xFF5963FF)

@Composable
fun VoiceMessageBubble(
    messageId: Long,
    audio: RecordedAudio,
    fromUser: Boolean,
    player: VoicePlayer,
    modifier: Modifier = Modifier
) {
    val isCurrent = player.playingId == messageId
    val isPlaying = isCurrent && player.isPlaying
    val position = if (isCurrent) player.positionMs else 0
    val total = audio.durationMs.coerceAtLeast(1L)
    val progress = (position / total.toFloat()).coerceIn(0f, 1f)

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            player.refreshPosition()
            delay(50)
        }
    }

    val bubbleColor = if (fromUser) Violet else Color(0xFFF3F4F6)
    val contentColor = if (fromUser) Color.White else Violet
    val dimColor = contentColor.copy(alpha = 0.4f)
    val shownSeconds = ((if (isCurrent) position.toLong() else audio.durationMs) / 1000).toInt()
    val bars = audio.waveform.ifEmpty { List(32) { 0.2f } }

    Row(
        modifier
            .widthIn(max = 280.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bubbleColor)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (fromUser) Color.White else Violet)
                .clickable { player.toggle(messageId, audio.file) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
                contentDescription = if (isPlaying) "Jeda" else "Putar",
                modifier = Modifier.size(22.dp),
                tint = if (fromUser) Violet else Color.White
            )
        }
        Row(
            Modifier
                .width(150.dp)
                .height(32.dp)
                .pointerInput(isCurrent) {
                    detectTapGestures { offset ->
                        if (isCurrent) player.seekTo(offset.x / size.width.toFloat())
                    }
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bars.forEachIndexed { i, level ->
                val played = (i + 0.5f) / bars.size <= progress
                Box(
                    Modifier
                        .width(3.dp)
                        .height((4 + level * 24).dp)
                        .clip(CircleShape)
                        .background(if (played) contentColor else dimColor)
                )
            }
        }
        Text(
            "%d:%02d".format(shownSeconds / 60, shownSeconds % 60),
            fontSize = 12.sp, fontWeight = FontWeight.Medium, color = contentColor
        )
    }
}