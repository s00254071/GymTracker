# Gym Tracker

An Android app for keeping track of your gym workouts. You can make workouts, log a session when you train, see your history and keep progress photos.

Made for the Mobile Application Development module at ATU Sligo.

**Student:** Mehmet Ali Buk (S00254071)
**Prototype:** https://s00254071.github.io/GymTracker/ (clickable, made from my Figma wireframes)
**Demo video:** _add the video name / link here_

---

## Features

- Add, view, edit and delete workouts (each workout has its own exercises with sets, reps and kg)
- Log a session by ticking off exercises as you do them
- History of every session you've done
- Progress photo for each workout using the camera
- Wave your hand over the phone to tick the next exercise (proximity sensor)
- Auto dark mode that goes dark in a dark room (light sensor)
- Daily reminder notification if you haven't trained that day (WorkManager)
- Works in portrait and landscape, light mode and dark mode
- Everything is saved, so it's all still there after closing the app

## Screens

| Screen | What it does |
|---|---|
| Home | Shows your progress and a button to start a workout |
| Workouts | List of all your workouts |
| Detail | Exercises in a workout, the progress photo, and buttons to start, edit, delete or take a photo |
| Add / Edit | Form to make a new workout or change one |
| Log Session | Tick off exercises while you train |
| History | Every session you've finished |
| Camera | Live camera preview to take a progress photo |
| Settings | Auto dark mode and daily reminder switches |

## Built with

- Kotlin and Jetpack Compose
- Material 3
- Navigation Compose (NavHost and NavController)
- ViewModel with StateFlow
- Room database
- CameraX
- Android Sensor Framework (light and proximity)
- WorkManager
- JUnit, Room instrumented tests and Compose UI tests

## Project structure

```
app/src/main/java/ie/atu/gymtracker/
├── MainActivity.kt     app start, theme, NavHost, bottom bar / side rail
├── Screens.kt          Home, Workouts, Detail, Add/Edit, Log Session, History
├── Camera.kt           Camera screen (CameraX)
├── Settings.kt         Settings screen
├── Sensors.kt          light sensor and proximity sensor
├── ReminderWorker.kt   the WorkManager background task
├── GymViewModel.kt     the ViewModel, sits between the screens and the database
├── Database.kt         Room tables, DAO and database
├── Checks.kt           form checks (used by the tests too)
└── ui/theme/           Material 3 colours, fonts and theme

app/src/test/           unit tests (CheckTest)
app/src/androidTest/    Room tests (GymDaoTest) and UI tests (GymUiTest)
```

## How to run

1. Clone the repo
   ```
   git clone https://github.com/s00254071/GymTracker.git
   ```
2. Open the folder in Android Studio and let Gradle sync
3. Pick an emulator or plug in a phone and press Run

The app starts with three example workouts (Push, Pull and Leg Day) so it isn't empty.

## How to test

- **Unit tests:** right click `app/src/test` and choose Run Tests
- **Room and UI tests:** start an emulator, then right click `app/src/androidTest` and choose Run Tests

## Trying the sensors on the emulator

The emulator has fake sensors you can change:

1. Click the three dots (...) on the emulator side bar to open Extended Controls
2. Go to **Virtual sensors > Additional sensors**
3. **Light:** turn on Auto dark mode in Settings, then drag the light slider under 10 lux and the app goes dark
4. **Proximity:** open a workout, press Start Session, then drag the proximity slider to 0 to tick the next exercise

## Trying the reminder

Go to Settings, turn on Daily reminder (allow notifications) and press **Test reminder now**. If you haven't logged a session today you get a notification, and the result shows under the button.
