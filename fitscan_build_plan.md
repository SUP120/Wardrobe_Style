# FitScan — Complete Build Plan
> **Android · Kotlin + Jetpack Compose · Firebase · Gemini Vision**  
> _Read this top to bottom. Tell me which sprint to start and I'll begin immediately._

---

## What Already Exists

The Android project skeleton is in place:
- `WardrobeStyle/` — root Gradle project
- `app/src/main/` — `AndroidManifest.xml`, empty `res/` folder, `ui/theme/` colours
- `MainActivity.kt` — blank entry-point Compose activity
- No Firebase, no Gemini, no screens yet

Everything from here is built fresh on top of this skeleton.

---

## How Clothing Photos Work Inside the App

> **This is the key question you asked — read this section first.**

### The Journey of a Shirt Photo

```
User's camera
     │
     ▼
CameraX (Android library)
     │  captures a JPEG/PNG
     ▼
Gemini Vision API (Google AI)
     │  you send the image as base64 bytes + a prompt
     │  Gemini returns: { type: "shirt", colors: ["navy", "white"],
     │                    pattern: "stripe", formalityScore: 2 }
     ▼
Confirmation Screen
     │  user sees the photo + AI tags, can correct anything
     ▼
Firebase Storage
     │  the photo is uploaded → gets a permanent URL like:
     │  https://firebasestorage.googleapis.com/.../shirts/abc123.jpg
     ▼
Firestore database
     │  a document is saved: { imageUrl: "...", type: "shirt", colors: [...], ... }
     ▼
Closet Grid Screen
     │  Coil (image loading library) loads the URL into a Compose AsyncImage
     │  The shirt thumbnail appears in the 3-column grid — looks premium, loads fast
```

### How It Looks Good in the App

- **Coil** is the industry-standard Android image loading library. It handles caching, smooth fade-in, placeholder shimmer, and error states.
- Each closet card is a `Card` composable with **rounded corners**, a **subtle shadow**, and the shirt photo filling the card face.
- The AI tags (color chips, type badge) sit below the photo in a clean row.
- Items unworn for 30+ days show a small **age badge** on the top-right corner of the card (e.g. `"47d"`).
- No placeholder images needed — if an item has no photo yet, a shimmer skeleton appears until the real image loads.

### The Gemini Prompt (sent with every photo)

```
Analyze this clothing item photo and return a JSON object with:
- "type": one of [shirt, trouser, dress, kurta, shoes, jacket, saree, shorts, accessory]
- "colors": array of 1–3 dominant color names in English
- "pattern": one of [solid, stripe, check, floral, graphic, plain]
- "formalityScore": integer from 1 (very casual) to 5 (very formal)
- "tags": array of 2–4 additional descriptors (e.g. ["slim-fit", "cotton", "summer"])

Return only valid JSON. No markdown, no explanation.
```

---

## Sprint-by-Sprint Plan

> **Total: 11 weeks of focused work (3–4 hrs/day)**  
> After Sprint 4 → soft launch to friends. Don't wait for Sprint 7.

---

### Sprint 1 — Foundation & Auth (2 weeks)

**Goal:** App opens, user can sign in, sees a bottom nav, completes the style quiz.

#### What to build:
1. **Firebase project setup** — create project on Firebase console, add `google-services.json` to app
2. **Gradle dependencies** — Firebase Auth, Firestore, Storage, FCM, Crashlytics, Analytics
3. **App theme** — colors, typography (use `Inter` or `Poppins` from Google Fonts), dark mode support
4. **Splash screen** — FitScan logo + loading state
5. **Auth screens:**
   - Welcome screen (logo + "Sign in with Google" + "Continue with Email")
   - Google One-Tap sign-in integration
   - Email/password sign-up + sign-in screens
   - Form validation, error states
6. **Bottom navigation** — 4 tabs: Home, Closet, Scan, Profile
7. **Style quiz** — 3 screens, one question per screen:
   - Q1: Preferred occasions (Work / Date / Casual / Gym) — multi-select chips
   - Q2: Colour palette preference (cool tones / warm tones / neutrals / bold) — visual selector
   - Q3: Formality comfort (casual always / mix / formal often) — single-select cards
   - "Skip for now" option on each screen
8. **Firestore user document** — created on first sign-in, stores quiz answers + subscription: "free"

#### Tech involved:
- Firebase Auth SDK, Google Sign-In
- Jetpack Compose Navigation
- Firestore (write user doc)
- DataStore (remember if quiz is complete)

---

### Sprint 2 — Camera + Closet (2 weeks)

**Goal:** User scans clothes. The closet grid shows all items with their photos.

#### What to build:
1. **CameraX integration** — live camera viewfinder inside a guided frame
   - Overlay: rounded rectangle frame + "Place item inside frame" text
   - Capture button (large, circular, bottom center)
   - Flash toggle, flip camera
2. **Gemini Vision call** — after capture:
   - Convert photo bitmap to base64
   - POST to Gemini API with the structured prompt above
   - Parse JSON response
   - Show loading state ("Analysing your item...")
3. **Item confirmation screen:**
   - Photo displayed at top
   - Editable fields: Type (dropdown), Colors (chips you can add/remove), Pattern (dropdown), Formality (1-5 slider)
   - "Save to Closet" button
4. **Firebase Storage upload** — save photo, get URL
5. **Firestore write** — save item document under `users/{uid}/wardrobe/{itemId}`
6. **Closet grid screen:**
   - 3-column grid of AsyncImage cards (Coil)
   - Filter chips at top: All / Tops / Bottoms / Shoes / Other
   - Each card: photo + type badge + color dot row
   - Age badge ("47d") on items unworn > 30 days
7. **Item detail bottom sheet:**
   - Full photo, AI tags, wear count, last worn date
   - Edit button, Delete button (soft delete: isActive = false)
8. **Room local cache** — mirror wardrobe items locally to avoid Firestore reads

#### Tech involved:
- CameraX, Gemini Vision API
- Firebase Storage, Firestore
- Coil for image loading
- Room database for offline cache

---

### Sprint 3 — Outfit Engine (2 weeks)

**Goal:** User picks an occasion. App suggests the best outfit from their closet.

#### What to build:
1. **Home screen (Morning occasion picker):**
   - Large date + greeting at top ("Good morning, Aryan!")
   - Weather strip: city name + temperature + condition icon (from OpenWeatherMap)
   - 4 occasion tiles: Work / Date / Casual / Gym
   - "Last used" occasion is auto-highlighted
2. **OpenWeatherMap integration:**
   - GET api.openweathermap.org/data/2.5/weather?q={city}&appid={key}
   - Show: temp in Celsius, condition (sunny, cloudy, rainy, cold)
   - Cache result for 1 hour
3. **Rule-based outfit matcher** (runs locally, no API needed):
   - Filter closet by formality match for the occasion
     - Work = formality 3-5, Date = 2-4, Casual = 1-3, Gym = 1-2
   - Filter by weather: if temp < 18C, prefer jackets/long sleeves; if > 30C, prefer light fabrics
   - Prioritise items with oldest lastWornDate (surface forgotten clothes)
   - Generate up to 10 candidate top+bottom+shoes combinations
4. **Gemini ranking call** (one API call with all 10 combos as descriptions):
   - Prompt: "Rank these 10 outfit combinations for a [occasion] occasion. Return top 3 by style score. For the winner, write a one-sentence style tip."
   - Parse: winner item IDs + match score + style tip sentence
5. **Outfit suggestion screen:**
   - Three outfit item photos in a flat-lay row (top, bottom, shoes)
   - Match score badge (e.g. "Style Score: 8/10")
   - Style tip text (Gemini's one sentence)
   - "Wear This Today" button triggers wear logging
   - "See More Suggestions" shows alternatives #2 and #3
   - 24-hour cache per occasion (stored in Room)
6. **Wear log write** — when "Wear This Today" is tapped:
   - Increment wearCount for each of the 3 items in Firestore
   - Set lastWornDate = now for all 3 items
   - Write new doc to users/{uid}/outfits/{outfitId} with worn: true

#### Tech involved:
- OpenWeatherMap API
- Kotlin business logic (outfit matching algorithm)
- Gemini text API (ranking call)
- Room (cache suggestions)
- Firestore (wear log write)

---

### Sprint 4 — OOTD Card + Sharing (2 weeks)

**Goal:** User taps "Share My Look" and gets a polished 1080x1080 px card to share on Instagram/WhatsApp.

#### What to build:
1. **OOTD card compositor** — renders on-device using Android Canvas API:
   - White or dark card background (1080x1080 px Bitmap)
   - Three outfit photos arranged in a flat-lay: top-left, top-right, bottom-center
   - Outfit metadata: occasion label, date (e.g. "Monday, 30 March")
   - AI style tip text (Gemini's sentence, center-aligned)
   - FitScan wordmark + logo bottom-right
   - Free tier: subtle "Made with FitScan" watermark text in corner
2. **PNG export** — save card to device gallery using MediaStore API
3. **Android share sheet** — Intent.ACTION_SEND with the PNG URI, user picks Instagram, WhatsApp, etc.
4. **Timestamp write** — on share, write sharedAt: now to the outfit Firestore document
5. **Free tier limit enforcement:**
   - Cap at 20 wardrobe items (show "upgrade" prompt on scan if at limit)
   - Cap at 1 suggestion per occasion per day
   - Free card template only (with watermark)

#### Tech involved:
- Android Canvas API (bitmap drawing)
- MediaStore API (save to gallery)
- Android Intent share sheet
- Firestore timestamp update

---

### Sprint 5 — Monetisation (1 week)

**Goal:** Pro tier works. Users can upgrade. Limits enforce correctly.

#### What to build:
1. **Paywall screen:**
   - Bold headline: "Go Pro. Unlimited Wardrobe. Zero Watermarks."
   - Feature comparison table (Free vs Pro)
   - Rs199/month button triggers Google Play Billing flow
2. **Google Play Billing integration:**
   - Set up subscription product in Play Console (fitscan_pro_monthly)
   - BillingClient in Android code: purchase flow, acknowledgment, status check
   - On purchase: update Firestore user doc subscription: "pro"
3. **Pro feature gates:**
   - 20-item cap lifted (unlimited)
   - 5 suggestions per occasion per day
   - 3 OOTD card templates (dark, minimal white, gradient)
   - No watermark on cards
   - Wardrobe stats screen unlocked
4. **Wardrobe stats screen (Pro only):**
   - Total items owned, % worn this month
   - Top 5 most-worn items (ranked list)
   - Items never worn
   - Category breakdown bar chart

#### Tech involved:
- Google Play Billing library
- Firebase user document update
- Compose conditional rendering by subscription status

---

### Sprint 6 — Notifications + Settings (1 week)

**Goal:** Morning reminders work. Unworn item nudges fire. Profile screen complete.

#### What to build:
1. **Firebase Cloud Messaging setup** — FCMService in app, token stored in Firestore
2. **Morning notification** — fires at 8:00 AM daily, opens occasion picker on tap
3. **Unworn item alerts** — once per week per item unworn > 30 days, max 3/week total
4. **Profile + Settings screen:**
   - Display name, city selector, notification toggles
   - Subscription status + "Manage subscription" link
   - Sign out button
5. **Notification permission handling** — Android 13+ runtime permission

#### Tech involved:
- Firebase Cloud Messaging
- WorkManager (on-device scheduling)
- Notification channels (Android 8+)
- DataStore (notification preferences)

---

### Sprint 7 — Polish, QA, Launch (1 week)

**Goal:** Stable, beautiful, Play Store ready.

#### What to build / verify:
1. **Crashlytics review** — fix any beta crashes
2. **Cold start time** — target under 2 seconds
3. **Edge cases:**
   - Empty closet: show illustration + "Scan your first item" CTA
   - No internet: offline banner, closet loads from Room cache
   - Closet under 3 items: "Add more items for better suggestions"
4. **Play Store listing:**
   - App icon (512x512 px adaptive icon)
   - Feature graphic (1024x500 px)
   - 8 phone screenshots
   - Short description: "AI outfit ideas from your own wardrobe, every morning."
   - Privacy policy URL
5. **Firebase App Distribution** — send beta APK to 10-20 testers first
6. **App signing** — release keystore + Gradle configuration
7. **Play Store submission** — target Android 8.0+ (API 26), compile API 34

---

## Full File Structure (End State)

```
app/src/main/java/com/sup/wardrobestyle/
├── MainActivity.kt
├── FitScanApp.kt                    <- Application class, Firebase init
├── data/
│   ├── model/
│   │   ├── User.kt
│   │   ├── WardrobeItem.kt
│   │   └── Outfit.kt
│   ├── repository/
│   │   ├── AuthRepository.kt
│   │   ├── WardrobeRepository.kt
│   │   └── OutfitRepository.kt
│   ├── remote/
│   │   ├── GeminiService.kt         <- Vision + text API calls
│   │   └── WeatherService.kt        <- OpenWeatherMap
│   └── local/
│       ├── FitScanDatabase.kt       <- Room
│       ├── WardrobeDao.kt
│       └── OutfitCacheDao.kt
├── ui/
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Type.kt
│   │   └── Theme.kt
│   ├── navigation/
│   │   └── FitScanNavGraph.kt
│   ├── auth/
│   │   ├── WelcomeScreen.kt
│   │   ├── SignInScreen.kt
│   │   └── StyleQuizScreen.kt
│   ├── home/
│   │   └── HomeScreen.kt            <- Occasion picker + weather
│   ├── closet/
│   │   ├── ClosetScreen.kt
│   │   └── ItemDetailSheet.kt
│   ├── scan/
│   │   ├── CameraScreen.kt
│   │   └── ConfirmItemScreen.kt
│   ├── outfit/
│   │   ├── OutfitSuggestionScreen.kt
│   │   └── OotdCardScreen.kt
│   ├── stats/
│   │   └── WardrobeStatsScreen.kt
│   ├── profile/
│   │   └── ProfileScreen.kt
│   └── paywall/
│       └── PaywallScreen.kt
└── viewmodel/
    ├── AuthViewModel.kt
    ├── WardrobeViewModel.kt
    ├── OutfitViewModel.kt
    └── StatsViewModel.kt
```

---

## API Keys You'll Need

| Service | Where to get | Cost |
|---|---|---|
| Gemini Vision API | aistudio.google.com | Free (1M tokens/month) |
| OpenWeatherMap | openweathermap.org/api | Free (1,000 calls/day) |
| Firebase | console.firebase.google.com | Free (Spark plan) |
| Google Sign-In | Firebase console Auth | Free |
| Google Play Billing | Play Console | 15% commission only |

---

## The Image Embedding Strategy - Summary

| Question | Answer |
|---|---|
| Where is the photo stored? | Firebase Storage (permanent URL, 5 GB free) |
| How is it loaded in the app? | Coil library with AsyncImage composable |
| What does it look like? | Rounded card, shimmer placeholder, smooth fade-in |
| How does AI read the image? | Converted to Base64 bytes, sent to Gemini Vision API |
| Can users correct AI mistakes? | Yes, confirmation screen before saving |
| Does it work offline? | Closet loads from Room cache; new photos need internet |

---

## Decisions You Need to Make Before We Start

> Answer these and I'll begin Sprint 1 immediately.

1. **Package name** - currently `com.sup.wardrobestyle`. Keep it or change to `com.fitscan.app`?
2. **Gemini API key** - do you already have one from Google AI Studio?
3. **Firebase project** - is `google-services.json` already added, or does it need to be created?
4. **Which sprint to start?** - Recommend Sprint 1. Say "start Sprint 1" and I'll begin.
5. **App name in the store** - "FitScan" or "WardrobeStyle" or something else?

---

End of FitScan Build Plan - Ready to code on your command.
