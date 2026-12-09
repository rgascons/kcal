# Kcal: daily calorie widget for Android

A home-screen widget that tracks calories against a 2,000 kcal daily limit.

![The widget in its four colors: green under 1,500, yellow from 1,500, orange from 1,900, red at 2,000 and over](docs/widget-colors.png)

![The widget on a home screen, and the pop-up for logging food that opens when you tap it](docs/home-and-log.png)

<sub>Images are rendered previews built from the app's layout files, not screenshots from a device.</sub>

- Tap the widget, type a line like `banana 105`, press Enter.
- Widget color: green below 1,500, yellow from 1,500, orange from 1,900, red from 2,000.
- Tap an entry in the list to delete it. The total resets at midnight.
- Data stays on the phone (SharedPreferences), no internet permission.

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
- `LIMIT`, `YELLOW_AT`, `ORANGE_AT` and `RED_AT` at the top of `Store.java` set the limit and colors.
