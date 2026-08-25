# MemeCut

## 1. Description
**MemeCut** is a feature-rich, cross-platform meme generator and image editor built using Kotlin Multiplatform (KMP) and Compose Multiplatform. Running on Android, iOS, Desktop (JVM), and Web (Wasm/JS), MemeCut provides a flexible canvas for picking meme templates, overlaying customizable text boxes, applying traditional meme typography, and exporting high-resolution images or sharing them directly via target-native share sheets.

---

## 2. Technical Special Aspects
- **Interactive Canvas Containers**: Implements `DraggableContainer` and `MemeTextBox` components allowing users to drag, resize, rotate, and position text overlays over image bounds in real time.
- **Custom Stroke & Fill Typography Engine**: Uses custom text composables (`OutlinedImpactText`, `OutlinedImpactTextField`, `rememberStrokeTextStyle`) to render authentic bold Impact typography with configurable border stroke weights and colors.
- **Platform-Native Bitmap Abstractions**: Multiplatform expect/actual bitmap export architecture (`BitmapExt`) leveraging native graphics engines (Skia/Skiko, Android Bitmap, CoreGraphics/UIImage on iOS, Java AWT BufferedImage on JVM).
- **Target Share Sheet Integration**: Native share sheet abstractions (`PlatformShareSheet`) interfacing with Android Intent system, iOS `UIActivityViewController`, and Web Navigator APIs.
- **Platform Cache Strategy Layer**: Custom `CacheStorageStrategy` handling template asset caching and temporary file persistence across OS file systems.

---

## 3. Technologies Used
- **Languages**: Kotlin (Shared UI & Business Logic), Swift (iOS entrypoint wrapper)
- **UI & Graphics**: Compose Multiplatform, Skia/Skiko Graphics Engine
- **Dependency Injection**: Koin Multiplatform (`AppModule`)
- **Navigation**: KMP Navigation / Nav3 (`MemeCutNavKey`, `Route`)
- **Build System**: Gradle KTS with multi-target deployment plugins

---

## 4. Testing Technologies
- **Unit & Logic Testing**: `kotlin.test` framework
- **Target Test Suites**:
  - `commonTest`: Template state machine, text box manipulation, and action reducer tests
  - `jvmTest` & `iosTest`: Platform-specific bitmap processing validation

---

## 5. Cloud Technologies
- N/A (Client-side graphics processing; compatible with Cloud Storage / S3 template CDNs).

---

## 6. ROADMAP
- [ ] Add support for importing custom user photos and camera image captures.
- [ ] Support animated GIF & video meme generation with timeline keyframes.
- [ ] Add stickers, shapes, and image mask overlay tools.
- [ ] Implement cloud template library syncing and community template discovery.
