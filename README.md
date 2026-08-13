# 🛒 Market Budget Helper (ဈေးဝယ်မှတ်တမ်း)

**Market Budget Helper** is a modern, offline-first Android application built with Kotlin and Jetpack Compose. Designed specifically for daily grocery and market shopping in Myanmar, it helps users plan market trips, set shopping budgets, auto-fill item prices from past history, and track real-time expenses in Myanmar Kyat (MMK).

---

## 🌟 Key Features

- **⚡ Active Market Shopping Mode**:
  - Live budget gauge displaying spent vs. remaining budget with visual color indicators.
  - Near-limit (85%) and Over-budget (100%) real-time alerts.
  - Quick item check-off and purchase logging.

- **🏷️ Flexible Item & Category Purchases**:
  - **Itemized Purchases**: Search or enter specific items (e.g. Tomatoes, Chicken).
  - **Category Lump-Sum Purchases**: Leave the product name empty to record a lump-sum expense directly under a category (e.g., Vegetables / ဟင်းသီးဟင်းရွက်).
  - **Auto-Price Fill**: Tap previously purchased items to auto-populate prices based on historical data.

- **📏 Optional & Customizable Product Units**:
  - Supports standard Burmese units (*ပိဿာ*, *ကျပ်သား*, *ခု*, *ထုပ်*, *ဗူး*, etc.).
  - Default **No Unit / None (`မလိုပါ`)** mode for items that don't require measurement units.

- **🌐 Dual-Language Support (Bilingual)**:
  - Full support for **Myanmar (Burmese)** and **English** with seamless in-app language switching.

- **📊 Expense Analytics & History**:
  - Detailed market trip history logs.
  - Category-wise spending breakdown charts.
  - Item library management with category and price overrides.

- **🎨 Modern Design & Splash Experience**:
  - Animated app opening splash screen with logo badge.
  - Material Design 3 theme with dynamic color system and edge-to-edge support.
  - Smooth page navigation with non-intrusive top linear progress loading indicator.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose & Material Design 3
- **Architecture**: MVVM (Model-View-ViewModel) + Clean Architecture principles
- **Local Database**: Room DB (SQLite) with KSP
- **Async & Reactive**: Kotlin Coroutines & StateFlow
- **Navigation**: Jetpack Navigation Compose

---

## 📱 Getting Started

1. Clone or download the source code into your Android Studio workspace.
2. Ensure you have Android Studio Ladybug (or newer) with JDK 17 installed.
3. Sync the Gradle project dependencies.
4. Run the app on an Android Device or Emulator (Android 8.0+ / API 26+).

---

## 🔒 Privacy & Offline First

All shopping data, budgets, and price histories are stored **100% locally on your device** using Room SQLite database. No personal data or transaction history is transmitted to external servers.
