package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LevelSystem
import com.example.model.PlayerProgress
import com.example.model.ScreenRoute
import com.example.ui.components.AutoFitText
import com.example.ui.components.DirectLinkExploreButton
import com.example.ui.components.TactileCartoonButton
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.BerryPurpleDark
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldShimmer
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.HeroBlueDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PlayOrange
import com.example.ui.theme.PlayOrangeDark
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDark

@Composable
fun HomeScreen(
    progress: PlayerProgress,
    dailyGoalBannerVisible: Boolean,
    onDismissDailyGoalBanner: () -> Unit,
    onClaimComebackBonus: () -> Unit,
    onStartQuickPlay: () -> Unit,
    onStartBattleMode: () -> Unit,
    onStartSpeedChallenge: () -> Unit,
    onNavigate: (ScreenRoute) -> Unit,
    onChallengeFriend: () -> Unit,
    onShareApp: () -> Unit,
    onInviteFriend: () -> Unit,
    onCopyAppLink: () -> Unit
) {
    val level = LevelSystem.levelForStars(progress.stars)
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Compact Hero Banner Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardWhite,
                shadowElevation = 5.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color.White, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFFFFFF), Color(0xFFE0F7FA))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = progress.selectedCharacter.imageRes),
                        contentDescription = progress.selectedCharacter.titleAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, SunnyYellow, CircleShape)
                            .clickable { onNavigate(ScreenRoute.Characters) }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        AutoFitText(
                            text = "بطل جدول الضرب",
                            color = HeroBlueDark,
                            maxFontSize = 24.sp,
                            minFontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SunnyYellow.copy(alpha = 0.34f),
                                modifier = Modifier.border(1.dp, SunnyYellowDark, RoundedCornerShape(50))
                            ) {
                                Text(
                                    text = "🏅 ${level.titleAr}" +
                                        if (progress.isAllCardsMaster) " 👑" else "",
                                    color = DeepNavy,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "مجاني 100%",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MintGreenDark,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }

            // Compact Daily Goal Progress Card
            val dailyCount = progress.dailyAnsweredCount.coerceAtMost(10)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_goal_card")
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎯 هدف اليوم • 10 أسئلة",
                            fontSize = 17.sp,
                            color = DeepNavy,
                            fontWeight = FontWeight.ExtraBold,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (progress.dailyGoalClaimed) MintGreenDark else Color(0xFFE1F5FE),
                            modifier = Modifier.border(
                                1.5.dp,
                                if (progress.dailyGoalClaimed) MintGreen else HeroBlue,
                                RoundedCornerShape(14.dp)
                            )
                        ) {
                            Text(
                                text = if (progress.dailyGoalClaimed) "مكتمل ×2" else "$dailyCount من 10",
                                color = if (progress.dailyGoalClaimed) Color.White else HeroBlueDark,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                lineHeight = 23.sp,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    val dailyFraction = (dailyCount / 10f).coerceIn(0f, 1f)
                    val barFillColor = if (progress.dailyGoalClaimed) MintGreen else PlayOrange
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFD6EEF8))
                            .border(1.dp, HeroBlue.copy(alpha = 0.28f), RoundedCornerShape(50))
                    ) {
                        if (dailyFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(dailyFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(50))
                                    .background(barFillColor)
                            )
                        }
                    }
                }
            }

            // Primary CTA: Play Now (centered arrow next to text)
            TactileCartoonButton(
                text = "العب الآن",
                icon = Icons.Default.PlayArrow,
                containerColor = MintGreen,
                shadowColor = MintGreenDark,
                fontSize = 25.sp,
                minFontSize = 19.sp,
                height = 60.dp,
                maxLines = 1,
                onClick = onStartQuickPlay,
                modifier = Modifier.fillMaxWidth(),
                testTag = "home_play_now_button"
            )

            // Main Action Grid (All 8 tiles unified with identical height & bottom pill badge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeFeatureTile(
                    title = "الجداول",
                    badgeText = "${progress.unlockedTablesList.size} من 12",
                    icon = Icons.Default.GridView,
                    accent = HeroBlue,
                    badgeTextColor = HeroBlueDark,
                    badgeBgColor = Color(0xFFE1F5FE),
                    onClick = { onNavigate(ScreenRoute.TablesMap) },
                    modifier = Modifier.weight(1f),
                    testTag = "home_tables_button"
                )
                HomeFeatureTile(
                    title = "وضع المعركة",
                    badgeText = "تحدّ منافساً",
                    icon = Icons.Default.Shield,
                    accent = PlayOrange,
                    badgeTextColor = PlayOrangeDark,
                    badgeBgColor = Color(0xFFFFF3E0),
                    onClick = onStartBattleMode,
                    modifier = Modifier.weight(1f),
                    testTag = "home_battle_button"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeFeatureTile(
                    title = "تحدي السرعة",
                    badgeText = "60 ثانية",
                    icon = Icons.Default.Bolt,
                    accent = Color(0xFFE53935),
                    badgeTextColor = Color(0xFFB71C1C),
                    badgeBgColor = Color(0xFFFFEBEE),
                    onClick = onStartSpeedChallenge,
                    modifier = Modifier.weight(1f),
                    testTag = "home_speed_button"
                )
                HomeFeatureTile(
                    title = "وضع التعلم",
                    badgeText = "نطق صوتي",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    accent = MintGreenDark,
                    badgeTextColor = MintGreenDark,
                    badgeBgColor = Color(0xFFE8F5E9),
                    onClick = { onNavigate(ScreenRoute.LearnMode) },
                    modifier = Modifier.weight(1f),
                    testTag = "home_learn_button"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeFeatureTile(
                    title = "عجلة الحظ",
                    badgeText = "هدية يومية",
                    icon = Icons.Default.Casino,
                    accent = BerryPurple,
                    badgeTextColor = BerryPurpleDark,
                    badgeBgColor = Color(0xFFF3E5F5),
                    onClick = { onNavigate(ScreenRoute.WheelOfFortune) },
                    modifier = Modifier.weight(1f),
                    testTag = "home_wheel_button"
                )
                HomeFeatureTile(
                    title = "لوحة الصدارة",
                    badgeText = "أفضل 10",
                    icon = Icons.Default.EmojiEvents,
                    accent = SunnyYellowDark,
                    badgeTextColor = DeepNavy,
                    badgeBgColor = Color(0xFFFFF8E1),
                    onClick = { onNavigate(ScreenRoute.Leaderboard) },
                    modifier = Modifier.weight(1f),
                    testTag = "home_leaderboard_button"
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeFeatureTile(
                    title = "بطاقات الجداول",
                    badgeText = "${progress.collectedCardsCount} من 12",
                    icon = Icons.Default.Style,
                    accent = Color(0xFF00897B),
                    badgeTextColor = Color(0xFF004D40),
                    badgeBgColor = Color(0xFFE0F2F1),
                    onClick = { onNavigate(ScreenRoute.TableCards) },
                    modifier = Modifier.weight(1f),
                    testTag = "home_cards_button"
                )
                HomeFeatureTile(
                    title = "الشخصيات",
                    badgeText = "كل 50 ⭐",
                    icon = Icons.Default.Face,
                    accent = Color(0xFFD81B60),
                    badgeTextColor = Color(0xFF880E4F),
                    badgeBgColor = Color(0xFFFCE4EC),
                    onClick = { onNavigate(ScreenRoute.Characters) },
                    modifier = Modifier.weight(1f),
                    testTag = "home_characters_button"
                )
            }

            // Challenge & Parents Report Row (fits completely above bottom edge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TactileCartoonButton(
                    text = "تحدي صديقك",
                    icon = Icons.Default.Share,
                    containerColor = PlayOrange,
                    shadowColor = PlayOrangeDark,
                    fontSize = 19.sp,
                    minFontSize = 14.sp,
                    height = 56.dp,
                    onClick = onChallengeFriend,
                    modifier = Modifier.weight(1f),
                    testTag = "home_challenge_friend_button"
                )
                TactileCartoonButton(
                    text = "تقرير الآباء",
                    icon = Icons.Default.SupervisorAccount,
                    containerColor = BerryPurple,
                    shadowColor = BerryPurpleDark,
                    fontSize = 19.sp,
                    minFontSize = 14.sp,
                    height = 56.dp,
                    onClick = { onNavigate(ScreenRoute.ParentsReport) },
                    modifier = Modifier.weight(1f),
                    testTag = "home_parents_report_button"
                )
            }

            DirectLinkExploreButton(testTag = "home_explore_ad_button")

            // Virality & Sharing Card (scrolls smoothly into view)
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CardWhite,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "📣 شارك اللعبة مع أصدقائك",
                        fontSize = 19.sp,
                        lineHeight = 25.sp,
                        color = HeroBlueDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TactileCartoonButton(
                            text = "شارك التطبيق",
                            icon = Icons.Default.Share,
                            containerColor = HeroBlue,
                            shadowColor = HeroBlueDark,
                            fontSize = 18.sp,
                            minFontSize = 14.sp,
                            height = 58.dp,
                            onClick = onShareApp,
                            modifier = Modifier.weight(1f),
                            testTag = "home_share_app_button"
                        )
                        TactileCartoonButton(
                            text = "دعوة صديق",
                            icon = Icons.Default.GroupAdd,
                            containerColor = MintGreen,
                            shadowColor = MintGreenDark,
                            fontSize = 18.sp,
                            minFontSize = 14.sp,
                            height = 58.dp,
                            onClick = onInviteFriend,
                            modifier = Modifier.weight(1f),
                            testTag = "home_invite_friend_button"
                        )
                    }
                    TactileCartoonButton(
                        text = "نسخ رابط التطبيق",
                        icon = Icons.Default.ContentCopy,
                        containerColor = SunnyYellow,
                        shadowColor = SunnyYellowDark,
                        contentColor = DeepNavy,
                        fontSize = 19.sp,
                        minFontSize = 15.sp,
                        height = 58.dp,
                        onClick = onCopyAppLink,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "home_copy_link_button"
                    )
                }
            }

            // Footer with required pages
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardWhite.copy(alpha = 0.88f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FooterLink("سياسة الخصوصية", "footer_privacy") {
                        onNavigate(ScreenRoute.PrivacyPolicy)
                    }
                    Text("•", color = MutedSlate, fontSize = 18.sp)
                    FooterLink("من نحن", "footer_about") {
                        onNavigate(ScreenRoute.AboutUs)
                    }
                    Text("•", color = MutedSlate, fontSize = 18.sp)
                    FooterLink("اتصل بنا", "footer_contact") {
                        onNavigate(ScreenRoute.ContactUs)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (progress.comebackBonusPending) {
        AlertDialog(
            onDismissRequest = onClaimComebackBonus,
            icon = {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = GoldShimmer,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "اشتقنا ليك يا بطل!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "خذ 100 نجمة هدية لتكمل رحلتك في عالم جدول الضرب!",
                    textAlign = TextAlign.Center,
                    fontSize = 19.sp,
                    lineHeight = 28.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            },
            confirmButton = {
                Button(
                    onClick = onClaimComebackBonus,
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                    modifier = Modifier.testTag("claim_comeback_button")
                ) {
                    Text(
                        text = "استلم 100 نجمة 🎁",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        )
    }

    if (dailyGoalBannerVisible) {
        AlertDialog(
            onDismissRequest = onDismissDailyGoalBanner,
            title = {
                Text(
                    text = "🎉 أنجزت هدف اليوم!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Text(
                    text = "أحسنت! أجبت على 10 أسئلة اليوم وحصلت على +50 نجمة و+50 عملة!",
                    fontSize = 19.sp,
                    lineHeight = 28.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissDailyGoalBanner,
                    colors = ButtonDefaults.buttonColors(containerColor = HeroBlue)
                ) {
                    Text("رائع!", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}

@Composable
private fun HomeFeatureTile(
    title: String,
    badgeText: String,
    icon: ImageVector,
    accent: Color,
    badgeTextColor: Color,
    badgeBgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CardWhite,
        shadowElevation = 4.dp,
        modifier = modifier
            .height(94.dp)
            .border(2.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(7.dp))
                AutoFitText(
                    text = title,
                    color = DeepNavy,
                    maxFontSize = 19.sp,
                    minFontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeBgColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            ) {
                AutoFitText(
                    text = badgeText,
                    color = badgeTextColor,
                    maxFontSize = 18.sp,
                    minFontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    tabularNums = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun FooterLink(
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = HeroBlueDark
        )
    }
}
