<div align="center">

<img src="https://raw.githubusercontent.com/quran/quran_android/main/app/src/madani/res/drawable-xxhdpi/icon.png" alt="Quran You app icon" width="112" />

# Quran You

**A modern, community-maintained Android Quran experience.**

[![Build](https://github.com/Ya7yaOwnGit/quran-you/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/Ya7yaOwnGit/quran-you/actions/workflows/build.yml)
[![Releases](https://img.shields.io/github/v/release/Ya7yaOwnGit/quran-you?include_prereleases&sort=semver)](https://github.com/Ya7yaOwnGit/quran-you/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)

[**Get Quran You**](https://github.com/Ya7yaOwnGit/quran-you/releases)

</div>

Quran You is a redesign of [Quran for Android](https://github.com/quran/quran_android), focused on a refreshed Android interface while preserving the original Quran reading foundation and core functionality.

## Design

- **Material 3 Expressive:** modern components, expressive shapes, motion, and ripple feedback.
- **Dynamic color:** Android Monet theming where supported, with a consistent fallback palette.
- **Light and dark themes:** semantic colors and readable contrast.
- **Modern navigation:** a floating destination bar with clear selected states.
- **Reader-first approach:** the existing Mushaf page renderer and Quran page content remain untouched by the UI redesign.

The redesign is ongoing. Some screens may still use parts of the original interface.

## Features

Inherited from the upstream Quran for Android project, with availability depending on the current build and configuration:

- Mushaf reading and page navigation
- Surah and Juz browsing
- Bookmarks and notes
- Audio recitation
- Translations and tafsir
- Search and downloadable resources

## Build

### Requirements

- Android Studio or a compatible Gradle environment
- A JDK matching the version configured by the project
- Internet access for initial dependency downloads

### Clone the repository

```bash
git clone https://github.com/Ya7yaOwnGit/quran-you.git
cd quran-you
```

### Build the Madani debug APK

```bash
./gradlew assembleMadaniDebug
```

The APK is generated at:

```
app/build/outputs/apk/madani/debug/app-madani-debug.apk
```

### Validate

```bash
./gradlew lintMadaniDebug
./gradlew verifySqlDelightMigration
./gradlew testMadaniDebug testReleaseUnitTest -PdisableFirebase
```

You can also download available builds from the [GitHub Actions artifacts](https://github.com/Ya7yaOwnGit/quran-you/actions).

## Contributing

Bug reports, contributions, and design feedback are welcome.

- Check the [issues](https://github.com/Ya7yaOwnGit/quran-you/issues) and [pull requests](https://github.com/Ya7yaOwnGit/quran-you/pulls) before starting work.
- Keep changes focused and validate the affected build.
- Do not modify Quran text, Mushaf assets, or upstream datasets without checking their source and license.
- For UI work, follow the [Material 3 guidelines](https://m3.material.io/) and prefer official Android components.

## Credits

Quran You builds on the work of the contributors to [Quran for Android](https://github.com/quran/quran_android).

Original Quran page images, translations, tafsir, fonts, and other datasets remain the work of their respective authors and providers. Their individual licenses and attribution requirements still apply.

## License

The application source code is licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE).

Third-party content and data may have separate licenses and usage conditions.
