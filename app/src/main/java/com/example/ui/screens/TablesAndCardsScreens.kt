package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.HeroCharacter
import com.example.model.LevelSystem
import com.example.model.PlayerProgress
import com.example.model.ScreenRoute
import com.example.ui.components.AutoFitText
import com.example.ui.components.TactileCartoonButton
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GoldCardBg
import com.example.ui.theme.GoldShimmer
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.HeroBlueDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PlayOrange
import com.example.ui.theme.SunnyYellow

@Composable
fun TablesMapScreen(
    progress: PlayerProgress,
    onStartTable: (Int, GameMode) -> Unit,
    onUnlockWithCoins: (Int) -> Unit,
    onNavigate: (ScreenRoute) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val availableModes = listOf(
        GameMode.MIXED,
        GameMode.MULTIPLE_CHOICE,
        GameMode.BALLOON_POP,
        GameMode.CAR_RACE,
        GameMode.BUILD_TOWER
    )
    var selectedMode by remember { mutableStateOf(GameMode.MIXED) }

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
                text = "اختر طريقة اللعب والجدول",
                fontSize = 26.sp,
                lineHeight = 32.sp,
                color = HeroBlueDark,
                fontWeight = FontWeight.ExtraBold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableModes.forEach { mode ->
                    val isSelected = selectedMode == mode
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedMode = mode },
                        label = {
                            Text(
                                text = mode.titleAr,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PlayOrange,
                            selectedLabelColor = Color.White,
                            containerColor = CardWhite,
                            labelColor = DeepNavy
                        ),
                        modifier = Modifier.testTag("mode_chip_${mode.name}")
                    )
                }
            }

            Text(
                text = selectedMode.descriptionAr,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MutedSlate
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items((1..12).toList()) { table ->
                    val unlocked = progress.isTableUnlocked(table)
                    val requiredStars = LevelSystem.requiredStarsForTable(table)
                    val stats = progress.tableStats[table]
                    val cardEarned = stats?.cardUnlocked == true

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (unlocked) CardWhite else Color(0xFFECEFF1),
                        shadowElevation = if (unlocked) 5.dp else 1.dp,
                        modifier = Modifier
                            .height(164.dp)
                            .border(
                                2.5.dp,
                                if (cardEarned) GoldShimmer else if (unlocked) HeroBlue.copy(alpha = 0.45f) else Color.LightGray,
                                RoundedCornerShape(22.dp)
                            )
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(enabled = unlocked) {
                                onStartTable(table, selectedMode)
                            }
                            .testTag("table_card_$table")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "جدول",
                                    fontSize = 16.sp,
                                    color = DeepNavy.copy(alpha = 0.72f),
                                    fontWeight = FontWeight.ExtraBold
                                )
                                if (cardEarned) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "بطاقة مفتوحة",
                                        tint = GoldShimmer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "مقفل",
                                        tint = MutedSlate,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Text(
                                text = table.toString(),
                                fontSize = 48.sp,
                                lineHeight = 52.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (unlocked) HeroBlueDark else MutedSlate,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )

                            if (unlocked) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MintGreen
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "العب",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            } else {
                                if (progress.coins >= 40) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = PlayOrange,
                                        modifier = Modifier.clickable { onUnlockWithCoins(table) }
                                    ) {
                                        Text(
                                            text = "افتح 40🪙",
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = TextStyle(fontFeatureSettings = "tnum"),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "$requiredStars ⭐",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = DeepNavy.copy(alpha = 0.72f),
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                            }
                        }
                    }
                }

                // Footer
                item(span = { GridItemSpan(3) }) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CardWhite.copy(alpha = 0.88f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سياسة الخصوصية",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = HeroBlueDark,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onNavigate(ScreenRoute.PrivacyPolicy) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            )
                            Text("•", color = MutedSlate, fontSize = 18.sp)
                            Text(
                                text = "من نحن",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = HeroBlueDark,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onNavigate(ScreenRoute.AboutUs) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            )
                            Text("•", color = MutedSlate, fontSize = 18.sp)
                            Text(
                                text = "اتصل بنا",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = HeroBlueDark,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onNavigate(ScreenRoute.ContactUs) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TableCardsScreen(
    progress: PlayerProgress,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (progress.isAllCardsMaster) GoldCardBg else CardWhite,
                shadowElevation = 5.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        2.dp,
                        if (progress.isAllCardsMaster) GoldShimmer else Color.White,
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = if (progress.isAllCardsMaster) GoldShimmer else HeroBlue,
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (progress.isAllCardsMaster) {
                                "👑 لقب: بطل كل الجداول!"
                            } else {
                                "بطاقات الجداول (${progress.collectedCardsCount} من 12)"
                            },
                            fontSize = 23.sp,
                            lineHeight = 30.sp,
                            color = DeepNavy,
                            fontWeight = FontWeight.ExtraBold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Text(
                            text = "أكمل كل جدول من 1 إلى 12 لفتح بطاقته!",
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            color = MutedSlate,
                            fontWeight = FontWeight.Bold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items((1..12).toList()) { table ->
                    val unlocked = progress.tableStats[table]?.cardUnlocked == true
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (unlocked) GoldCardBg else Color(0xFFECEFF1),
                        shadowElevation = if (unlocked) 5.dp else 1.dp,
                        modifier = Modifier
                            .height(156.dp)
                            .border(
                                2.dp,
                                if (unlocked) GoldShimmer else Color.LightGray,
                                RoundedCornerShape(20.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (unlocked) "🃏" else "🔒",
                                fontSize = 28.sp
                            )
                            Text(
                                text = "$table",
                                fontWeight = FontWeight.ExtraBold,
                                color = if (unlocked) DeepNavy else MutedSlate,
                                fontSize = 36.sp,
                                lineHeight = 40.sp,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                            Text(
                                text = if (unlocked) "مكتملة ✓" else "بطاقة $table",
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (unlocked) MintGreenDark else MutedSlate,
                                textAlign = TextAlign.Center,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CharactersScreen(
    progress: PlayerProgress,
    onSelectCharacter: (HeroCharacter) -> Unit,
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
                text = "الشخصيات الكرتونية",
                fontSize = 28.sp,
                lineHeight = 34.sp,
                color = HeroBlueDark,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "كل 50 نجمة تفتح شخصية جديدة!",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MutedSlate,
                style = TextStyle(fontFeatureSettings = "tnum")
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(HeroCharacter.entries) { character ->
                    val unlocked = progress.isCharacterUnlocked(character)
                    val isSelected = progress.selectedCharacterId == character.id

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CardWhite,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                2.5.dp,
                                if (isSelected) MintGreen else if (unlocked) SunnyYellow else Color.LightGray,
                                RoundedCornerShape(22.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = character.imageRes),
                                contentDescription = character.titleAr,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(CircleShape)
                                    .alpha(if (unlocked) 1f else 0.45f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                AutoFitText(
                                    text = character.titleAr,
                                    color = DeepNavy,
                                    maxFontSize = 22.sp,
                                    minFontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (character.unlockStars == 0) {
                                        "متاحة من البداية"
                                    } else {
                                        "تفتح عند ${character.unlockStars} ⭐"
                                    },
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (unlocked) MintGreenDark else MutedSlate,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            if (isSelected) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MintGreen
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "مُختار",
                                            color = Color.White,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            } else if (unlocked) {
                                TactileCartoonButton(
                                    text = "اختيار",
                                    onClick = { onSelectCharacter(character) },
                                    containerColor = HeroBlue,
                                    shadowColor = HeroBlueDark,
                                    height = 56.dp,
                                    fontSize = 19.sp,
                                    minFontSize = 15.sp,
                                    modifier = Modifier.width(114.dp),
                                    testTag = "select_char_${character.id}"
                                )
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFECEFF1)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "مقفل",
                                            tint = MutedSlate,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${character.unlockStars}⭐",
                                            color = DeepNavy,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            style = TextStyle(fontFeatureSettings = "tnum")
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
}
