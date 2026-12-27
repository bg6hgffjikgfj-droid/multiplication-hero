package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ArabicSpeechAndSound
import com.example.game.QuestionGenerator
import com.example.model.PlayerProgress
import com.example.model.WheelReward
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.DirectLinkExploreButton
import com.example.ui.components.TactileCartoonButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleDark
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldCardBg
import com.example.ui.theme.GoldShimmer
import com.example.ui.theme.HeartRed
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.HeroBlueDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PlayOrange
import com.example.ui.theme.PlayOrangeDark
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDark
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun LearnModeScreen(
    selectedTable: Int,
    onSelectTable: (Int) -> Unit,
    onSpeakEquation: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 14.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "وضع التعلم بدون وقت",
                fontSize = 28.sp,
                lineHeight = 34.sp,
                color = HeroBlueDark,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "اضغط على أي عملية لسماع نطقها!",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MutedSlate
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (1..12).forEach { table ->
                    FilterChip(
                        selected = selectedTable == table,
                        onClick = { onSelectTable(table) },
                        label = {
                            Text(
                                text = "جدول $table",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MintGreen,
                            selectedLabelColor = Color.White,
                            containerColor = CardWhite,
                            labelColor = DeepNavy
                        ),
                        modifier = Modifier.testTag("learn_table_chip_$table")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items((1..12).toList()) { multiplier ->
                    val product = selectedTable * multiplier
                    val spokenPhrase = ArabicSpeechAndSound.arabicMultiplicationPhrase(selectedTable, multiplier)

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CardWhite,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSpeakEquation(selectedTable, multiplier) }
                            .testTag("learn_row_${selectedTable}_$multiplier")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = "$selectedTable × $multiplier = $product",
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = HeroBlueDark,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }

                            Text(
                                text = spokenPhrase,
                                fontSize = 17.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.Bold,
                                color = MutedSlate,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp),
                                textAlign = TextAlign.End
                            )

                            Surface(
                                shape = CircleShape,
                                color = SunnyYellow.copy(alpha = 0.35f),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "استمع",
                                        tint = PlayOrangeDark,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WheelOfFortuneScreen(
    progress: PlayerProgress,
    todayEpochDay: Long,
    onSpinComplete: (Int) -> WheelReward,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val canSpinToday = progress.lastWheelSpinEpochDay != todayEpochDay
    var isSpinning by remember { mutableStateOf(false) }
    var targetAngle by remember { mutableFloatStateOf(0f) }
    var pendingSlice by remember { mutableStateOf<Int?>(null) }
    var earnedReward by remember { mutableStateOf<WheelReward?>(null) }
    var confettiPulse by remember { mutableStateOf(0) }

    val animatedRotation by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
        label = "wheel_spin"
    )

    val sliceLabels = listOf(
        "25 ⭐",
        "❤️ قلب",
        "50 ⭐",
        "30 🪙",
        "شخصية 🎭",
        "100 ⭐",
        "20⭐+🪙",
        "40 ⭐"
    )
    val sliceColors = listOf(
        PlayOrange, HeroBlue, MintGreen, BerryPurple,
        SunnyYellowDark, Color(0xFFE91E63), Color(0xFF00897B), Color(0xFF3949AB)
    )

    LaunchedEffect(pendingSlice) {
        val slice = pendingSlice ?: return@LaunchedEffect
        delay(3050L)
        earnedReward = onSpinComplete(slice)
        confettiPulse++
        isSpinning = false
        pendingSlice = null
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "🎡 عجلة الحظ اليومية",
                fontSize = 28.sp,
                lineHeight = 34.sp,
                color = HeroBlueDark,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (canSpinToday) {
                    "لف العجلة اليوم لتربح نجوماً أو هدية!"
                } else {
                    "حصلت على هديتك اليوم! عد غداً!"
                },
                fontSize = 18.sp,
                lineHeight = 25.sp,
                fontWeight = FontWeight.Bold,
                color = MutedSlate,
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier.size(285.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val diameter = size.minDimension - 28f
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f + 10f)
                    val sweep = 360f / 8f

                    rotate(degrees = animatedRotation, pivot = Offset(size.width / 2f, size.height / 2f + 10f)) {
                        for (i in 0 until 8) {
                            drawArc(
                                color = sliceColors[i],
                                startAngle = -90f + i * sweep,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = topLeft,
                                size = Size(diameter, diameter)
                            )
                        }
                        drawCircle(
                            color = Color.White,
                            radius = diameter / 2f,
                            center = Offset(size.width / 2f, size.height / 2f + 10f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 10f)
                        )
                    }

                    drawCircle(
                        color = SunnyYellow,
                        radius = 30f,
                        center = Offset(size.width / 2f, size.height / 2f + 10f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 18f,
                        center = Offset(size.width / 2f, size.height / 2f + 10f)
                    )

                    val pointer = Path().apply {
                        moveTo(size.width / 2f, 34f)
                        lineTo(size.width / 2f - 18f, 2f)
                        lineTo(size.width / 2f + 18f, 2f)
                        close()
                    }
                    drawPath(pointer, HeartRed)
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "الجوائز: " + sliceLabels.joinToString(" • "),
                    fontSize = 17.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepNavy,
                    textAlign = TextAlign.Center,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                    modifier = Modifier.padding(14.dp)
                )
            }

            if (earnedReward != null) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = GoldCardBg,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, GoldShimmer, RoundedCornerShape(22.dp))
                        .testTag("wheel_reward_banner")
                ) {
                    Text(
                        text = "🎁 مبروك! ربحت: ${earnedReward!!.labelAr}",
                        fontSize = 23.sp,
                        lineHeight = 30.sp,
                        color = DeepNavy,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            TactileCartoonButton(
                text = when {
                    isSpinning -> "جاري الدوران..."
                    canSpinToday -> "لف العجلة الآن!"
                    else -> "تم الاستخدام اليوم ✓"
                },
                icon = Icons.Default.Casino,
                containerColor = PlayOrange,
                shadowColor = PlayOrangeDark,
                fontSize = 23.sp,
                height = 70.dp,
                enabled = canSpinToday && !isSpinning,
                onClick = {
                    val chosen = Random.nextInt(8)
                    isSpinning = true
                    earnedReward = null
                    pendingSlice = chosen
                    val sliceCenterAngle = chosen * 45f + 22.5f
                    targetAngle += (360f * 5) + (360f - sliceCenterAngle)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "spin_wheel_button"
            )
        }

        if (confettiPulse > 0) {
            ConfettiBurstOverlay(pulseId = confettiPulse)
        }
    }
}

@Composable
fun LeaderboardScreen(
    progress: PlayerProgress,
    onChallengeFriend: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val (entries, message) = remember(progress.stars) {
        QuestionGenerator.buildLeaderboard(progress.stars)
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 14.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GoldCardBg,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, GoldShimmer, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = GoldShimmer,
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "لوحة الصدارة - أفضل 10",
                            fontSize = 23.sp,
                            lineHeight = 29.sp,
                            color = DeepNavy,
                            fontWeight = FontWeight.ExtraBold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Text(
                            text = message,
                            fontSize = 17.sp,
                            color = PlayOrangeDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries) { entry ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (entry.isPlayer) Color(0xFFE0F7FA) else CardWhite,
                        shadowElevation = if (entry.isPlayer) 6.dp else 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                if (entry.isPlayer) 2.5.dp else 1.dp,
                                if (entry.isPlayer) HeroBlue else Color.White,
                                RoundedCornerShape(20.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = when (entry.rank) {
                                        1 -> GoldShimmer
                                        2 -> Color(0xFFB0BEC5)
                                        3 -> Color(0xFFFFAB91)
                                        else -> Color(0xFFE3F2FD)
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = entry.rank.toString(),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DeepNavy,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = entry.nameAr,
                                    fontSize = 20.sp,
                                    color = DeepNavy,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = SunnyYellowDark,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "${entry.stars}",
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepNavy,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }
                }
            }

            TactileCartoonButton(
                text = "تحدي صديقك الآن!",
                icon = Icons.Default.Share,
                containerColor = PlayOrange,
                shadowColor = PlayOrangeDark,
                fontSize = 21.sp,
                height = 68.dp,
                onClick = onChallengeFriend,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                testTag = "leaderboard_challenge_button"
            )
        }
    }
}

@Composable
fun ParentsReportScreen(
    progress: PlayerProgress,
    onPracticeTable: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val minutesPlayed = (progress.totalPlaySeconds / 60L).coerceAtLeast(
        if (progress.totalAnswered > 0) 1L else 0L
    )

    val attemptedTables = (1..12).mapNotNull { t ->
        val s = progress.tableStats[t]
        if (s != null && s.attempts > 0) t to s else null
    }

    val masteredTable = attemptedTables
        .filter { (_, s) -> s.accuracyPercent >= 80 }
        .maxByOrNull { (_, s) -> s.correct }?.first

    val needsHelpTable = attemptedTables
        .filter { (_, s) -> s.accuracyPercent < 75 }
        .minByOrNull { (_, s) -> s.accuracyPercent }?.first

    val summarySentence = buildString {
        append("ابنك لعب $minutesPlayed دقيقة")
        if (masteredTable != null) {
            append("، أتقن جدول $masteredTable")
        }
        if (needsHelpTable != null) {
            append("، ويحتاج مساعدة في جدول $needsHelpTable.")
        } else if (attemptedTables.isEmpty()) {
            append(". ابدأ أول جولة ليظهر التحليل!")
        } else {
            append("، وأداؤه ممتاز!")
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .padding(horizontal = 14.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardWhite,
                shadowElevation = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📊 تقرير الآباء",
                        fontSize = 25.sp,
                        lineHeight = 32.sp,
                        color = BerryPurpleDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = summarySentence,
                        fontSize = 18.sp,
                        lineHeight = 26.sp,
                        color = DeepNavy,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ParentStatBox("الأسئلة", "${progress.totalAnswered}", Color(0xFFE3F2FD), Modifier.weight(1f))
                        ParentStatBox("أفضل سرعة", "${progress.speedBestScore}", Color(0xFFFFF3E0), Modifier.weight(1f))
                        ParentStatBox("الانتصارات", "${progress.battleWins}", Color(0xFFE8F5E9), Modifier.weight(1f))
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items((1..12).toList()) { table ->
                    val stats = progress.tableStats[table]
                    val attempts = stats?.attempts ?: 0
                    val accuracy = stats?.accuracyPercent ?: 0

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CardWhite,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "جدول $table",
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepNavy,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                    Text(
                                        text = if (attempts == 0) "لم يُلعب" else "$accuracy٪ ($attempts)",
                                        fontSize = 18.sp,
                                        color = if (accuracy >= 80) MintGreenDark else DeepNavy,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { if (attempts == 0) 0f else accuracy / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(11.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = when {
                                        attempts == 0 -> Color.LightGray
                                        accuracy >= 80 -> MintGreen
                                        accuracy >= 50 -> PlayOrange
                                        else -> HeartRed
                                    },
                                    trackColor = Color(0xFFECEFF1),
                                    strokeCap = StrokeCap.Round
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = HeroBlue,
                                modifier = Modifier.clickable { onPracticeTable(table) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "تدريب",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "تدريب",
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    DirectLinkExploreButton(testTag = "parents_explore_ad_button")
                }

                item {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun ParentStatBox(
    label: String,
    value: String,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                color = MutedSlate,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = value,
                fontSize = 25.sp,
                lineHeight = 30.sp,
                color = DeepNavy,
                fontWeight = FontWeight.ExtraBold,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}
