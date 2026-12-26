# Quran You design system

This document tracks the UI modernization of the Quran for Android fork.

## Design decisions

- Visual language: Material 3 Expressive, using the official `Theme.Material3Expressive.*` theme family and native Android UI components.
- Color: Android Monet dynamic color on Android 12+.
- Compatibility: deterministic in-app fallback palette on Android 10 and 11.
- Reading: preserve the existing page-based Mushaf renderer, fonts, page assets, and reading behavior.
- Visual restraint: avoid decorative outlines, unnecessary borders, gradient decoration, and excessive nested cards.
- Motion: use documented Material motion and component behavior, with short purposeful transitions and standard ripple feedback. Prefer official expressive components over custom imitations.
- Expressive controls: use official M3 Expressive button styles and the library `LoadingIndicator` for short indeterminate waits. Use official linear/circular progress indicators, including wavy variants, for measurable or longer operations. Support determinate/indeterminate states and accessible progress semantics.
- Accessibility: preserve readable contrast, touch targets, RTL behavior, font scaling, and TalkBack semantics.

## Implementation phases

### 1. Theme foundation
- [x] Add Monet dynamic light and dark Compose color schemes on Android 12+.
- [x] Retain the existing app palette as the Android 10/11 fallback.
- [x] Move legacy activities to the official Material 3 Expressive DayNight theme family while retaining Android 12+ Monet overlays and semantic surface/content attributes.
- [x] Apply semantic surface/content roles to the home, reader, search, settings, bookmarks, translation, about, and help shells; retain a separate audit for remaining nested legacy widgets.
- [ ] Add a theme preview/test matrix for light, dark, and dynamic colors.

### 2. Home and navigation
- [x] Replace the top tab strip with an expanding, horizontal icon-and-label floating destination bar.
- [x] Keep the four existing ViewPager destinations and their fragment contracts; synchronize swipes and tab selection.
- [x] Keep search, settings, jump, and secondary actions in the top toolbar.
- [x] Add directional hide/show behavior for the bottom bar during vertical gestures.
- [x] Apply rounded, semantic ripple surfaces to the home list rows and section headers.
- [x] Replace legacy app bars in the main home, reader, search, settings, bookmarks, translation, about, and help screens with MaterialToolbar using Material 3 typography and toolbar styling.
- [ ] Finish search-component migration, list filtering affordances, and empty-state consistency.
- [ ] Apply official M3 Expressive button styles to remaining legacy controls; use custom shape morphing only where the documented component does not provide the required state behavior.

### 3. Quran reader shell
- [x] Keep page rendering, Mushaf assets, page navigation, and text selection unchanged during the home redesign.
- [x] Move the reader shell to a Material 3 top app bar and semantic surface colors without changing the page renderer.
- [ ] Finish reader menus, bottom sheets, and playback controls.
- [x] Replace the startup migration spinner with the official M3 Expressive wavy linear progress indicator for its indeterminate, potentially long-running operation.
- [x] Use the official M3 Expressive LoadingIndicator for short Quran search and page-preview waits, with accessible descriptions and loader-driven visibility.
- [x] Use the official M3 Expressive wavy linear progress indicator for the startup migration wait.
- [ ] Verify Madani and other supported page styles independently.

### 4. Secondary experiences
- [x] Apply semantic surfaces, row styling, and empty-state foundations to bookmarks and translation manager lists.
- [x] Apply Material 3 theming to audio panel controls, playback speed, jump dialog, and page-style selection surfaces.
- [ ] Finish bookmarks and reading-history interaction states.
- [ ] Finish audio and reciter selection.
- [ ] Finish translation and tafsir surfaces.
- [ ] Finish settings, downloads, and account screens.

### 5. Switches and dialogs
- [x] Replace boolean settings checkboxes with a custom `MaterialSwitchPreference` backed by the official `MaterialSwitch`; preserve two-state persistence and dependency behavior.
- [x] Keep multi-select bookmark collection checkboxes as checkboxes because they represent independent selections, not on/off settings.
- [x] Route legacy AppCompat alert-dialog flows through `MaterialAlertDialogBuilder` and the Material 3 alert-dialog theme overlay.
- [x] Migrate the remaining Compose Material 2 confirmation dialog to Compose Material 3.
- [x] Replace the legacy progress dialog with a Material 3 Expressive dialog using the official wavy linear progress indicator.
- [x] Localize the Quran navigation destination as `قرآن` in Arabic and set the app identity to Quran You.

### 6. Validation and release
- [ ] Build debug variants with Firebase disabled where appropriate.
- [ ] Run unit and instrumentation tests available in CI.
- [ ] Test Android 10 fallback and Android 12+ Monet behavior.
- [ ] Verify Arabic/RTL layouts, accessibility, and Quran page rendering.
- [ ] Preserve upstream attribution and all applicable source/data/font licenses.

## Build pipeline

- The Madani debug workflow runs on pushes to `redesign/**`, pull requests, or manual dispatch.
- A successful `assembleMadaniDebug` step publishes `quran-you-debug` as a downloadable Actions artifact.
- CI is enabled for this fork. The latest branch revision still needs a completed successful build before the redesign is considered build-verified.

## Current architecture notes

The application is hybrid: the Compose theme foundation lives in
`common/ui/core`, while the main index screen is currently built from
traditional Android Views and XML. The Quran page reader is a separate
page-rendering system. Modernization should therefore proceed screen by
screen rather than replacing the reader or migrating the entire app at once.
