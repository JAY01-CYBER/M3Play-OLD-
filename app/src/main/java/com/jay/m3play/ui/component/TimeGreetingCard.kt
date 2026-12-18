/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jay.m3play.LocalPlayerConnection
import com.jay.m3play.R
import com.jay.m3play.ui.theme.StageRadius
import com.jay.m3play.ui.theme.stagePalette
import com.jay.m3play.ui.utils.ExpressiveMotion
import com.jay.m3play.utils.makeTimeString
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun TimeGreetingCard(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

    val greeting = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Good night"
    }

    val subtitle = when (hour) {
        in 5..11 -> "Start your day with music"
        in 12..16 -> "Boost your mood with beats"
        in 17..20 -> "Relax with soothing melodies"
        else -> "Slow down and enjoy the night"
    }

    val dateText = remember {
        SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date())
    }
    val festivalText = remember {
        FestivalCalendar.upcoming()?.let { (name, daysLeft) ->
            if (daysLeft == 0) "Today: $name" else "$name in $daysLeft days"
        }
    }

    val playerConnection = LocalPlayerConnection.current
    val sleepTimer = playerConnection?.service?.sleepTimer
    val sleepTimerActive = sleepTimer?.isActive == true
    val pauseWhenSongEnd = sleepTimer?.pauseWhenSongEnd == true
    var sleepTimeLeft by remember { mutableLongStateOf(0L) }

    LaunchedEffect(sleepTimerActive, pauseWhenSongEnd) {
        while (sleepTimerActive && isActive) {
            sleepTimeLeft = if (pauseWhenSongEnd) {
                val player = playerConnection?.player
                val duration = player?.duration ?: 0L
                val position = player?.currentPosition ?: 0L
                (duration - position).coerceAtLeast(0L)
            } else {
                ((sleepTimer?.triggerTime ?: 0L) - System.currentTimeMillis()).coerceAtLeast(0L)
            }
            delay(1000L)
        }
    }

    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(60)
        visible = true
    }

    val palette = stagePalette()

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = ExpressiveMotion.defaultEffects()) +
            slideInVertically(animationSpec = ExpressiveMotion.defaultSpatial()) { it / 5 } +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = ExpressiveMotion.defaultSpatial()
            )
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(
                    RoundedCornerShape(
                        bottomStart = StageRadius.hero,
                        bottomEnd = StageRadius.hero
                    )
                )
                .background(palette.background)
        ) {
            StageHeroBackdrop(modifier = Modifier.matchParentSize())

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = palette.glass,
                        border = BorderStroke(1.dp, palette.glassBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.schedule),
                                contentDescription = null,
                                tint = palette.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = dateText,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    letterSpacing = 0.2.sp
                                ),
                                color = palette.textPrimary
                            )
                        }
                    }
                    if (festivalText != null) {
                        Surface(
                            shape = CircleShape,
                            color = palette.accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
                            modifier = Modifier.widthIn(max = 180.dp)
                        ) {
                            Text(
                                text = festivalText,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.2.sp
                                ),
                                color = palette.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                StageEyebrow(
                    text = greeting.uppercase(LocalLocale.current.platformLocale),
                    color = palette.accent
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Your music, center stage",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                        lineHeight = 40.sp
                    ),
                    color = palette.heading,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "$subtitle. Fresh picks and recent plays are ready below.",
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    onClick = onSearchClick,
                    shape = CircleShape,
                    color = palette.accent,
                    contentColor = palette.onAccent,
                    border = BorderStroke(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.25f)),
                    shadowElevation = 10.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 13.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.search),
                            contentDescription = null,
                            tint = palette.onAccent,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "Search music",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.1.sp
                            ),
                            color = palette.onAccent
                        )
                    }
                }

                AnimatedVisibility(visible = sleepTimerActive && sleepTimer != null) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            shape = RoundedCornerShape(StageRadius.card),
                            color = palette.glass,
                            border = BorderStroke(1.dp, palette.glassBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.bedtime),
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Sleep timer",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.heading
                                        )
                                        Text(
                                            text = if (pauseWhenSongEnd) {
                                                "Pause after this song"
                                            } else {
                                                "Remaining ${makeTimeString(sleepTimeLeft)}"
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = palette.textSecondary
                                        )
                                    }
                                    TextButton(onClick = { sleepTimer?.clear() }) {
                                        Text("Stop", color = palette.accent)
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val timerButtonColors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = palette.surfaceRaised,
                                        contentColor = palette.textPrimary
                                    )
                                    FilledTonalButton(
                                        onClick = { sleepTimer?.extend(5) },
                                        colors = timerButtonColors,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("+5 min")
                                    }
                                    FilledTonalButton(
                                        onClick = { sleepTimer?.extend(15) },
                                        colors = timerButtonColors,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("+15 min")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
