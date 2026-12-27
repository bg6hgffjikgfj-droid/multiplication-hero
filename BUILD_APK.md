# دليل تشغيل واختبار المشروع وبناء APK ومشاركته

## 1. مكان وضع رابط التطبيق الحقيقي للمشاركة
- **نسخة الأندرويد:** افتح `app/src/main/java/com/example/model/ShareConfig.kt` وضع الرابط داخل `APP_LINK`.
- **نسخة الويب / PWA:** افتح `pwa/index.html` وضع الرابط داخل `APP_SHARE_LINK`.

---

## 2. تشغيل نسخة الويب / PWA ونشرها على GitHub Pages
1. جميع الملفات في مجلد `pwa/` (`index.html`, `manifest.json`, `service-worker.js`, `icons/`) تستخدم مسارات نسبية (`./`) متوافقة مع GitHub Pages وأي استضافة ساكنة.
2. بعد رفع المشروع إلى GitHub، فعّل **Settings → Pages → GitHub Actions** ليتم النشر تلقائياً عبر `.github/workflows/deploy-pages.yml`.
3. افتح الرابط على هاتف Android في Chrome، واضغط على **"تثبيت التطبيق"** أو **"إضافة إلى الشاشة الرئيسية"**.

---

## 3. استخراج ملف APK ومشاركته
### عبر GitHub Actions (تلقائياً):
1. ارفع المشروع إلى مستودع GitHub.
2. افتح تبويب **Actions** وشغّل **Build Android APK**.
3. نزّل ملف APK من **Artifacts** (`math-hero-debug-apk`).
4. (اختياري لنسخة Release موقّعة): أضف الأسرار في **GitHub Repository Secrets** دون وضعها في الكود:
   - `RELEASE_KEYSTORE_BASE64`
   - `STORE_PASSWORD`
   - `KEY_PASSWORD`

### محلياً عبر Gradle:
```bash
gradle assembleDebug
```
يُحفظ ملف APK الجاهز للتثبيت والمشاركة في:
`app/build/outputs/apk/debug/app-debug.apk`
