# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

MemeCut is a Kotlin Multiplatform + Compose Multiplatform meme editor (pick a template, add draggable/styled text boxes, export/share the image). Targets: Android, iOS, Desktop (JVM), Web (JS and wasmJs). There are no test sources yet, although `kotlin.test` is wired into `commonTest`.

## Build & run

Gradle wrapper is used (`./gradlew`). `gradle/wrapper/gradle-wrapper.properties` is **not committed**: it is generated from `gradle-wrapper.properties.template` by `gradle-wrapper-setup.sh`, which defaults to Gradle 9.9.4 (override with the `GRADLE_DISTRIBUTION_URL` env var; the checksum in the template must match):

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

## Loading only part of the build

`settings.gradle.kts` registers every module in `allModules` (name → folder): `shared`, `androidApp`, `desktopApp`, `webApp`. An optional, gitignored `settings.local.properties` in the repo root narrows the build so a task for one target configures only what it needs:

```bash
cp settings.local.properties.example settings.local.properties   # contains: modules=desktopApp
```

- `modules=a, b` (comma and/or space separated): only these modules **plus every module they depend on**, found by reading each `build.gradle.kts` for `project(":name")` and typesafe `projects.camelName` references. E.g. `modules=desktopApp` loads `:desktopApp` and `:shared`.
- No file, or an empty `modules`: every module (fresh clones and the CI Android job).
- One run without a file: `./gradlew -Pmemecut.modules=desktopApp :desktopApp:run`. The `-P` value wins over the file.
- Unknown module names or keys fail the sync with a message listing the available modules. Tasks of modules that aren't loaded don't exist (`./gradlew :androidApp:assembleDebug` fails if only `desktopApp` is selected). After editing the file, re-sync in the IDE; on the command line the next `./gradlew` run picks it up.
- A partial build logs `MemeCut settings: … -> N of 4 modules`.
- CI (`.github/workflows/branch-draft-release.yml`): the Android job builds everything (no file); the desktop jobs write `modules=desktopApp`, the iOS job `modules=shared` (the Xcode project builds only the Kotlin framework from `:shared`).
- A new module must be added to `allModules` in `settings.gradle.kts`.

## Source layout

Plain Gradle with a flat, non-standard source-set layout, configured once in the root `build.gradle.kts` (`layoutDirs`). It applies to every module:

| Source set | Directory | Resources |
| --- | --- | --- |
| common (`commonMain`, jvm `main`) | `src/` | `resources/` |
| `<target>Main` (android, ios, jvm, js, wasmJs, web) | `src@<target>/` | `resources@<target>/` |
| common tests | `test/` | `test-resources/` |
| `<target>Test` / `androidHostTest` | `test@<target>/` | `test-resources@<target>/` |

Compose resources are in `shared/composeResources/`. `:androidApp` (AGP application) keeps `AndroidManifest.xml` and `res/` at the module root. The `:shared` Android KMP-library manifest cannot be relocated, so the `SaveImageActivity` and storage permission are declared in `androidApp/AndroidManifest.xml`.

`android-compileSdk` + `android-compileSdkMinor` in `libs.versions.toml` form the compile SDK (currently 37.2, required by current Compose/androidx).

## Architecture

Modules (see `settings.gradle.kts`): `:shared` (all real code), plus thin platform shells `:androidApp`, `:desktopApp`, `:webApp`, and the Xcode project `iosApp`. Shells only host the entry point and call into `:shared`.

All code is in package `com.techullurgy.memecut` inside `shared/src` (the common source set), layered as:
- `App.kt` → `navigation/Nav3App.kt`: Navigation 3 (`NavDisplay` + `entryProvider`). Routes are `@Serializable` sealed `MemeCutNavKey` subclasses (`Route.kt`); the polymorphic `SavedStateConfiguration` in `Nav3App.kt` must cover them (`subclassesOfSealed`). Flow: Splash → `MemeGallery` → `MemeEditor(templateId)`.
- `presentation/meme_editor`: MVI-style — `MemeEditorViewModel` holds `MemeEditorState`, consumes `MemeEditorAction`. Interactive canvas pieces live in `components/` (`DraggableContainer`, `MemeTextBox`, `OutlinedImpactText*`).
- `presentation/core`: `MemeTemplates.kt` is the hardcoded template list, backed by `composeResources/drawable/meme_template_NN.webp`. Adding a template = add the webp + register it there.
- `domain` / `data`: `MemeExporter` interface with `DefaultMemeExporter`; storage via `SaveToStorageStrategy`/`StorageHandle`.
- DI: Koin with the **Koin compiler plugin / annotations** (`@Module @ComponentScan("com.techullurgy.memecut")` in `di/AppModule.kt`) — classes are registered by annotation scanning, not manual module lists.

### expect/actual per platform

Platform differences are isolated in `expect` declarations in commonMain with `actual`s in `src@android`, `src@ios`, `src@jvm`, `src@js`, `src@wasmJs`:
- `CacheStorageStrategy` (`data/`)
- `BitmapExt` (rendering/export of composables to bitmap)
- `PlatformShareSheet`

When adding a new platform-dependent capability, add the expect in `src` and an actual in **all five** platform source sets or the corresponding target will fail to compile.

Dependency versions are in `gradle/libs.versions.toml`. `:shared` uses the `androidKmpLibrary` plugin (`android { }` block inside `kotlin { }`), not the legacy `com.android.library` setup.
