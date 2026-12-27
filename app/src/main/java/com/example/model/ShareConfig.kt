package com.example.model

/**
 * =====================================================================
 * مكان إدخال رابط التطبيق الرسمي لاحقاً عند النشر
 * =====================================================================
 * ضع رابط تطبيقك الحقيقي (مثلاً رابط Google Play أو رابط صفحة الويب PWA)
 * داخل APP_LINK. اتركه فارغاً الآن لعدم وضع أي رابط وهمي.
 */
object AppShareConfig {
    // PASTE YOUR REAL APP LINK HERE - هنا ضع رابط التطبيق الحقيقي لاحقاً
    const val APP_LINK: String = ""

    fun buildAppShareMessage(): String {
        val base = "🌟 جرب لعبة «بطل جدول الضرب - تحدي الأبطال»! لعبة عربية كرتونية مجانية وممتعة تساعد الأطفال على حفظ جدول الضرب بـ ٤ طرق لعب وتحديات مثيرة!"
        return if (APP_LINK.isNotBlank()) "$base\n$APP_LINK" else base
    }

    fun buildInviteFriendMessage(): String {
        val base = "🎮 أدعوك للعب معي في «بطل جدول الضرب - تحدي الأبطال»! هيا نتنافس في حفظ الجداول وجمع النجوم!"
        return if (APP_LINK.isNotBlank()) "$base\n$APP_LINK" else base
    }

    fun buildChallengeMessage(stars: Int, masteredTable: Int): String {
        val base = "أنا جبت $stars نجمة في بطل جدول الضرب، وحفظت جدول $masteredTable، هل تقدر تهزمني؟"
        return if (APP_LINK.isNotBlank()) "$base\n$APP_LINK" else base
    }

    fun buildResultShareMessage(
        starsEarned: Int,
        correctCount: Int,
        totalStars: Int,
        levelTitle: String,
        tableNumber: Int?
    ): String {
        val tablePart = if (tableNumber != null) "في جدول $tableNumber " else ""
        val base = "🏆 حققت نتيجة رائعة ${tablePart}في «بطل جدول الضرب»! أجبت على $correctCount أسئلة صحيحة وكسبت +$starsEarned نجمة (مجموعي $totalStars نجمة - $levelTitle)!"
        return if (APP_LINK.isNotBlank()) "$base\n$APP_LINK" else base
    }

    fun getCopyableLinkOrMessage(): String {
        return if (APP_LINK.isNotBlank()) APP_LINK else buildAppShareMessage()
    }
}
