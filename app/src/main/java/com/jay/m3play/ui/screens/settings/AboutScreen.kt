/*
 * This file is part of M3 Play.
 * License information: see LICENSE in the repository root.
 * Copyright and authorship: see Git history and any notices below.
 */

package com.jay.m3play.ui.screens.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.rememberAsyncImagePainter
import com.jay.m3play.BuildConfig
import com.jay.m3play.R
import com.jay.m3play.ui.component.SettingsPage
import com.jay.m3play.ui.component.StageMeta
import com.jay.m3play.ui.component.StageTitle
import com.jay.m3play.ui.component.StageTopBarButton
import com.jay.m3play.ui.theme.StageRadius
import com.jay.m3play.ui.theme.StageSpacing
import com.jay.m3play.ui.theme.stagePalette

@Composable
fun UserCard(
    imageUrl: String,
    name: String,
    role: String,
    onClick: () -> Unit
) {
    val palette = stagePalette()
    val shape = RoundedCornerShape(StageRadius.card)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StageSpacing.xl, vertical = StageSpacing.sm)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.surfaceRaised.copy(alpha = if (palette.isDark) 0.55f else 0.45f),
                        palette.surface
                    )
                )
            )
            .border(1.dp, palette.outline.copy(alpha = 0.65f), shape)
            .clickable(onClick = onClick)
            .padding(StageSpacing.lg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = rememberAsyncImagePainter(imageUrl),
            contentDescription = null,
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.width(StageSpacing.lg))

        Column {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = palette.heading
            )
            Text(
                text = role,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }
    }
}

@Composable
fun AboutScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val uriHandler = LocalUriHandler.current
    val palette = stagePalette()
    SettingsPage(
        title = stringResource(R.string.about),
        navController = navController,
        scrollBehavior = scrollBehavior,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(StageSpacing.sm))

        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(palette.surface),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.opentune_monochrome),
                    contentDescription = null,
                    modifier = Modifier.size(54.dp),
                    colorFilter = ColorFilter.tint(palette.accent)
                )
            }
        }

        Spacer(Modifier.height(StageSpacing.lg))

        StageTitle(text = "M3 Play", maxLines = 1)
        Spacer(Modifier.height(StageSpacing.xs))
        StageMeta(text = "v${BuildConfig.VERSION_NAME}")

        Spacer(Modifier.height(StageSpacing.sm))

        Text(
            text = "Dev By Jay 亗",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace
            ),
            fontWeight = FontWeight.Bold,
            color = palette.accent
        )

        Spacer(Modifier.height(StageSpacing.xl))

        Row(
            modifier = Modifier
                .padding(horizontal = StageSpacing.xl)
                .fillMaxWidth()
                .clip(RoundedCornerShape(StageRadius.card))
                .background(palette.surface)
                .border(
                    1.dp,
                    palette.outline.copy(alpha = 0.65f),
                    RoundedCornerShape(StageRadius.card)
                )
                .padding(vertical = StageSpacing.sm, horizontal = StageSpacing.sm),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StageTopBarButton(
                onClick = { uriHandler.openUri("https://www.facebook.com/") },
                icon = painterResource(R.drawable.facebook),
                contentDescription = "Facebook"
            )
            StageTopBarButton(
                onClick = { uriHandler.openUri("https://www.instagram.com/") },
                icon = painterResource(R.drawable.instagram),
                contentDescription = "Instagram"
            )
            StageTopBarButton(
                onClick = { uriHandler.openUri("https://github.com/JAY01-CYBER/M3-Play") },
                icon = painterResource(R.drawable.github),
                contentDescription = "GitHub"
            )
            StageTopBarButton(
                onClick = { uriHandler.openUri("upi://pay?pa=6354471314@upi&pn=Jay&cu=INR") },
                icon = painterResource(R.drawable.paypal),
                contentDescription = "Donate"
            )
        }

        Spacer(Modifier.height(StageSpacing.lg))

        UserCards(uriHandler)
    }
}

@Composable
fun UserCards(uriHandler: UriHandler) {
    Column {
        UserCard(
            imageUrl = "https://avatars.githubusercontent.com/u/82433052?v=4",
            name = "亗 Jay",
            role = "Developer",
            onClick = {
                uriHandler.openUri("https://github.com/JAY01-CYBER")
            }
        )
    }
}
