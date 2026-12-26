<div align="center">

<img src="https://raw.githubusercontent.com/quran/quran_android/main/app/src/madani/res/drawable-xxhdpi/icon.png" alt="Quran You app icon" width="112" />

# Quran You

**A modern Android Quran experience, built on the open-source Quran for Android project.**

[![Build](https://github.com/Ya7yaOwnGit/quran-you/actions/workflows/build.yml/badge.svg?branch=redesign%2Fmd3e-monet-foundation)](https://github.com/Ya7yaOwnGit/quran-you/actions/workflows/build.yml)
[![Pull request](https://img.shields.io/badge/redesign-Material%203%20Expressive-6750A4)](https://github.com/Ya7yaOwnGit/quran-you/pull/1)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)

</div>

Quran You is a community-maintained redesign of [Quran for Android](https://github.com/quran/quran_android). It keeps the original project's Quran content and page-based Mushaf reading foundation while refreshing the surrounding app experience with **Material 3 Expressive (M3E)** and Android dynamic color.

This repository is a work in progress. The redesign is developed in the `redesign/md3e-monet-foundation` branch and tracked in [Pull Request #1](https://github.com/Ya7yaOwnGit/quran-you/pull/1). A successful build and passing checks are required before a build is described as release-ready.

## Design direction

- **Material 3 Expressive first:** use official Material components, documented shape and motion behavior, accessible states, and standard ripple feedback rather than homemade approximations.
- **Dynamic color:** use Android Monet on supported Android versions, with a deliberate in-app fallback palette on older versions.
- **Dark and light themes:** use semantic color roles and preserve readable contrast in both.
- **Expressive navigation:** a floating destination bar for Surah, Juz, Bookmarks, and Notes, with a clear selected state and synchronized page navigation.
- **Reader preservation:** keep the established Mushaf page renderer, Quran page assets, text, and reading behavior intact while modernizing the surrounding controls.
- **Accessibility and internationalization:** maintain RTL support, scalable text, touch targets, and TalkBack descriptions.

## What the app is built on

Quran You inherits the core capabilities and architecture of Quran for Android, including:

- Page-based Mushaf reading and supported page styles.
- Surah and Juz navigation.
- Bookmarks, notes, and reading-related tools.
- Audio recitation and playback features.
- Translation and tafsir resources.
- Search, downloads, and preferences.

Availability of individual capabilities depends on the selected data, configuration, and current implementation. The redesign is being applied screen by screen; not every legacy screen has been fully refreshed yet.

## Build it

### Requirements

- Android Studio with support for the project's Gradle and Android Gradle Plugin versions, or a compatible command-line environment.
- A JDK matching the version declared in `.github/workflows/.java-version`.
- Git and an internet connection for the initial dependency and data downloads.

### Clone

```bash
git clone https://github.com/Ya7yaOwnGit/quran-you.git
cd quran-you
git checkout redesign/md3e-monet-foundation
```

### Build the Madani debug APK

```bash
./gradlew assembleMadaniDebug
```

The APK is generated at:

```
app/build/outputs/apk/madani/debug/app-madani-debug.apk
```

### Run validation

```bash
./gradlew lintMadaniDebug
./gradlew verifySqlDelightMigration
./gradlew testMadaniDebug testReleaseUnitTest -PdisableFirebase
```

The same build and validation tasks are used by the repository's [GitHub Actions workflow](https://github.com/Ya7yaOwnGit/quran-you/actions/workflows/build.yml). Successful runs publish a branded `quran-you-debug.apk` artifact. Check the workflow run for the exact result and downloadable artifact for a particular commit.

### Android Studio

Open the repository's top-level `build.gradle.kts` / Gradle project in Android Studio, allow Gradle sync to finish, then select the `madaniDebug` build variant and run the app.

## Contributing

Contributions, bug reports, and design feedback are welcome.

1. Check [open issues](https://github.com/Ya7yaOwnGit/quran-you/issues) and [Pull Request #1](https://github.com/Ya7yaOwnGit/quran-you/pull/1) before starting overlapping work.
2. For substantial changes, open an issue or discussion first so the approach can be agreed on.
3. Keep changes focused and test the affected build variant.
4. Follow the existing Kotlin, Java, and resource conventions.
5. Do not alter Quran text, Mushaf assets, or upstream data without checking their source and license.

When working on UI, consult the official [Material 3 guidelines](https://m3.material.io/) and the [Material Components for Android](https://github.com/material-components/material-components-android) documentation before implementation. Prefer official components and APIs over custom visual imitations.

## Credits and data

Quran You is based on the work of the contributors to [Quran for Android](https://github.com/quran/quran_android). The upstream project and its contributors remain the source of the original application architecture and many of the capabilities maintained here.

Original project credits include:

- [Quran images project](https://github.com/quran/quran.com-images) for Madani page images.
- Translation, tafsir, and Arabic resources from [QuranEnc](https://quranenc.com), [King Saud University](https://ksu.edu.sa), and [Tanzil](https://tanzil.net), as applicable to each resource.
- Additional Mushaf page styles and datasets supplied by their respective rights holders.

Please consult the upstream [contributors list](https://github.com/quran/quran_android/blob/main/CONTRIBUTORS.md) and the relevant data providers for attribution and resource-specific terms. Not every data asset necessarily shares the app's source-code license.

## License

The application source code is distributed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE).

Quran text, translations, tafsir, page images, fonts, and other bundled or downloaded data may have separate licenses and usage conditions. Their respective terms continue to apply. Do not assume that the GPL license for the application grants additional rights over third-party content.

---

<div align="center">

Made with care, for reading and reflecting on the Quran.

</div>
