/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.datastore.preferences.core.edit
import com.jay.m3play.R
import com.jay.m3play.constants.DarkModeKey
import com.jay.m3play.constants.WelcomeCompletedKey
import com.jay.m3play.ui.screens.settings.DarkMode
import com.jay.m3play.ui.utils.ExpressiveMotion
import com.jay.m3play.utils.dataStore
import com.jay.m3play.utils.rememberEnumPreference
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private const val WELCOME_PAGE_COUNT = 3

@Composable
fun WelcomeGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val completed by produceState<Boolean?>(initialValue = null) {
        context.dataStore.data
            .map { preferences -> preferences[WelcomeCompletedKey] ?: false }
            .collect { value = it }
    }

    when (completed) {
        null -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        )
        false -> WelcomeScreen(
            onFinish = {
                scope.launch {
                    context.dataStore.edit { preferences ->
                        preferences[WelcomeCompletedKey] = true
                    }
                }
            },
        )
        else -> content()
    }
}

@Composable
fun WelcomeScreen(onFinish: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { WELCOME_PAGE_COUNT })
    val (darkMode, onDarkModeChange) = rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)

    var notificationsGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationsGranted = granted
    }

    val currentPage = pagerState.currentPage
    val goToPage: (Int) -> Unit = { target ->
        scope.launch { pagerState.animateScrollToPage(target.coerceIn(0, WELCOME_PAGE_COUNT - 1)) }
    }

    BackHandler(enabled = currentPage > 0) {
        goToPage(currentPage - 1)
    }

    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.surface),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = colorScheme.primaryContainer.copy(alpha = 0.55f),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width * 0.92f, size.height * 0.06f),
            )
            drawCircle(
                color = colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                radius = size.minDimension * 0.5f,
                center = Offset(size.width * 0.02f, size.height * 0.96f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.welcome_step_of, currentPage + 1, WELCOME_PAGE_COUNT),
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                if (currentPage < WELCOME_PAGE_COUNT - 1) {
                    TextButton(onClick = onFinish) {
                        Text(stringResource(R.string.welcome_skip))
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                pageSpacing = 24.dp,
            ) { page ->
                when (page) {
                    0 -> WelcomeHeroPage()
                    1 -> WelcomeAppearancePage(
                        darkMode = darkMode,
                        onDarkModeChange = onDarkModeChange,
                    )
                    else -> WelcomeReadyPage(
                        notificationsGranted = notificationsGranted,
                        onAllowNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(WELCOME_PAGE_COUNT) { index ->
                    val selected = index == currentPage
                    val indicatorWidth by animateDpAsState(
                        targetValue = if (selected) 32.dp else 8.dp,
                        animationSpec = ExpressiveMotion.fastSpatial(),
                        label = "welcomeIndicatorWidth",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = indicatorWidth, height = 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) colorScheme.primary else colorScheme.outlineVariant,
                            ),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (currentPage > 0) {
                    FilledTonalButton(
                        onClick = { goToPage(currentPage - 1) },
                        modifier = Modifier.height(56.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                    ) {
                        Text(stringResource(R.string.welcome_back))
                    }
                    Spacer(Modifier.width(12.dp))
                }
                Button(
                    onClick = {
                        if (currentPage == WELCOME_PAGE_COUNT - 1) {
                            onFinish()
                        } else {
                            goToPage(currentPage + 1)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                ) {
                    Text(
                        text = stringResource(
                            when (currentPage) {
                                0 -> R.string.welcome_get_started
                                1 -> R.string.welcome_continue
                                else -> R.string.welcome_start_listening
                            },
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeHeroPage() {
    val colorScheme = MaterialTheme.colorScheme
    val breathing = rememberInfiniteTransition(label = "welcomeBreathing")
    val breatheScale by breathing.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "welcomeBreatheScale",
    )
    val entrance = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, animationSpec = tween(durationMillis = 500, easing = ExpressiveMotion.FluidEasing))
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .graphicsLayer {
                alpha = entrance.value
                translationY = (1f - entrance.value) * 32.dp.toPx()
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(248.dp)
                .graphicsLayer {
                    scaleX = breatheScale
                    scaleY = breatheScale
                }
                .clip(MaterialTheme.shapes.extraLarge)
                .background(
                    Brush.linearGradient(
                        listOf(
                            colorScheme.primary,
                            colorScheme.tertiary,
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.music_note),
                contentDescription = null,
                tint = colorScheme.onPrimary,
                modifier = Modifier.size(112.dp),
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(20.dp)
                    .size(56.dp),
                shape = CircleShape,
                color = colorScheme.surfaceContainerHighest,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.auto_awesome),
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(36.dp))
        Text(
            text = stringResource(R.string.welcome_title),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.welcome_body),
            style = MaterialTheme.typography.bodyLarge,
            color = colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WelcomeAppearancePage(
    darkMode: DarkMode,
    onDarkModeChange: (DarkMode) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 24.dp, bottom = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.welcome_appearance_title),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = colorScheme.onSurface,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.welcome_appearance_body),
            style = MaterialTheme.typography.bodyLarge,
            color = colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))

        val options = listOf(
            Triple(DarkMode.AUTO, R.string.welcome_theme_system, R.drawable.auto_awesome),
            Triple(DarkMode.OFF, R.string.welcome_theme_light, R.drawable.contrast),
            Triple(DarkMode.ON, R.string.welcome_theme_dark, R.drawable.dark_mode),
        )
        options.forEach { (mode, labelRes, iconRes) ->
            val selected = darkMode == mode
            Surface(
                selected = selected,
                onClick = { onDarkModeChange(mode) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = MaterialTheme.shapes.large,
                color = if (selected) colorScheme.secondaryContainer else colorScheme.surfaceContainerHigh,
                contentColor = if (selected) colorScheme.onSecondaryContainer else colorScheme.onSurface,
                border = if (selected) BorderStroke(2.dp, colorScheme.primary) else null,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colorScheme.primary else colorScheme.surfaceContainerHighest,
                        contentColor = if (selected) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    if (selected) {
                        Icon(
                            painter = painterResource(R.drawable.check_circle),
                            contentDescription = stringResource(R.string.welcome_selected),
                            tint = colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
            ),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.welcome_preview_title),
                    style = MaterialTheme.typography.labelLarge,
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(colorScheme.primary),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.welcome_preview_track),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.welcome_preview_artist),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                    }
                    Icon(
                        painter = painterResource(R.drawable.music_note),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeReadyPage(
    notificationsGranted: Boolean,
    onAllowNotifications: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 24.dp, bottom = 8.dp),
    ) {
        Text(
            text = stringResource(R.string.welcome_ready_title),
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = colorScheme.onSurface,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.welcome_ready_body),
            style = MaterialTheme.typography.bodyLarge,
            color = colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))

        val features = listOf(
            Triple(R.drawable.offline, R.string.welcome_feature_offline_title, R.string.welcome_feature_offline_body),
            Triple(R.drawable.lyrics, R.string.welcome_feature_lyrics_title, R.string.welcome_feature_lyrics_body),
            Triple(R.drawable.equalizer, R.string.welcome_feature_eq_title, R.string.welcome_feature_eq_body),
        )
        features.forEach { (iconRes, titleRes, bodyRes) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.tertiaryContainer,
                    contentColor = colorScheme.onTertiaryContainer,
                ) {
                    Box(
                        modifier = Modifier.size(52.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(bodyRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = colorScheme.surfaceContainerHigh,
            ),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.welcome_notifications_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (notificationsGranted) {
                        Icon(
                            painter = painterResource(R.drawable.check_circle),
                            contentDescription = stringResource(R.string.welcome_notifications_granted),
                            tint = colorScheme.primary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        if (notificationsGranted) {
                            R.string.welcome_notifications_granted_body
                        } else {
                            R.string.welcome_notifications_body
                        },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                )
                if (!notificationsGranted) {
                    Spacer(Modifier.height(14.dp))
                    FilledTonalButton(
                        onClick = onAllowNotifications,
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Text(stringResource(R.string.welcome_allow_notifications))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
