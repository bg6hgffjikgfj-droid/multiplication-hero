package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TactileCartoonButton
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.HeroBlue
import com.example.ui.theme.HeroBlueDark
import com.example.ui.theme.MutedSlate

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    InfoPageTemplate(
        title = "سياسة الخصوصية",
        paragraphs = listOf(
            "نحن نحترم خصوصية جميع مستخدمينا، وخاصة الأطفال وأولياء الأمور.",
            "يتم حفظ تقدم اللعب والنجوم والعملات والإنجازات محلياً على جهاز المستخدم فقط باستخدام ملفات التخزين المحلية لحفظ بيانات اللعبة.",
            "لا يطلب التطبيق أي معلومات شخصية غير ضرورية أو بيانات حساسة للعب.",
            "التطبيق مجاني 100% وخالٍ تماماً من الإعلانات أو عمليات الشراء.",
            "هذا التطبيق مخصص للتعلم والترفيه الآمن للأطفال لمساعدتهم على إتقان جدول الضرب بمرح."
        ),
        onBack = onBack,
        testTag = "privacy_policy_page"
    )
}

@Composable
fun AboutUsScreen(onBack: () -> Unit) {
    InfoPageTemplate(
        title = "من نحن",
        paragraphs = listOf(
            "«بطل جدول الضرب - تحدي الأبطال» لعبة تعليمية تفاعلية تهدف إلى مساعدة الأطفال على تعلم جداول الضرب بطريقة ممتعة ومسلية، من خلال التحديات والألعاب والمكافآت.",
            "تم تصميم اللعبة لتجمع بين المتعة البصرية والتدريب الذكي من جدول ١ إلى جدول ١٢، مع نطق صوتي عربي وتقارير متابعة للآباء."
        ),
        onBack = onBack,
        testTag = "about_us_page"
    )
}

@Composable
fun ContactUsScreen(onBack: () -> Unit) {
    InfoPageTemplate(
        title = "اتصل بنا",
        paragraphs = listOf(
            "نسعد دائماً بآرائكم واقتراحاتكم لتطوير لعبة «بطل جدول الضرب - تحدي الأبطال» وجعلها أفضل للأطفال.",
            "يستطيع المستخدم إرسال ملاحظاته واقتراحاته من خلال وسائل التواصل أو صفحة التطبيق التي يحددها صاحب التطبيق مستقبلاً."
        ),
        onBack = onBack,
        testTag = "contact_us_page"
    )
}

@Composable
private fun InfoPageTemplate(
    title: String,
    paragraphs: List<String>,
    onBack: () -> Unit,
    testTag: String
) {
    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag(testTag),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CardWhite,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 28.sp,
                        lineHeight = 36.sp,
                        color = HeroBlueDark,
                        fontWeight = FontWeight.ExtraBold
                    )
                    paragraphs.forEach { text ->
                        Text(
                            text = text,
                            fontSize = 20.sp,
                            color = DeepNavy,
                            lineHeight = 32.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            TactileCartoonButton(
                text = "العودة",
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                containerColor = HeroBlue,
                shadowColor = HeroBlueDark,
                fontSize = 22.sp,
                height = 66.dp,
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                testTag = "info_back_button"
            )
        }
    }
}
