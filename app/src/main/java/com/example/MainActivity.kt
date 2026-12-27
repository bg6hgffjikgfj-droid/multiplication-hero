package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppShareConfig
import com.example.model.GameMode
import com.example.model.LevelSystem
import com.example.model.ScreenRoute
import com.example.ui.components.SkyCloudsStarsBackground
import com.example.ui.components.TopHeroHud
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.CharactersScreen
import com.example.ui.screens.ContactUsScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LearnModeScreen
import com.example.ui.screens.ParentsReportScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.TableCardsScreen
import com.example.ui.screens.TablesMapScreen
import com.example.ui.screens.WheelOfFortuneScreen
import com.example.ui.theme.MathHeroTheme
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MathHeroTheme {
                MathHeroApp()
            }
        }
    }
}

@Composable
fun MathHeroApp(
    viewModel: GameViewModel = viewModel()
) {
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val currentRoute by viewModel.currentRoute.collectAsStateWithLifecycle()
    val activeRound by viewModel.activeRound.collectAsStateWithLifecycle()
    val dailyGoalBannerVisible by viewModel.dailyGoalBannerVisible.collectAsStateWithLifecycle()
    val selectedLearningTable by viewModel.selectedLearningTable.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val shareTextWithChooser: (String, String, String) -> Unit = { title, text, toastMsg ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(title, text))

        coroutineScope.launch {
            snackbarHostState.showSnackbar(toastMsg)
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            type = "text/plain"
        }
        val shareChooser = Intent.createChooser(sendIntent, title)
        runCatching { context.startActivity(shareChooser) }
    }

    val shareChallenge: () -> Unit = {
        val masteredTable = (1..12).lastOrNull { progress.tableStats[it]?.cardUnlocked == true }
            ?: progress.unlockedTablesList.lastOrNull()
            ?: 2
        val text = AppShareConfig.buildChallengeMessage(progress.stars, masteredTable)
        shareTextWithChooser("تحدي صديقك", text, "تم نسخ رسالة التحدي! شاركها مع أصدقائك!")
    }

    val shareApp: () -> Unit = {
        shareTextWithChooser(
            "مشاركة بطل جدول الضرب",
            AppShareConfig.buildAppShareMessage(),
            "تم تجهيز رسالة مشاركة التطبيق!"
        )
    }

    val inviteFriend: () -> Unit = {
        shareTextWithChooser(
            "دعوة صديق",
            AppShareConfig.buildInviteFriendMessage(),
            "تم نسخ دعوة الصديق!"
        )
    }

    val copyAppLink: () -> Unit = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(
            ClipData.newPlainText("رابط بطل جدول الضرب", AppShareConfig.getCopyableLinkOrMessage())
        )
        coroutineScope.launch {
            val msg = if (AppShareConfig.APP_LINK.isNotBlank()) {
                "تم نسخ رابط التطبيق بنجاح!"
            } else {
                "تم نسخ رسالة التطبيق! يمكنك إضافة الرابط الرسمي لاحقاً في AppShareConfig."
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    SkyCloudsStarsBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
            ) {
                TopHeroHud(
                    character = progress.selectedCharacter,
                    stars = progress.stars,
                    coins = progress.coins,
                    hearts = if (currentRoute == ScreenRoute.GamePlay) activeRound?.hearts else null,
                    soundEnabled = progress.soundEnabled,
                    showBackButton = currentRoute != ScreenRoute.Home,
                    onBackClick = { viewModel.navigateBack() },
                    onCharacterClick = { viewModel.navigateTo(ScreenRoute.Characters) },
                    onSoundToggle = { viewModel.toggleSound() }
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                ) {
                    AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "screen_nav"
                    ) { route ->
                        when (route) {
                            ScreenRoute.Home -> HomeScreen(
                                progress = progress,
                                dailyGoalBannerVisible = dailyGoalBannerVisible,
                                onDismissDailyGoalBanner = { viewModel.dismissDailyGoalBanner() },
                                onClaimComebackBonus = { viewModel.claimComebackBonus() },
                                onStartQuickPlay = { viewModel.startRound(null, GameMode.MIXED) },
                                onStartBattleMode = { viewModel.startRound(null, GameMode.BATTLE) },
                                onStartSpeedChallenge = { viewModel.startRound(null, GameMode.SPEED_CHALLENGE) },
                                onNavigate = { viewModel.navigateTo(it) },
                                onChallengeFriend = shareChallenge,
                                onShareApp = shareApp,
                                onInviteFriend = inviteFriend,
                                onCopyAppLink = copyAppLink
                            )

                            ScreenRoute.TablesMap -> TablesMapScreen(
                                progress = progress,
                                onStartTable = { table, mode -> viewModel.startRound(table, mode) },
                                onUnlockWithCoins = { table -> viewModel.unlockTableWithCoins(table) },
                                onNavigate = { viewModel.navigateTo(it) },
                                onBack = { viewModel.navigateBack() }
                            )

                            ScreenRoute.GamePlay -> GamePlayScreen(
                                roundState = activeRound,
                                totalAnswered = progress.totalAnswered,
                                onAnswerSelected = { viewModel.submitAnswer(it) },
                                onShareResult = { round ->
                                    val level = LevelSystem.levelForStars(progress.stars)
                                    val msg = AppShareConfig.buildResultShareMessage(
                                        starsEarned = round.scoreStars,
                                        correctCount = round.correctCount,
                                        totalStars = progress.stars,
                                        levelTitle = level.titleAr,
                                        tableNumber = round.tableNumber
                                    )
                                    shareTextWithChooser("مشاركة النتيجة", msg, "تم نسخ نتيجتك الرائعة!")
                                },
                                onPlayAgain = {
                                    val r = activeRound
                                    if (r != null) {
                                        viewModel.startRound(r.tableNumber, r.mode)
                                    } else {
                                        viewModel.startRound(null, GameMode.MIXED)
                                    }
                                },
                                onBackHome = { viewModel.navigateHome() }
                            )

                            ScreenRoute.LearnMode -> LearnModeScreen(
                                selectedTable = selectedLearningTable,
                                onSelectTable = { viewModel.selectLearningTable(it) },
                                onSpeakEquation = { a, b -> viewModel.speakMultiplication(a, b) },
                                onBack = { viewModel.navigateBack() }
                            )

                            ScreenRoute.WheelOfFortune -> WheelOfFortuneScreen(
                                progress = progress,
                                todayEpochDay = viewModel.currentEpochDay(),
                                onSpinComplete = { slice -> viewModel.spinWheelAndGrantReward(slice) },
                                onBack = { viewModel.navigateBack() }
                            )

                            ScreenRoute.Leaderboard -> LeaderboardScreen(
                                progress = progress,
                                onChallengeFriend = shareChallenge,
                                onBack = { viewModel.navigateBack() }
                            )

                            ScreenRoute.Characters -> CharactersScreen(
                                progress = progress,
                                onSelectCharacter = { viewModel.selectCharacter(it) },
                                onBack = { viewModel.navigateBack() }
                            )

                            ScreenRoute.TableCards -> TableCardsScreen(
                                progress = progress,
                                onBack = { viewModel.navigateBack() }
                            )

                            ScreenRoute.ParentsReport -> ParentsReportScreen(
                                progress = progress,
                                onPracticeTable = { table -> viewModel.startRound(table, GameMode.MIXED) },
                                onBack = { viewModel.navigateBack() }
                            )

                            ScreenRoute.PrivacyPolicy -> PrivacyPolicyScreen(
                                onBack = { viewModel.navigateBack() }
                            )

                            ScreenRoute.AboutUs -> AboutUsScreen(
                                onBack = { viewModel.navigateBack() }
                            )

                            ScreenRoute.ContactUs -> ContactUsScreen(
                                onBack = { viewModel.navigateBack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
