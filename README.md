# PlantPal – Smart Plant Care Reminder

COMP3074 Mobile Application Development I, Final Project (version 1.0)
Nicholas Lee · 101303788 · Group 73

PlantPal is an Android app that keeps track of when each houseplant or balcony plant needs water.
It works out each plant's next watering date, flags plants that are due or overdue, sends a daily
reminder, and uses live weather from [Open-Meteo](https://open-meteo.com/) so outdoor plants are not
watered when rain is already doing the job.

## Features

| Screen | What you can do | Requirements |
|---|---|---|
| **My Plants** | Weather banner, filter chips (All / Due today / Indoor / Outdoor), search by name, plant cards with status badges, one-tap **Water**, + Add plant | FR3, FR5, FR10 |
| **Add / Edit Plant** | Name (required, validated), species, Indoor/Outdoor toggle, watering interval stepper (1–60 days), last-watered date picker, notes, photo from camera or gallery | FR1, FR2, FR4 |
| **Plant Detail** | Photo header, next-watering card, **Mark as watered**, care history (newest first), Edit, Delete with confirmation | FR4, FR5, FR8 |
| **Weather Tips** | Current conditions, 5-day forecast with rainy days highlighted, a tip for each outdoor plant, **Log rain skip**, refresh, offline mode using the last saved forecast | FR7 |
| **Settings** | City search (Open-Meteo Geocoding), reminder time, notification switch, **Send test reminder**, rain-aware tips switch, rain threshold | FR6, FR9 |

**Daily reminder (FR6, FR7).** WorkManager runs once a day at the reminder time and posts a
notification listing every plant that is due or overdue. If rain-aware tips are on and today's
forecast rain reaches the threshold (default 5 mm), due outdoor plants are left out of the
notification and get a "Skipped (rain)" entry in their care history instead. Tapping the
notification opens My Plants.

**Notification permission.** On Android 13+ the app explains the reminder on first launch and then
asks for notification permission. If the user declines, reminders are switched off and can be
turned on again in Settings.

On first launch the app adds five sample plants so every status can be shown right away.
The default city is Toronto.

## Architecture

* **Single activity + Navigation Component.** `MainActivity` hosts a `NavHostFragment`. My Plants,
  Weather Tips and Settings are top-level destinations in the bottom navigation bar.
* **MVVM.** Each screen is a Fragment (view binding) backed by a ViewModel that exposes
  `StateFlow`s. The Fragments only render state and forward clicks.
* **Room** (`plants` and `care_logs` tables, cascade delete) behind `PlantRepository`.
* **WorkManager** (`ReminderScheduler`, `WateringReminderWorker`, `ReminderPlan`) for the daily reminder.
* **SharedPreferences** (`SettingsStore`) for settings and the cached forecast.
* **Open-Meteo** forecast and geocoding APIs (`WeatherRepository`) using `HttpURLConnection` and
  coroutines. No API key is needed.

```
app/src/main/java/ca/gbc/comp3074/nicholas/plantpal/
├── MainActivity.kt, PlantPalApp.kt
├── data/      Plant, CareLog, DAOs, AppDatabase, PlantRepository, SettingsStore
├── weather/   WeatherRepository, Forecast models, weather-code mapping
├── reminders/ ReminderScheduler, WateringReminderWorker, ReminderPlan
├── ui/        plants/, edit/, detail/, weather/, settings/  (Fragment + ViewModel each)
└── util/      DateUtils, PlantStatus, PhotoStorage, SamplePhotos
```

## Changes from the design proposal

* **Networking:** `HttpURLConnection` + `org.json` instead of Retrofit/Gson. The app makes two simple
  GET requests, so the built-in classes were enough and kept the dependency list short.
* **Images:** photos are downscaled and loaded with `BitmapFactory` instead of Glide, for the same reason.
* **Settings storage:** SharedPreferences instead of DataStore (the proposal allowed either).
* **Minimum SDK:** API 24 instead of 26. Notification channels are only created on API 26+, so the
  app still works on older devices.

## Tests

Unit tests (`./gradlew test`) cover the watering-date calculation behind the status badges
(`PlantScheduleTest`), when the daily reminder fires next (`ReminderSchedulerTest`), and which due
plants the reminder lists or skips for rain (`ReminderPlanTest`).

## Build & run

1. Open the folder in Android Studio and let Gradle sync.
   It uses AGP 9.4.1, Gradle 9.6 and KSP for Room.
2. Run on an emulator or phone with API 24 or higher. Weather needs an internet connection.
3. Unit tests: `./gradlew test`
