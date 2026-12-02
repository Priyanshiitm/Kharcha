# Kharcha — Expense Tracker (Android)

A clean, offline expense and income tracker with charts. Built with Kotlin and Jetpack Compose (Material 3).

## Features
- **Dashboard**: this month's spending, income and balance; a budget progress bar with a daily spending allowance; a category donut chart; recent transactions
- **Analytics**: daily spending bar chart (tap a bar to see its value), category breakdown with percentages, 6-month income vs expense trend, insights (daily average, top category, biggest day, change vs last month, savings rate)
- **History**: search, Expense/Income filter, entries grouped by day with daily totals
- **Add / edit / delete** from a bottom sheet: 11 expense and 4 income categories, quick date chips plus a date picker, notes
- **Settings**: monthly budget, currency (₹ $ € £ ¥), CSV export via the share sheet, sample data, delete all
- Light and dark mode, Indian number format (₹1,00,000), 100% offline, no login, no ads

## APK kaise milega (GitHub se, bina Android Studio)
1. github.com par account banao, phir **New repository** → naam `Kharcha` → **Create**.
2. **"uploading an existing file"** link par click karo aur is folder ka **saara content** (`app`, `gradle`, `.github`, `gradlew`, sab) drag & drop karo → **Commit changes**.
3. **Actions** tab kholo. "Build APK" chalega (5–10 min). Hara ✓ aane par us run par click karo.
4. Neeche **Artifacts** mein **Kharcha-APK** download karo. Zip ke andar `Kharcha.apk` hai. Ise phone par kholo aur "Install unknown apps" ki permission do.

> Agar `.github` folder upload nahi hua (Actions tab khali hai): **Add file → Create new file** karo, naam `.github/workflows/build-apk.yml` likho, aur is project ki usi file ka content paste karke commit karo.

## Android Studio se
File → Open → ye folder → Gradle sync → ▶ Run.

## Play Store par bechne se pehle
- Apni **release signing key** banao (Build → Generate Signed Bundle) aur `app/build.gradle.kts` mein debug signing hata do.
- `applicationId` ko apne unique naam par badlo (jaise `com.yourname.kharcha`).
- Google Play Developer account ($25, one-time), privacy policy URL, screenshots aur app icon.
