# Siddur

A siddur for keypad flip phones, built for the Shomer ROM on the TCL Flip 2. It works fully with the D-pad and does not need a touch screen. Hebrew dates, zmanim, and what is said on each day come from [KosherJava Zmanim](https://github.com/KosherJava/zmanim).

There are no ads, and the app does not use the internet. Coarse location is optional, only if you ask the app to snap to the nearest city; zmanim stay offline once a city is chosen.

Package name: `com.shomer.siddur`. It runs on Android 5.0 and up, and it targets Android 11.

## Features

- **Tefillos:** Shacharis, Mincha, Maariv, Birkas Hamazon, brachos, Tehillim, and Shema al Hamitah.
- **Nusachos:** Ashkenaz, Sefard, Edot HaMizrach, and Nusach Ari.
- **Opens on the right tefillah:** the home screen updates while it is visible and keeps the selected card if it is still available. At night, Now becomes Shema al Hamitah when it is time.
- **Home cards:** you can choose which cards to show and the order they appear. Seasonal cards for Sefiras HaOmer and Kiddush Levana appear when they are due.
- **Hallel** is included in Shacharis for Ashkenaz, Sefard, and Edot HaMizrach, with whole and half as each siddur has it.
- **Only what is said today:** inside a tefillah, parts that are not said today (for Rosh Chodesh, fast days, Chanukah, and so on) are folded up. Press OK to open them.
- **Insertions:** the top of the tefillah lists today's insertions.
- **Moving around a tefillah:**
  - A progress bar shows where you are, with a section count such as 3 / 9.
  - The menu jumps to any section.
- **Tehillim** by day of the month, day of the week, or by perek.
- **Bookmarks:** save your place from the menu and come back to it from the home screen.
- **Zmanim** are figured for the city you pick. Turn on In Israel for the calendar used in Israel.
- **Display:**
  - Four home screen layouts: carousel, split, contents, and list.
  - Ten color themes in two groups (Light and Dark) and three text sizes.
  - Three tefillah fonts: Frank Ruhl Libre, Vilna Sofer, and David Libre.
  - Hide the small print, if you want the instructions tucked away.
  - Long names that do not fit scroll so you can read them.
- **Language:** the menus can be in English or Hebrew. In Hebrew the whole app reads right to left.

## Phones and screens

Screens stay in portrait and are laid out for a small keypad phone, about 240×320 dp (a TCL Flip 2). The app is pure Java with no native code, so it runs on armeabi-v7a phones.

The bottom bar shows the soft keys: the left soft key is the menu, the middle is OK, and the right soft key is Back. While a pop-up is open, the right soft key reads Cancel.

## Keys

On the home screen:

- The **D-pad** moves between tefillos.
- **OK** opens the selected tefillah.
- **1** to **7** open an item directly.

Inside a tefillah:

- **Up** and **Down** move one paragraph at a time. Hold the key to scroll smoothly.
- **Left** and **Right** jump to the next or previous section (the text runs right to left, so Left is forward).
- **8** and **2** move a page down or up.
- **OK** opens a folded part, or moves a page down.
- The **left soft key** opens the menu: Sections, Add bookmark, Text size, and Back to start.

In every list and pop-up, **Up** and **Down** move, **OK** picks, and **1** to **9** pick an item directly.

## Screenshots

See `screens/`.

## ROM requirements

- Install the ordinary `com.shomer.siddur` APK. It does not need a platform key, `priv-app` installation, a privileged-permissions XML, a default app role, or Google Play Services. Keep the same release signer for in-place updates.
- Manual city selection and offline time calculations do not need Android location permission. **Use my location** requests coarse location and uses the ROM's network or passive location provider when available. On a ROM without one, choose a bundled city manually.
- Preserve D-pad/OK and the ROM's real soft-key dispatch; the app also recognizes alternate keys on some builds. Check the app's bottom bar on the actual Flip 2, including opening/closing menus and the flip. Emulator key events do not validate the TCL firmware's keymap or MenuBar.
- The device clock should be accurate for the selected city's offline times. No live location is required or requested by the test workflow.

## Building

You need JDK 17 and the Android SDK, with platform 34 and build-tools 34.0.0.

```sh
./gradlew :app:testReleaseUnitTest   # tests (JUnit and Robolectric)
./gradlew :app:assembleRelease       # unsigned APK: app/build/outputs/apk/release/app-release-unsigned.apk
```

Sign the APK with your own key: run zipalign, then `apksigner sign`. No keys are kept in this repository. Releases are manual.

The **Siddur tests** workflow runs unit tests, installs a disposable debug APK on the Android 11 emulator, and exercises first-run setup, the reader, keypad navigation and the offline time display. It does not sign or upload a release.

## Credits

Based on PureFlip Siddur by Yidtech-101 ([UsherK62/Siddur-For-TCL](https://github.com/UsherK62/Siddur-For-TCL)). See [NOTICE](NOTICE).

The texts, fonts and libraries, with their sources and licenses, are listed in [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md); the license texts are in `licenses/`. In short:

- Texts: The Metsudah Siddur, 1981 (CC BY) and Torat Emet 357 (CC BY-NC as listed on Sefaria), both via [Sefaria](https://www.sefaria.org); Daat Siddur Ashkenaz (public domain); Siddur Edot HaMizrach, Shaliehsaboo Edition (CC0); Siddur Chabad and Siddur Torah Ohr 1940 from Hebrew Wikisource (CC BY-SA 4.0); Tanach with Nikkud from [tanach.us](https://tanach.us) (public domain).
- Library: [KosherJava Zmanim](https://github.com/KosherJava/zmanim) 3.0.0 (LGPL 2.1).
- Fonts: Frank Ruhl Libre, David Libre, IBM Plex Sans Hebrew, Inter and Heebo (SIL Open Font License 1.1); Vilna Sofer (GNU GPL 2.0 with the font exception).

## License

Copyright (C) 2026 Yidtech-101. Modified by Shomer, 2026.

The app's code is GPL-2.0-only with an exception for Apache-2.0 libraries. The full text and the exception are in [LICENSE](LICENSE). The bundled texts, fonts, and libraries keep their own licenses.
