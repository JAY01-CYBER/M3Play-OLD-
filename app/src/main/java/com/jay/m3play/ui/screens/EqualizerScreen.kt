/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.jay.m3play.LocalPlayerAwareWindowInsets
import com.jay.m3play.R
import com.jay.m3play.audio.EQ_BAND_FREQUENCIES
import com.jay.m3play.audio.EQ_BAND_LABELS
import com.jay.m3play.audio.EQ_MAX_GAIN_DB
import com.jay.m3play.audio.EQ_MAX_PREAMP_DB
import com.jay.m3play.audio.EqualizerRepository
import com.jay.m3play.audio.EqualizerSettings
import com.jay.m3play.audio.EqPreset
import com.jay.m3play.audio.NativeEqController
import com.jay.m3play.ui.component.LiquidGlassSurface
import com.jay.m3play.ui.component.SettingsTopAppBar
import com.jay.m3play.ui.component.StageEyebrow
import com.jay.m3play.ui.component.StageScreenBackdrop
import com.jay.m3play.ui.component.liquidGlass
import com.jay.m3play.ui.component.StageMeta
import com.jay.m3play.ui.component.StageTitle
import com.jay.m3play.ui.theme.StagePalette
import com.jay.m3play.ui.theme.StageRadius
import com.jay.m3play.ui.theme.StageSpacing
import com.jay.m3play.ui.theme.stagePalette
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqualizerScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val context = LocalContext.current
    val repository = remember { EqualizerRepository(context) }
    val persisted by repository.settings.collectAsStateWithLifecycle(initialValue = null)
    val palette = stagePalette()
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        StageScreenBackdrop(modifier = Modifier.matchParentSize())
        val loaded = persisted
        if (loaded == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = palette.accent)
            }
        } else {
            EqualizerBody(
                persisted = loaded,
                palette = palette,
                navController = navController,
                scrollBehavior = scrollBehavior,
                onPreview = NativeEqController::updateSettings,
                onPersist = { transform -> scope.launch { repository.update(transform) } }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EqualizerBody(
    persisted: EqualizerSettings,
    palette: StagePalette,
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
    onPreview: (EqualizerSettings) -> Unit,
    onPersist: ((EqualizerSettings) -> EqualizerSettings) -> Unit,
) {
    var settings by remember { mutableStateOf(persisted) }
    var adjusting by remember { mutableStateOf(false) }

    LaunchedEffect(persisted) {
        if (!adjusting) {
            settings = persisted
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                LocalPlayerAwareWindowInsets.current.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = StageSpacing.xl)
    ) {
        Spacer(
            Modifier
                .windowInsetsPadding(
                    LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Top)
                )
                .height(80.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StageEyebrow(text = stringResource(R.string.equalizer_eyebrow))
                Spacer(Modifier.height(6.dp))
                StageTitle(text = stringResource(R.string.equalizer_headline))
                Spacer(Modifier.height(6.dp))
                StageMeta(text = stringResource(R.string.equalizer_tagline))
            }
            Spacer(Modifier.width(StageSpacing.md))
            ResetPill(
                label = stringResource(R.string.equalizer_reset),
                palette = palette,
                onClick = {
                    adjusting = true
                    val reset = settings.copy(
                        preset = EqPreset.Flat,
                        preampDb = 0f,
                        bandGainsDb = List(EQ_BAND_LABELS.size) { 0f }
                    )
                    settings = reset
                    onPreview(reset)
                    adjusting = false
                    onPersist { current ->
                        current.copy(
                            preset = EqPreset.Flat,
                            preampDb = 0f,
                            bandGainsDb = List(EQ_BAND_LABELS.size) { 0f }
                        )
                    }
                }
            )
        }

        Spacer(Modifier.height(StageSpacing.xl))

        ResponseCurveCard(settings = settings, palette = palette)

        Spacer(Modifier.height(StageSpacing.lg))

        EngineToggleCard(
            enabled = settings.enabled,
            palette = palette,
            onEnabledChange = { enabled ->
                val updated = settings.copy(enabled = enabled)
                settings = updated
                onPreview(updated)
                onPersist { it.copy(enabled = enabled) }
            }
        )

        Spacer(Modifier.height(StageSpacing.lg))

        PresetCard(
            selected = settings.preset,
            palette = palette,
            onPresetSelected = { preset ->
                val updated = settings.withPreset(preset)
                settings = updated
                onPreview(updated)
                onPersist { it.withPreset(preset) }
            }
        )

        Spacer(Modifier.height(StageSpacing.lg))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    shape = RoundedCornerShape(StageRadius.card),
                    tint = palette.surface,
                    glow = palette.accent,
                    tintAlpha = 0.74f,
                )
                .padding(horizontal = StageSpacing.lg, vertical = StageSpacing.lg)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.equalizer_bands),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.heading
                )
                Spacer(Modifier.height(StageSpacing.sm))
                for (index in EQ_BAND_LABELS.indices) {
                    val gain = settings.bandGainsDb.getOrElse(index) { 0f }
                    BandSliderRow(
                        label = EQ_BAND_LABELS[index],
                        value = gain,
                        palette = palette,
                        onChange = { newValue ->
                            adjusting = true
                            val updated = settings.withBandGain(index, newValue)
                            settings = updated
                            onPreview(updated)
                        },
                        onChangeFinished = {
                            adjusting = false
                            val finalValue = settings.bandGainsDb.getOrElse(index) { 0f }
                            onPersist { it.withBandGain(index, finalValue) }
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(StageSpacing.lg))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(
                    shape = RoundedCornerShape(StageRadius.card),
                    tint = palette.surface,
                    glow = palette.accent,
                    tintAlpha = 0.74f,
                )
                .padding(horizontal = StageSpacing.lg, vertical = StageSpacing.lg)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.equalizer_preamp),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.heading
                        )
                        Text(
                            text = stringResource(R.string.equalizer_preamp_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Text(
                        text = formatDb(settings.preampDb),
                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                        color = palette.accent
                    )
                }
                Slider(
                    value = settings.preampDb,
                    onValueChange = { newValue ->
                        adjusting = true
                        val updated = settings.copy(
                            preampDb = newValue.coerceIn(-EQ_MAX_PREAMP_DB, EQ_MAX_PREAMP_DB),
                            preset = EqPreset.Custom
                        )
                        settings = updated
                        onPreview(updated)
                    },
                    onValueChangeFinished = {
                        adjusting = false
                        val finalValue = settings.preampDb
                        onPersist {
                            it.copy(
                                preampDb = finalValue.coerceIn(-EQ_MAX_PREAMP_DB, EQ_MAX_PREAMP_DB),
                                preset = EqPreset.Custom
                            )
                        }
                    },
                    valueRange = -EQ_MAX_PREAMP_DB..EQ_MAX_PREAMP_DB,
                    colors = audioSliderColors(palette)
                )
            }
        }

        Spacer(Modifier.height(StageSpacing.xxl))
    }

    SettingsTopAppBar(
        stringResource(R.string.equalizer),
        navController,
        scrollBehavior
    )
}

@Composable
private fun ResponseCurveCard(
    settings: EqualizerSettings,
    palette: StagePalette,
) {
    val response = remember(settings) {
        val pointCount = 96
        val frequencies = FloatArray(pointCount) { index ->
            20f * 1000f.pow(index.toFloat() / (pointCount - 1))
        }
        NativeEqController.responseDb(frequencies)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(StageRadius.card),
                tint = palette.surface,
                glow = palette.accent,
                tintAlpha = 0.74f,
            )
            .padding(horizontal = StageSpacing.lg, vertical = StageSpacing.lg)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.equalizer_response),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.heading
                )
                Text(
                    text = if (settings.enabled) {
                        stringResource(R.string.equalizer_engine_active)
                    } else {
                        stringResource(R.string.equalizer_engine_bypassed)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (settings.enabled) palette.accent else palette.textSecondary
                )
            }
            Spacer(Modifier.height(StageSpacing.md))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                val maxDb = 15f
                val midY = size.height / 2f
                fun yFor(db: Float): Float {
                    val normalized = ((db.coerceIn(-maxDb, maxDb) + maxDb) / (2f * maxDb))
                    return size.height * (1f - normalized)
                }

                listOf(-12f, -6f, 0f, 6f, 12f).forEach { db ->
                    val y = yFor(db)
                    drawLine(
                        color = palette.outline.copy(alpha = if (db == 0f) 0.9f else 0.45f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (db == 0f) 1.5.dp.toPx() else 1.dp.toPx()
                    )
                }

                val minFreq = 20f
                val maxFreq = 20000f
                EQ_BAND_FREQUENCIES.forEach { frequency ->
                    val x = size.width * (ln(frequency / minFreq) / ln(maxFreq / minFreq))
                    drawLine(
                        color = palette.outline.copy(alpha = 0.35f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (response.isNotEmpty()) {
                    val path = Path()
                    response.forEachIndexed { index, db ->
                        val x = size.width * index.toFloat() / (response.size - 1).coerceAtLeast(1)
                        val y = yFor(db)
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    val curveColor = if (settings.enabled) palette.accent else palette.textSecondary.copy(alpha = 0.6f)
                    drawPath(
                        path = path,
                        color = curveColor.copy(alpha = 0.18f),
                        style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = path,
                        color = curveColor,
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
    }
}

@Composable
private fun EngineToggleCard(
    enabled: Boolean,
    palette: StagePalette,
    onEnabledChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(StageRadius.card),
                tint = palette.surface,
                glow = palette.accent,
                tintAlpha = 0.74f,
            )
            .padding(horizontal = StageSpacing.lg, vertical = StageSpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.accent.copy(alpha = 0.14f))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.graphic_eq),
                contentDescription = null,
                tint = palette.accent
            )
        }
        Spacer(Modifier.width(StageSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.equalizer_enabled_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.heading
            )
            Text(
                text = stringResource(R.string.equalizer_enabled_desc),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
        Spacer(Modifier.width(StageSpacing.md))
        Switch(
            checked = enabled,
            onCheckedChange = onEnabledChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accent,
                checkedBorderColor = palette.accent,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.surfaceRaised,
                uncheckedBorderColor = palette.outline
            )
        )
    }
}

@Composable
private fun PresetCard(
    selected: EqPreset,
    palette: StagePalette,
    onPresetSelected: (EqPreset) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(
                shape = RoundedCornerShape(StageRadius.card),
                tint = palette.surface,
                glow = palette.accent,
                tintAlpha = 0.74f,
            )
            .padding(vertical = StageSpacing.lg)
    ) {
        Text(
            text = stringResource(R.string.equalizer_presets),
            modifier = Modifier.padding(horizontal = StageSpacing.lg),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.heading
        )
        Spacer(Modifier.height(StageSpacing.md))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = StageSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(StageSpacing.sm)
        ) {
            EqPreset.entries
                .filter { it != EqPreset.Custom }
                .forEach { preset ->
                    val isSelected = preset == selected
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) palette.accent else palette.surfaceRaised)
                            .border(
                                1.dp,
                                if (isSelected) palette.accent else palette.outline,
                                CircleShape
                            )
                            .clickable { onPresetSelected(preset) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isSelected) palette.onAccent else palette.textPrimary
                        )
                    }
                }
        }
    }
}

@Composable
private fun BandSliderRow(
    label: String,
    value: Float,
    palette: StagePalette,
    onChange: (Float) -> Unit,
    onChangeFinished: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.width(40.dp),
            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
            color = palette.textSecondary
        )
        Slider(
            value = value,
            onValueChange = onChange,
            onValueChangeFinished = onChangeFinished,
            valueRange = -EQ_MAX_GAIN_DB..EQ_MAX_GAIN_DB,
            modifier = Modifier.weight(1f),
            colors = audioSliderColors(palette)
        )
        Text(
            text = formatDb(value),
            modifier = Modifier.width(56.dp),
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = if (value == 0f) palette.textSecondary else palette.accent,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun ResetPill(
    label: String,
    palette: StagePalette,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(palette.surfaceRaised)
            .border(1.dp, palette.outline, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary
        )
    }
}

@Composable
private fun audioSliderColors(palette: StagePalette) = SliderDefaults.colors(
    thumbColor = palette.accent,
    activeTrackColor = palette.accent,
    inactiveTrackColor = palette.outline,
    activeTickColor = Color.Transparent,
    inactiveTickColor = Color.Transparent
)

private fun formatDb(value: Float): String {
    val rounded = (value * 10f).toInt() / 10f
    val prefix = if (rounded > 0f) "+" else ""
    return String.format(Locale.US, "%s%.1f dB", prefix, rounded)
}
