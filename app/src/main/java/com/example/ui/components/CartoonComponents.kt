package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HeroCharacter
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ExploreTeal
import com.example.ui.theme.ExploreTealDark
import com.example.ui.theme.GoldShimmer
import com.example.ui.theme.HeartRed
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.HeroBlueDark
import com.example.ui.theme.PlayOrange
import com.example.ui.theme.SkyBottom
import com.example.ui.theme.SkyMiddle
import com.example.ui.theme.SkyTop
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AutoFitText(
    text: String,
    color: Color,
    maxFontSize: TextUnit,
    minFontSize: TextUnit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    fontFamily: FontFamily = CairoFontFamily,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Start,
    tabularNums: Boolean = false,
    fillWidth: Boolean = true
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    BoxWithConstraints(modifier = modifier) {
        val maxWidthPx = with(density) { maxWidth.roundToPx() }.coerceAtLeast(1)
        val featureSettings = if (tabularNums) "tnum" else null

        val fittedSize = remember(text, maxWidthPx, maxFontSize, minFontSize, maxLines, fontWeight, featureSettings) {
            var current = maxFontSize.value
            val min = minFontSize.value
            while (current > min) {
                val result = textMeasurer.measure(
                    text = text,
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = fontWeight,
                        fontSize = current.sp,
                        lineHeight = (current + 4f).sp,
                        fontFeatureSettings = featureSettings
                    ),
                    maxLines = maxLines,
                    softWrap = maxLines > 1,
                    constraints = Constraints(maxWidth = maxWidthPx)
                )
                if (!result.hasVisualOverflow) break
                current -= 1f
            }
            current.coerceAtLeast(min).sp
        }

        Text(
            text = text,
            color = color,
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            fontSize = fittedSize,
            lineHeight = (fittedSize.value + 4f).sp,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            style = TextStyle(fontFeatureSettings = featureSettings),
            modifier = if (fillWidth) Modifier.fillMaxWidth() else Modifier
        )
    }
}

@Composable
fun SkyCloudsStarsBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sky_anim")
    val cloudDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud_drift"
    )
    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SkyTop, SkyMiddle, SkyBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                color = SunnyYellow.copy(alpha = 0.25f),
                radius = w * 0.22f,
                center = Offset(w * 0.14f, h * 0.10f)
            )
            drawCircle(
                color = SunnyYellow.copy(alpha = 0.35f),
                radius = w * 0.13f,
                center = Offset(w * 0.14f, h * 0.10f)
            )

            val starPoints = listOf(
                Offset(w * 0.85f, h * 0.12f),
                Offset(w * 0.62f, h * 0.08f),
                Offset(w * 0.28f, h * 0.22f),
                Offset(w * 0.90f, h * 0.36f),
                Offset(w * 0.10f, h * 0.46f),
                Offset(w * 0.78f, h * 0.65f),
                Offset(w * 0.16f, h * 0.82f)
            )
            starPoints.forEachIndexed { idx, pt ->
                val alpha = if (idx % 2 == 0) starPulse else (1.35f - starPulse).coerceIn(0.3f, 1f)
                drawStarShape(
                    center = pt,
                    outerRadius = if (idx % 2 == 0) 14f else 10f,
                    color = Color.White.copy(alpha = alpha * 0.75f)
                )
            }

            val cloud1X = ((cloudDrift * (w + 300f)) - 150f)
            val cloud2X = (((cloudDrift + 0.52f) % 1f) * (w + 320f)) - 160f
            val cloud3X = (((cloudDrift + 0.24f) % 1f) * (w + 280f)) - 140f

            drawFluffyCloud(Offset(cloud1X, h * 0.15f), 1.0f)
            drawFluffyCloud(Offset(cloud2X, h * 0.30f), 0.78f)
            drawFluffyCloud(Offset(cloud3X, h * 0.76f), 0.85f)
        }
        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFluffyCloud(
    center: Offset,
    scale: Float
) {
    val cColor = Color.White.copy(alpha = 0.72f)
    val r = 34f * scale
    drawCircle(color = cColor, radius = r, center = center)
    drawCircle(color = cColor, radius = r * 0.82f, center = Offset(center.x - r * 0.9f, center.y + r * 0.2f))
    drawCircle(color = cColor, radius = r * 0.85f, center = Offset(center.x + r * 0.95f, center.y + r * 0.18f))
    drawRoundRect(
        color = cColor,
        topLeft = Offset(center.x - r * 1.4f, center.y + r * 0.15f),
        size = Size(r * 2.85f, r * 0.95f),
        cornerRadius = CornerRadius(r * 0.5f, r * 0.5f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStarShape(
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val innerRadius = outerRadius * 0.45f
    val path = Path()
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (i * 36.0 - 90.0) * PI / 180.0
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}

@Composable
fun TopHeroHud(
    character: HeroCharacter,
    stars: Int,
    coins: Int,
    hearts: Int?,
    soundEnabled: Boolean,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onCharacterClick: () -> Unit,
    onSoundToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Top Action Row: Back + Character + Sound
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showBackButton) {
                    Surface(
                        shape = CircleShape,
                        color = CardWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("hud_back_button")
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = HeroBlueDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = CardWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(44.dp)
                        .border(2.5.dp, SunnyYellow, CircleShape)
                        .clip(CircleShape)
                        .clickable(onClick = onCharacterClick)
                        .testTag("hud_character_avatar")
                ) {
                    Image(
                        painter = painterResource(id = character.imageRes),
                        contentDescription = character.titleAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = CardWhite.copy(alpha = 0.92f),
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = character.titleAr,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepNavy,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = CardWhite,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("hud_sound_toggle")
            ) {
                IconButton(onClick = onSoundToggle) {
                    Icon(
                        imageVector = if (soundEnabled) {
                            Icons.AutoMirrored.Filled.VolumeUp
                        } else {
                            Icons.AutoMirrored.Filled.VolumeOff
                        },
                        contentDescription = if (soundEnabled) "إيقاف الصوت" else "تشغيل الصوت",
                        tint = HeroBlueDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Dedicated Oversized Tabular Stats Row (Stars, Coins, Hearts)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hearts != null) {
                HudStatPill(
                    icon = Icons.Default.Favorite,
                    iconTint = HeartRed,
                    borderColor = HeartRed.copy(alpha = 0.45f),
                    value = hearts.toString(),
                    bgColor = Color(0xFFFFEBEE),
                    testTag = "hud_hearts",
                    modifier = Modifier.weight(1f)
                )
            }
            HudStatPill(
                icon = Icons.Default.Star,
                iconTint = SunnyYellowDark,
                borderColor = SunnyYellowDark.copy(alpha = 0.55f),
                value = stars.toString(),
                bgColor = Color(0xFFFFFDE7),
                testTag = "hud_stars",
                modifier = Modifier.weight(1f)
            )
            HudStatPill(
                icon = Icons.Default.MonetizationOn,
                iconTint = PlayOrange,
                borderColor = PlayOrange.copy(alpha = 0.5f),
                value = coins.toString(),
                bgColor = Color(0xFFFFF3E0),
                testTag = "hud_coins",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun HudStatPill(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    bgColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.White
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        shadowElevation = 4.dp,
        modifier = modifier
            .height(44.dp)
            .border(2.dp, borderColor, RoundedCornerShape(50))
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = value,
                fontSize = 22.sp,
                lineHeight = 24.sp,
                color = DeepNavy,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
fun TactileCartoonButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    shadowColor: Color,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White,
    icon: ImageVector? = null,
    fontSize: TextUnit = 22.sp,
    minFontSize: TextUnit = 15.sp,
    height: Dp = 68.dp,
    maxLines: Int = 2,
    tabularNums: Boolean = false,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val activeBg = if (enabled) containerColor else Color(0xFFB0BEC5)
    val activeShadow = if (enabled) shadowColor else Color(0xFF78909C)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(height)
            .shadow(5.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(activeShadow)
            .clickable(enabled = enabled, onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 5.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(activeBg)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                AutoFitText(
                    text = text,
                    color = contentColor,
                    maxFontSize = fontSize,
                    minFontSize = minFontSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = maxLines,
                    textAlign = TextAlign.Center,
                    tabularNums = tabularNums,
                    fillWidth = false,
                    modifier = if (icon != null) Modifier.weight(1f, fill = false) else Modifier
                )
            }
        }
    }
}

@Composable
fun EquationDisplayBox(
    table: Int,
    multiplier: Int,
    isGolden: Boolean,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (isGolden) {
        Brush.linearGradient(listOf(Color(0xFFFFF8E1), Color(0xFFFFECB3)))
    } else {
        Brush.linearGradient(listOf(Color.White, Color(0xFFF0F9FF)))
    }
    val borderColor = if (isGolden) GoldShimmer else Color(0xFF81D4FA)

    Surface(
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 8.dp,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .border(3.dp, borderColor, RoundedCornerShape(28.dp))
            .background(bgBrush, RoundedCornerShape(28.dp))
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 20.dp, horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isGolden) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldShimmer
                ) {
                    Text(
                        text = "✨ سؤال ذهبي! نجوم ×3 ✨",
                        color = DeepNavy,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                AutoFitText(
                    text = "$table × $multiplier = ؟",
                    color = DeepNavy,
                    maxFontSize = 72.sp,
                    minFontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    tabularNums = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("question_equation_text")
                )
            }
        }
    }
}

private data class ConfettiPiece(
    val xFraction: Float,
    val startYOffset: Float,
    val speedFactor: Float,
    val color: Color,
    val sizeDp: Float,
    val rotationSpeed: Float
)

@Composable
fun ConfettiBurstOverlay(
    pulseId: Int,
    modifier: Modifier = Modifier
) {
    if (pulseId <= 0) return

    var animTarget by remember(pulseId) { mutableStateOf(0f) }
    val progress by animateFloatAsState(
        targetValue = animTarget,
        animationSpec = tween(durationMillis = 900, easing = LinearEasing),
        label = "confetti_progress"
    )

    val pieces = remember(pulseId) {
        val palette = listOf(
            SunnyYellow, PlayOrange, Color(0xFF2EC46C),
            Color(0xFF29B6F6), Color(0xFFAB47BC), Color(0xFFEF5350)
        )
        List(36) { idx ->
            val rnd = Random(pulseId * 100 + idx)
            ConfettiPiece(
                xFraction = rnd.nextFloat(),
                startYOffset = rnd.nextFloat() * -0.25f,
                speedFactor = 0.75f + rnd.nextFloat() * 0.7f,
                color = palette[idx % palette.size],
                sizeDp = 10f + rnd.nextFloat() * 12f,
                rotationSpeed = (rnd.nextFloat() - 0.5f) * 720f
            )
        }
    }

    LaunchedEffect(pulseId) {
        animTarget = 1f
    }

    if (progress < 0.99f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            pieces.forEach { p ->
                val y = (p.startYOffset + progress * p.speedFactor * 1.15f) * size.height
                val x = (p.xFraction + sin(progress * 6f + p.xFraction * 10f) * 0.04f) * size.width
                if (y in -40f..size.height + 40f) {
                    rotate(degrees = progress * p.rotationSpeed, pivot = Offset(x, y)) {
                        drawRoundRect(
                            color = p.color.copy(alpha = (1f - progress * 0.5f).coerceIn(0f, 1f)),
                            topLeft = Offset(x - p.sizeDp / 2f, y - p.sizeDp / 2f),
                            size = Size(p.sizeDp, p.sizeDp * 0.65f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                    }
                }
            }
        }
    }
}

const val DIRECT_LINK_AD_URL = "https://motionless-bus.com/LrmKb0"

@Composable
fun DirectLinkExploreButton(
    modifier: Modifier = Modifier,
    testTag: String = "direct_link_explore_button"
) {
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(62.dp)
            .shadow(5.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(ExploreTealDark)
            .clickable {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DIRECT_LINK_AD_URL)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                runCatching { context.startActivity(intent) }
            }
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 5.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ExploreTeal)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "استكشف الآن ✨",
                    color = Color.White,
                    fontFamily = CairoFontFamily,
                    fontSize = 19.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "إعلان",
                    color = Color.White.copy(alpha = 0.92f),
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
