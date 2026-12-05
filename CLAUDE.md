# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

MemeCut is a Kotlin Multiplatform + Compose Multiplatform meme editor (pick a template, add draggable/styled text boxes, export/share the image). Targets: Android, iOS, Desktop (JVM), Web (JS and wasmJs). There are no test sources yet, although `kotlin.test` is wired into `commonTest`.

## Build & run

Gradle wrapper is used (`./gradlew`). `gradle/wrapper/gradle-wrapper.properties` is **not committed**: it is generated from `gradle-wrapper.properties.template` by `gradle-wrapper-setup.sh`, which defaults to Gradle 9.9.3 (override with the `GRADLE_DISTRIBUTION_URL` env var; the checksum in the template must match):

```bash
sh gradle-wrapper-setup.sh
```

Common tasks:

```bash
./gradlew :desktopApp:run                    # run desktop app
./gradlew :androidApp:assembleDebug          # build Android APK
./gradlew :webApp:wasmJsBrowserDevelopmentRun  # web (wasm); use jsBrowserDevelopmentRun for JS
./gradlew :shared:allTests                   # all tests
./gradlew :shared:jvmTest --tests "pkg.ClassName"   # single test class
```

iOS: open `iosApp/iosApp.xcodeproj` in Xcode (it consumes the `Shared` static framework from `:shared`).

## Architecture

Modules (see `settings.gradle.kts`): `:shared` (all real code), plus thin platform shells `:androidApp`, `:desktopApp`, `:webApp`, and the Xcode project `iosApp`. Shells only host the entry point and call into `:shared`.

All code is in package `com.techullurgy.memecut` inside `shared/src/commonMain`, layered as:
- `App.kt` → `navigation/Nav3App.kt`: Navigation 3 (`NavDisplay` + `entryProvider`). Routes are `@Serializable` sealed `MemeCutNavKey` subclasses (`Route.kt`); the polymorphic `SavedStateConfiguration` in `Nav3App.kt` must cover them (`subclassesOfSealed`). Flow: Splash → `MemeGallery` → `MemeEditor(templateId)`.
- `presentation/meme_editor`: MVI-style — `MemeEditorViewModel` holds `MemeEditorState`, consumes `MemeEditorAction`. Interactive canvas pieces live in `components/` (`DraggableContainer`, `MemeTextBox`, `OutlinedImpactText*`).
- `presentation/core`: `MemeTemplates.kt` is the hardcoded template list, backed by `composeResources/drawable/meme_template_NN.webp`. Adding a template = add the webp + register it there.
- `domain` / `data`: `MemeExporter` interface with `DefaultMemeExporter`; storage via `SaveToStorageStrategy`/`StorageHandle`.
- DI: Koin with the **Koin compiler plugin / annotations** (`@Module @ComponentScan("com.techullurgy.memecut")` in `di/AppModule.kt`) — classes are registered by annotation scanning, not manual module lists.

### expect/actual per platform

Platform differences are isolated in `expect` declarations in commonMain with `actual`s in `androidMain`, `iosMain`, `jvmMain`, `jsMain`, `wasmJsMain`:
- `CacheStorageStrategy` (`data/`)
- `BitmapExt` (rendering/export of composables to bitmap)
- `PlatformShareSheet`

When adding a new platform-dependent capability, add the expect in commonMain and an actual in **all five** platform source sets or the corresponding target will fail to compile.

Dependency versions are in `gradle/libs.versions.toml`. `:shared` uses the `androidKmpLibrary` plugin (`android { }` block inside `kotlin { }`), not the legacy `com.android.library` setup.
