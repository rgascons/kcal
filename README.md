# Kcal: daily calorie widget for Android

A home-screen widget that tracks calories against a daily limit (2,000 kcal unless you change it).

![The widget in its four colors: green under 1,500, yellow from 1,500, orange from 1,900, red at 2,000 and over](docs/widget-colors.png)

![The widget on a home screen, and the pop-up for logging food that opens when you tap it](docs/home-and-log.png)

- Tap the widget, type a line like `banana 105`, press Enter.
- Widget color: green, then yellow from 75% of the limit, orange from 95%, red from 100%.
  With the default 2,000 that's yellow at 1,500, orange at 1,900, red at 2,000.
- Tap the total at the top of the pop-up to set your own limit (500 to 10,000).
- Tap an entry in the list to delete it. The total resets at midnight.
- Data stays on the phone (SharedPreferences), no internet permission.

## Set your own limit

Tap the total at the top of the pop-up, type a new limit and tap **Save**.
The colors move with it, so at 1,620 kcal a 2,500 limit turns the widget from yellow back to green.

<img src="docs/set-limit.gif" width="300" alt="Tapping the total in the pop-up opens a dialog; typing 2500 and saving turns the header and the widget from yellow to green">

<sub>Images are rendered previews built from the app's layout files, not screenshots from a device.</sub>

Android 8.0+ (minSdk 26, targetSdk 34).

## Build

No Gradle or Android Studio needed. On Ubuntu/Debian:

```sh
sudo apt-get install android-sdk-platform-23 aapt apksigner zipalign dalvik-exchange default-jdk zip
./build.sh
```

This produces `Kcal.apk`. The script creates a signing key, `kcal.keystore`, on the first run.
Keep that file: an update only installs over the existing app if it is signed with the same key.
It is not committed to this repo.

## Code

- `src/app/kcal/widget/Store.java`: storage, the color thresholds, and parsing a typed line.
- `src/app/kcal/widget/KcalWidget.java`: the widget and its midnight refresh.
- `src/app/kcal/widget/LogActivity.java`: the pop-up for adding and deleting entries.
- `DEFAULT_LIMIT`, `YELLOW_PCT` and `ORANGE_PCT` at the top of `Store.java` set the default limit and where the colors change.
