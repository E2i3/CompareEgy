# CompareEgy (Android MVP)

A starter Android app for comparing product offers across Egyptian stores.

## What this version does
- Smart search on product/brand/spec text.
- Two tabs:
  - **Search**: all matching offers sorted by value.
  - **Explore Brand**: deduplicates offers by product and shows the cheapest available store.
- Availability shown on each item (**In stock / Out of stock**).
- Active promo code panel with expiry dates.
- Price range filter.
- Daily data refresh logic (simulated in this MVP):
  - `WorkManager` schedules daily background refresh.
  - **Update now** button triggers immediate refresh for demo/testing.

## How to run it locally (Android Studio)
1. Install **Android Studio** (latest stable).
2. Open this folder (`CompareEgy`) as a project.
3. Let Gradle sync and install missing SDK components (Android API 35).
4. Run on an emulator or physical Android device.

## Build APK
From project root:

```bash
./gradlew assembleDebug
```

Expected APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Notes about promos and daily updates
- In this MVP, promo codes and offers are seeded in memory (`OfferRepository`).
- Prices and availability are updated by `refreshDailyPricesAndAvailability()` to simulate real daily changes.
- For production, connect this to:
  - store APIs / scraping pipeline,
  - persistent database (Room / backend),
  - server-driven promo code source,
  - and reliable ETL jobs.
