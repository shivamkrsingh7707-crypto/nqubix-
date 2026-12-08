# FocusX — Study Productivity & Focus Management App

FocusX is a native Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Room Database**, **DataStore Preferences**, **Foreground Services**, and **AlarmManager**.

## Features
- **Home Dashboard**: Welcome header, subject selector, Pomodoro timer (`Focus`, `Short Break`, `Long Break`), circular animated progress ring, daily goal progress, today's focus time, session count, and study streak.
- **Background Focus Timer**: `FocusTimerService` foreground service with live notification controls (Pause, Resume, Reset), completion sound/vibration, optional auto-transitions, and DataStore state restoration across restarts.
- **Subject Management**: Create, edit, and delete subjects with custom accent colors, weekly targets, and subject-specific session history.
- **Statistics**: Daily, Weekly, and Monthly views, interactive 7-day bar chart with goal threshold line, subject-wise donut distribution chart, and streak tracking.
- **Study History**: Grouped session log with date and subject filters plus daily/weekly summaries.
- **Reminders & Alarms**: Custom study alarms scheduled with `AlarmManager` and restored on device reboot via `BootCompletedReceiver`.
- **Settings**: Dark/Light/System themes, customizable durations, daily goals, sound/haptic toggles, and auto-start options.

## Opening in Android Studio
1. Extract `FocusX.zip`.
2. Open the `FocusX` folder in **Android Studio Ladybug (or newer)** with JDK 17.
3. Let Gradle sync download dependencies (Kotlin 2.0.21, Compose BOM, Room 2.6.1, DataStore 1.1.1).
4. Run on an Android 8.0+ (API 26+) device or emulator.

## Building with GitHub Actions
Every push to `main`/`master`, pull request, or manual run builds a debug APK automatically.

1. Open the **Actions** tab of the repository.
2. Select the **Build APK** workflow (or push a commit).
3. Open the latest run and download the `FocusX-debug-apk-<run-number>` artifact.
4. Unzip it and install `app-debug.apk` on your device.
