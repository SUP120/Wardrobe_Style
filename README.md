# 👗 FitScan — AI-Powered Wardrobe Style App

<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" alt="FitScan Icon" width="120"/>
</p>

<p align="center">
  <b>Stop wondering "what to wear." Let AI decide — from clothes you already own.</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white"/>
  <img src="https://img.shields.io/badge/AI-Gemini%20Vision-FF6F00?style=for-the-badge&logo=google&logoColor=white"/>
  <img src="https://img.shields.io/badge/Backend-Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black"/>
</p>

---

## 🌟 Overview

**FitScan** is an AI-powered wardrobe companion app built for Android. It solves the universal daily frustration of *"I have nothing to wear"* by scanning your existing clothes, building a smart digital closet, and suggesting the best outfit combination every morning — based on your occasion and the weather.

> **The 3-step daily loop:** Scan your clothes once → Pick your occasion each morning → Get an AI-generated outfit from what you already own.

---

## 🎯 The Problem We Solve

Research shows the average person wears only **20% of their wardrobe** regularly. The remaining 80% sits forgotten — not because people dislike those clothes, but because they forget about them or don't know how to combine them well.

| Pain Point | How FitScan Solves It |
|---|---|
| 20 min wasted every morning choosing an outfit | One-tap AI outfit suggestion tailored to occasion & weather |
| Forgotten clothes never worn again | Wear-tracking surfaces unworn items with gentle nudges |
| No idea how to combine items differently | AI explains why each combination works with a style tip |
| Existing apps are too complex | Simple, fast UI designed for Indian users |
| No motivation to open a wardrobe app daily | Morning notification + shareable OOTD card creates a daily ritual |

---

## ✨ Key Features

### 📸 Wardrobe Scanner (AI-Powered)
- Point your camera at any clothing item
- **Gemini Vision AI** identifies garment type, dominant colors, pattern, and formality level automatically
- User can verify and correct before saving — human-in-the-loop for accuracy
- Your entire closet builds itself from photos

### 🪄 Daily AI Outfit Suggestions
- Choose your occasion each morning: **Work / Date / Casual / Gym**
- App selects the best 3-piece combo (top + bottom + shoes) from your actual wardrobe
- Weather-aware via OpenWeatherMap API
- Prioritizes items you haven't worn in a while

### 🎨 OOTD Card Generator
- One tap generates a shareable **1080×1080 Outfit of the Day card**
- Shows flat-lay outfit photos, occasion label, AI style tip & date
- Share directly to Instagram, WhatsApp via Android share sheet
- Free tier: 1 template with watermark | Pro: 3 templates, no watermark

### 📊 Wear Intelligence
- Tracks every item's wear history
- Surfaces forgotten favourites with age badges (e.g. *"47 days unworn"*)
- Foundation of Pro wardrobe analytics

### 💎 Freemium Model
| Feature | Free | Pro (₹199/mo) |
|---|---|---|
| Wardrobe items | 20 max | Unlimited |
| Daily suggestions | 1 per occasion | 5 per occasion |
| OOTD templates | 1 (watermarked) | 3 (no watermark) |
| Wardrobe stats | ❌ | ✅ |
| Full wear history | ❌ | ✅ |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI Framework | Jetpack Compose (Material 3) |
| Architecture | MVVM + Repository Pattern |
| Clothing AI | Google Gemini Vision API (Flash) |
| Outfit AI | Gemini Text + Kotlin rule engine |
| Backend / Auth | Firebase Auth + Firestore + Storage |
| Push Notifications | Firebase Cloud Messaging |
| Local Cache | Room (Android Jetpack) |
| Weather | OpenWeatherMap API |
| Payments | Google Play Billing |
| Analytics | Firebase Analytics + Crashlytics |
| Build System | Gradle (Kotlin DSL) |

---

## 📁 Project Structure

```
WardrobeStyle/
├── app/
│   └── src/main/java/com/fitscan/app/
│       ├── data/
│       │   ├── local/          # Room DB — WardrobeItemEntity, OutfitEntity
│       │   ├── model/          # Data classes (WardrobeItem, Outfit, User…)
│       │   └── remote/         # SmartOutfitService, OutfitService (Gemini AI)
│       ├── ui/
│       │   ├── common/         # DotGridBackground + shared composables
│       │   ├── screens/        # Scanner, Closet, Occasion, Suggestion, OOTD
│       │   └── theme/          # Color, Typography, Shape tokens
│       └── MainActivity.kt
├── fitscan.prd                 # Full Product Requirements Document
├── fitscan_build_plan.md       # Sprint-by-sprint build plan
└── firestore.rules             # Firestore security rules
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17+
- Firebase project with Auth, Firestore & Storage enabled
- Google Gemini API key
- OpenWeatherMap API key

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/SUP120/Wardrobe_Style.git
   cd Wardrobe_Style
   ```

2. **Add Firebase config**
   - Download `google-services.json` from your Firebase Console
   - Place it in `app/google-services.json`

3. **Add API keys** in `local.properties`:
   ```
   GEMINI_API_KEY=your_gemini_api_key
   WEATHER_API_KEY=your_openweathermap_api_key
   ```

4. **Build & Run**
   ```bash
   ./gradlew assembleDebug
   ```
   Or open in Android Studio and press **▶ Run**.

---

## 📊 Data Model (Firestore)

```
users/{userId}
  ├── name, email, city, stylePreferences, subscription
  └── wardrobe/{itemId}
        ├── imageUrl, type, colors, pattern, formalityScore
        ├── wearCount, lastWornDate, addedAt, isActive
        └── tags[]
  └── outfits/{outfitId}
        ├── itemIds[], occasion, matchScore, styleTip
        └── worn, generatedAt, sharedAt
```

---

## 🗺️ Stage Roadmap

| Stage | Key Addition | Trigger |
|---|---|---|
| **Stage 1** *(Now)* | Flat-lay outfit cards, AI suggestions, wear tracking | Launch immediately |
| **Stage 2** *(Month 4–6)* | Virtual try-on via Fashn.ai API | 50 paying Pro users |
| **Stage 3** *(Month 8–12)* | AR overlay using Google ML Kit body pose | 300 paying Pro users |
| **Stage 4** *(Funded)* | Full 3D body mesh AR + 3D clothing models | Seed funding secured |

---

## 🎓 About This Project

FitScan was designed and developed as a **college capstone project** demonstrating full-stack Android development using modern AI integrations — from Gemini Vision-based clothing recognition to real-time Firebase backend and a freemium monetization model.

**Developer:** SUP120  
**College Submission:** 2026  
**Domain:** AI-Powered Mobile Application Development

---

## 📝 License

This project is submitted for academic evaluation. All rights reserved by the author.

---

<p align="center">Built with ❤️ using Kotlin, Jetpack Compose & Gemini AI</p>
