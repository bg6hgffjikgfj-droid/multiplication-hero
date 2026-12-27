package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveRoundState
import com.example.model.AnswerFeedback
import com.example.model.GameMode
import com.example.ui.components.AutoFitText
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.EquationDisplayBox
import com.example.ui.components.TactileCartoonButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleDark
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldShimmer
import com.example.ui.theme.HeartRed
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.HeroBlueDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PlayOrange
import com.example.ui.theme.PlayOrangeDark
import com.example.ui.theme.SunnyYellowDark
import kotlin.math.roundToInt

@Composable
fun GamePlayScreen(
    roundState: ActiveRoundState?,
    totalAnswered: Int,
    onAnswerSelected: (Int) -> Unit,
    onShareResult: (ActiveRoundState) -> Unit,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler { onBackHome() }

    if (roundState == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            TactileCartoonButton(
                text = "العودة للرئيسية",
                onClick = onBackHome,
                containerColor = HeroBlue,
                shadowColor = HeroBlueDark
            )
        }
        return
    }

    if (roundState.isFinished) {
        RoundSummaryView(
            roundState = roundState,
            totalAnswered = totalAnswered,
            onShareResult = { onShareResult(roundState) },
            onPlayAgain = onPlayAgain,
            onBackHome = onBackHome
        )
        return
    }

    val question = roundState.currentQuestion ?: return
    val isCorrectPulse = roundState.lastFeedback is AnswerFeedback.Correct

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 32.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Game Status Strip: Mode + Question Number + Fire Streak
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CardWhite,
                    shadowElevation = 3.dp
                ) {
                    Text(
                        text = if (roundState.tableNumber != null) {
                            "جدول ${roundState.tableNumber}"
                        } else {
                            question.visualMode.titleAr
                        },
                        color = HeroBlueDark,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (roundState.streak >= 3) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFFEDE0),
                            modifier = Modifier
                                .border(2.dp, PlayOrange, RoundedCornerShape(50))
                                .testTag("fire_streak_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "سلسلة نارية",
                                    tint = PlayOrange,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = "×${roundState.streak}",
                                    color = PlayOrangeDark,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CardWhite,
                        shadowElevation = 3.dp,
                        modifier = Modifier.border(1.5.dp, HeroBlue.copy(alpha = 0.35f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = if (roundState.mode == GameMode.SPEED_CHALLENGE) {
                                "النقاط: ${roundState.correctCount}"
                            } else {
                                "${roundState.currentIndex + 1} من ${roundState.questions.size}"
                            },
                            color = DeepNavy,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Battle Mode Dual Progress Bar
            if (roundState.mode == GameMode.BATTLE) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "أنت: ${roundState.correctCount}",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MintGreenDark,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                            Text(
                                text = "⚔️ ضد ${roundState.rivalName}",
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepNavy,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "${roundState.rivalName}: ${roundState.rivalScore}",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PlayOrangeDark,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { (roundState.correctCount / 10f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = MintGreen,
                                trackColor = Color(0xFFE8F5E9),
                                strokeCap = StrokeCap.Round
                            )
                            LinearProgressIndicator(
                                progress = { (roundState.rivalScore / 10f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = PlayOrange,
                                trackColor = Color(0xFFFFF3E0),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            // Visual Game Mode Header (Car Race Track OR Build Tower)
            when (question.visualMode) {
                GameMode.CAR_RACE -> CarRaceTrackView(
                    progress = roundState.carProgress,
                    total = if (roundState.mode == GameMode.SPEED_CHALLENGE) 15 else roundState.questions.size
                )
                GameMode.BUILD_TOWER -> BuildTowerStageView(
                    bricks = roundState.towerBricks,
                    total = if (roundState.mode == GameMode.SPEED_CHALLENGE) 15 else roundState.questions.size
                )
                else -> Unit
            }

            // Big Multiplication Question Card
            EquationDisplayBox(
                table = question.table,
                multiplier = question.multiplier,
                isGolden = question.isGolden
            )

            // Colorful Timer Bar
            val timerFraction = (roundState.timeLeftSeconds.toFloat() / roundState.maxTimeSeconds.coerceAtLeast(1))
                .coerceIn(0f, 1f)
            val timerColor = when {
                timerFraction > 0.5f -> MintGreen
                timerFraction > 0.25f -> PlayOrange
                else -> HeartRed
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = "الوقت المتبقي",
                    tint = timerColor,
                    modifier = Modifier.size(26.dp)
                )
                LinearProgressIndicator(
                    progress = { timerFraction },
                    modifier = Modifier
                        .weight(1f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(50)),
                    color = timerColor,
                    trackColor = Color.White.copy(alpha = 0.78f),
                    strokeCap = StrokeCap.Round
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardWhite,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = "${roundState.timeLeftSeconds} ث",
                        fontWeight = FontWeight.ExtraBold,
                        color = DeepNavy,
                        fontSize = 23.sp,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("timer_seconds_text")
                    )
                }
            }

            // Feedback Banner (Lightning / Golden / Correct / Wrong)
            AnimatedVisibility(
                visible = roundState.lastFeedback != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut()
            ) {
                when (val fb = roundState.lastFeedback) {
                    is AnswerFeedback.Correct -> {
                        val bannerText = buildString {
                            if (fb.isLightning) append("⚡ إجابة صاعقة! ") else append("🎉 أحسنت! ")
                            append("+${fb.starsEarned} ⭐")
                            if (fb.addedSeconds > 0) append(" • +${fb.addedSeconds} ث")
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MintGreen,
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = bannerText,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                fontSize = 20.sp,
                                lineHeight = 26.sp,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp)
                            )
                        }
                    }
                    is AnswerFeedback.Wrong -> {
                        val msg = if (fb.timedOut) {
                            "⏰ انتهى الوقت! الإجابة: ${fb.correctAnswer}"
                        } else {
                            "الإجابة الصحيحة: ${fb.correctAnswer}"
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = HeartRed,
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = msg,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                fontSize = 20.sp,
                                lineHeight = 26.sp,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp)
                            )
                        }
                    }
                    null -> Unit
                }
            }

            // Interactive Answer Stage (Balloon Pop OR Big 4 Answer Buttons)
            if (question.visualMode == GameMode.BALLOON_POP) {
                BalloonPopStage(
                    options = question.options,
                    onBalloonTap = onAnswerSelected,
                    modifier = Modifier
                        .height(252.dp)
                        .fillMaxWidth()
                )
            } else {
                AnswerButtonsGrid(
                    options = question.options,
                    onOptionClick = onAnswerSelected,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (isCorrectPulse) {
            ConfettiBurstOverlay(pulseId = roundState.feedbackPulseId)
        }
    }
}

@Composable
private fun AnswerButtonsGrid(
    options: List<Int>,
    onOptionClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonPalette = listOf(
        HeroBlue to HeroBlueDark,
        PlayOrange to PlayOrangeDark,
        MintGreen to MintGreenDark,
        BerryPurple to BerryPurpleDark
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        for (rowIdx in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (colIdx in 0 until 2) {
                    val idx = rowIdx * 2 + colIdx
                    val opt = options.getOrNull(idx) ?: continue
                    val (bg, shadow) = buttonPalette[idx % buttonPalette.size]
                    TactileCartoonButton(
                        text = opt.toString(),
                        onClick = { onOptionClick(opt) },
                        containerColor = bg,
                        shadowColor = shadow,
                        fontSize = 40.sp,
                        minFontSize = 28.sp,
                        height = 92.dp,
                        maxLines = 1,
                        tabularNums = true,
                        modifier = Modifier.weight(1f),
                        testTag = "answer_option_$idx"
                    )
                }
            }
        }
    }
}

@Composable
private fun BalloonPopStage(
    options: List<Int>,
    onBalloonTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "balloon_bob")
    val bob1 by infinite.animateFloat(
        initialValue = -10f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "b1"
    )
    val bob2 by infinite.animateFloat(
        initialValue = 12f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(tween(1750, easing = LinearEasing), RepeatMode.Reverse),
        label = "b2"
    )

    val balloonColors = listOf(
        Color(0xFFFF5252),
        Color(0xFF29B6F6),
        Color(0xFFFFB300),
        Color(0xFF66BB6A)
    )

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.45f))
            .border(2.dp, Color.White, RoundedCornerShape(24.dp))
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎈 اضغط البالون الصحيح",
                fontWeight = FontWeight.ExtraBold,
                color = HeroBlueDark,
                fontSize = 19.sp
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                options.forEachIndexed { idx, opt ->
                    val yOffset = if (idx % 2 == 0) bob1 else bob2
                    val color = balloonColors[idx % balloonColors.size]
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .offset { IntOffset(0, yOffset.roundToInt()) }
                            .clickable { onBalloonTap(opt) }
                            .padding(horizontal = 3.dp, vertical = 6.dp)
                            .testTag("balloon_option_$idx")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 86.dp, height = 106.dp)
                                .shadow(6.dp, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(color.copy(alpha = 0.85f), color)
                                    )
                                )
                                .border(2.5.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(50)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 14.dp, top = 14.dp)
                                    .size(width = 14.dp, height = 22.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.45f))
                            )
                            Text(
                                text = opt.toString(),
                                color = Color.White,
                                fontSize = 35.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(width = 10.dp, height = 8.dp)
                                .background(color, RoundedCornerShape(3.dp))
                        )
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(26.dp)
                                .background(MutedSlate.copy(alpha = 0.65f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CarRaceTrackView(
    progress: Int,
    total: Int
) {
    val targetFraction = (progress.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedCar by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = 0.7f),
        label = "car_pos"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .testTag("car_race_track")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🏎️ سباق السيارات",
                    fontWeight = FontWeight.ExtraBold,
                    color = HeroBlueDark,
                    fontSize = 18.sp
                )
                Text(
                    text = "$progress من $total 🏁",
                    fontWeight = FontWeight.ExtraBold,
                    color = MintGreenDark,
                    fontSize = 21.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val trackH = size.height * 0.72f
                val trackTop = (size.height - trackH) / 2f

                drawRoundRect(
                    color = Color(0xFF455A64),
                    topLeft = Offset(0f, trackTop),
                    size = Size(size.width, trackH),
                    cornerRadius = CornerRadius(18f, 18f)
                )

                val dashWidth = 22f
                var x = 16f
                while (x < size.width - 36f) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.7f),
                        start = Offset(x, size.height / 2f),
                        end = Offset(x + dashWidth, size.height / 2f),
                        strokeWidth = 4f
                    )
                    x += dashWidth * 1.9f
                }

                val finishX = size.width - 28f
                for (row in 0 until 4) {
                    drawRect(
                        color = if (row % 2 == 0) Color.White else Color.Black,
                        topLeft = Offset(finishX, trackTop + row * (trackH / 4f)),
                        size = Size(12f, trackH / 4f)
                    )
                }

                val carW = 64f
                val carH = trackH * 0.72f
                val maxTravel = (finishX - carW - 12f).coerceAtLeast(10f)
                val carX = 8f + animatedCar * maxTravel
                val carY = (size.height - carH) / 2f

                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.25f),
                    topLeft = Offset(carX + 4f, carY + 5f),
                    size = Size(carW, carH),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = PlayOrange,
                    topLeft = Offset(carX, carY),
                    size = Size(carW, carH),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = Color(0xFF81D4FA),
                    topLeft = Offset(carX + carW * 0.28f, carY + carH * 0.18f),
                    size = Size(carW * 0.44f, carH * 0.64f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawCircle(Color.Black, radius = 7f, center = Offset(carX + 14f, carY + 1f))
                drawCircle(Color.Black, radius = 7f, center = Offset(carX + carW - 14f, carY + 1f))
                drawCircle(Color.Black, radius = 7f, center = Offset(carX + 14f, carY + carH - 1f))
                drawCircle(Color.Black, radius = 7f, center = Offset(carX + carW - 14f, carY + carH - 1f))
            }
        }
    }
}

@Composable
private fun BuildTowerStageView(
    bricks: Int,
    total: Int
) {
    val brickPalette = listOf(
        PlayOrange, HeroBlue, MintGreen, BerryPurple, SunnyYellowDark
    )
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(122.dp)
            .testTag("build_tower_stage")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "🏗️ ابنِ البرج",
                    fontWeight = FontWeight.ExtraBold,
                    color = HeroBlueDark,
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$bricks من $total طابق",
                    fontWeight = FontWeight.ExtraBold,
                    color = MintGreenDark,
                    fontSize = 22.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = "طوبة لكل إجابة",
                    color = MutedSlate,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Canvas(
                modifier = Modifier
                    .width(120.dp)
                    .fillMaxHeight()
            ) {
                drawRoundRect(
                    color = MintGreen,
                    topLeft = Offset(8f, size.height - 12f),
                    size = Size(size.width - 16f, 12f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                val maxVisible = 8
                val visibleBricks = bricks.coerceAtMost(maxVisible)
                val brickH = ((size.height - 22f) / maxVisible).coerceAtLeast(8f)
                val brickW = size.width * 0.62f
                val startX = (size.width - brickW) / 2f

                for (i in 0 until visibleBricks) {
                    val y = size.height - 14f - (i + 1) * brickH
                    val color = brickPalette[i % brickPalette.size]
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(startX, y + 1.5f),
                        size = Size(brickW, brickH - 3f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }

                if (visibleBricks > 0) {
                    val topY = size.height - 14f - visibleBricks * brickH
                    drawLine(
                        color = DeepNavy,
                        start = Offset(size.width / 2f, topY),
                        end = Offset(size.width / 2f, topY - 14f),
                        strokeWidth = 3f
                    )
                    val flagPath = Path().apply {
                        moveTo(size.width / 2f, topY - 14f)
                        lineTo(size.width / 2f + 14f, topY - 9f)
                        lineTo(size.width / 2f, topY - 4f)
                        close()
                    }
                    drawPath(flagPath, GoldShimmer)
                }
            }
        }
    }
}

@Composable
private fun RoundSummaryView(
    roundState: ActiveRoundState,
    totalAnswered: Int,
    onShareResult: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    val scrollState = rememberScrollState()
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (roundState.victory) {
            ConfettiBurstOverlay(pulseId = 999)
        }
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .verticalScroll(scrollState)
                .testTag("round_summary_card")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = if (roundState.victory) GoldShimmer else PlayOrange,
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = when {
                        roundState.mode == GameMode.BATTLE && roundState.victory -> "🏆 فزت في المعركة!"
                        roundState.mode == GameMode.BATTLE -> "👏 منافسة رائعة!"
                        roundState.victory -> "🎉 أحسنت يا بطل!"
                        else -> "💪 حاول مجدداً!"
                    },
                    fontSize = 28.sp,
                    lineHeight = 36.sp,
                    color = DeepNavy,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryStatChip("⭐ النجوم", "+${roundState.scoreStars}", Color(0xFFFFF8E1), Modifier.weight(1f))
                    SummaryStatChip("🪙 العملات", "+${roundState.scoreCoins}", Color(0xFFFFF3E0), Modifier.weight(1f))
                    SummaryStatChip("✓ الصحيحة", "${roundState.correctCount}", Color(0xFFE8F5E9), Modifier.weight(1f))
                }

                if (roundState.newlyUnlockedCardTable != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFE0F7FA),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, HeroBlue, RoundedCornerShape(18.dp))
                    ) {
                        Text(
                            text = "🃏 بطاقة جدول ${roundState.newlyUnlockedCardTable} مفتوحة!",
                            fontSize = 18.sp,
                            lineHeight = 25.sp,
                            color = HeroBlueDark,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                roundState.newlyUnlockedCharacters.forEach { character ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFF3E5F5),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = character.imageRes),
                                contentDescription = character.titleAr,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "🎊 شخصية جديدة: ${character.titleAr}!",
                                fontSize = 18.sp,
                                lineHeight = 25.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BerryPurpleDark
                            )
                        }
                    }
                }

                if (roundState.victory && roundState.tableNumber != null) {
                    Text(
                        text = "🌟 أتممت جدول ${roundState.tableNumber} بنجاح!",
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        color = MintGreenDark,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                TactileCartoonButton(
                    text = "شارك نتيجتك 🏆",
                    icon = Icons.Default.Share,
                    containerColor = PlayOrange,
                    shadowColor = PlayOrangeDark,
                    fontSize = 21.sp,
                    height = 68.dp,
                    onClick = onShareResult,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "summary_share_result_button"
                )

                TactileCartoonButton(
                    text = "العب مجدداً",
                    icon = Icons.Default.Refresh,
                    containerColor = MintGreen,
                    shadowColor = MintGreenDark,
                    fontSize = 21.sp,
                    height = 68.dp,
                    onClick = onPlayAgain,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "summary_play_again_button"
                )

                TactileCartoonButton(
                    text = "العودة للرئيسية",
                    icon = Icons.Default.Home,
                    containerColor = HeroBlue,
                    shadowColor = HeroBlueDark,
                    fontSize = 21.sp,
                    height = 68.dp,
                    onClick = onBackHome,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "summary_home_button"
                )
            }
        }
    }
}

@Composable
private fun SummaryStatChip(
    label: String,
    value: String,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 15.sp,
                color = MutedSlate,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            AutoFitText(
                text = value,
                color = DeepNavy,
                maxFontSize = 32.sp,
                minFontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                textAlign = TextAlign.Center,
                tabularNums = true
            )
        }
    }
}
