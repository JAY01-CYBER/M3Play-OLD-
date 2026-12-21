/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jay.m3play.LocalPlayerConnection
import com.jay.m3play.R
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

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = ExpressiveMotion.defaultEffects()) +
            slideInVertically(animationSpec = ExpressiveMotion.defaultSpatial()) { it / 5 } +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = ExpressiveMotion.defaultSpatial()
            )
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LiquidGlassSurface(
                    shape = MaterialTheme.shapes.small,
                    tint = MaterialTheme.colorScheme.surfaceContainerHigh,
                    glow = MaterialTheme.colorScheme.primary,
                    tintAlpha = 0.55f,
                    shadowElevation = 0.dp,
                    useShader = false,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.schedule),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (festivalText != null) {
                    LiquidGlassSurface(
                        shape = MaterialTheme.shapes.small,
                        tint = MaterialTheme.colorScheme.secondaryContainer,
                        glow = MaterialTheme.colorScheme.secondary,
                        tintAlpha = 0.7f,
                        shadowElevation = 0.dp,
                        useShader = false,
                        modifier = Modifier.widthIn(max = 180.dp)
                    ) {
                        Text(
                            text = festivalText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            StageEyebrow(
                text = greeting,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Your music, center stage",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "$subtitle. Fresh picks and recent plays are ready below.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onSearchClick,
                shape = ButtonDefaults.shape,
                colors = ButtonDefaults.buttonColors(),
            ) {
                Icon(
                    painter = painterResource(R.drawable.search),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Search music",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            AnimatedVisibility(visible = sleepTimerActive && sleepTimer != null) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.bedtime),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Sleep timer",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (pauseWhenSongEnd) {
                                            "Pause after this song"
                                        } else {
                                            "Remaining ${makeTimeString(sleepTimeLeft)}"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(onClick = { sleepTimer?.clear() }) {
                                    Text("Stop")
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FilledTonalButton(
                                    onClick = { sleepTimer?.extend(5) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("+5 min")
                                }
                                FilledTonalButton(
                                    onClick = { sleepTimer?.extend(15) },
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
