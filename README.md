# ZFile - a Compose file manager with archive support

A clean Kotlin + Jetpack Compose file manager. The layout follows a Solid Explorer-inspired design:
rounded header, breadcrumb path, lime folder tiles, mint floating action button,
selection action bar, and a two-pane view on large screens.

## What works in this code

- Browse internal storage with `java.io.File` (all-files access).
- Rounded top bar with folder/file counts and an overflow menu.
- Breadcrumb path that navigates back to any parent folder.
- Folder and archive cards with size, item count and a date line.
- Multi-select by long press, with extract and delete actions.
- Create folder, delete with confirmation, snackbar messages.
- Extract clear ZIP archives (stored and deflated) into a sibling folder.
- Zip-slip protection during extraction.
- Dual pane on screens 840dp wide or wider.
- Material 3 theming with dynamic color (Android 12+) and a fallback lime/mint palette.

## What is a stub or a plan

- 7Z, RAR, TAR, GZIP, BZIP2, XZ and ISO extraction. The engine interface and the
  JNI placeholder exist, but no backend is linked.
- Password-protected archives. The plan is in docs/REVERSE_ENGINEERING.md.
- Browsing inside an archive before extraction.
- Split and multi-part archive assembly. Volume names are detected, not joined.
- Search, copy, move, rename, root, Shizuku and SAF tree support.
- File preview and thumbnails.

## Build

The GitHub Actions workflow `.github/workflows/build.yml` builds the debug APK and
attaches it to the `v0.1.0-debug` release.

Local build:

1. Install Android Studio, JDK 17 and Android SDK 35.
2. Open this folder as a project.
3. `./gradlew :app:assembleDebug`, or `gradle :app:assembleDebug`.

The APK lands in `app/build/outputs/apk/debug/app-debug.apk`.

## Permissions

- `MANAGE_EXTERNAL_STORAGE` (Android 11+): needed to read and write arbitrary paths.
  Google Play limits this permission.
- `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE`: Android 10 and lower only.
- Scoped storage alternative: the Storage Access Framework, not built.

## Licensing and provenance

- All Kotlin and Compose code here is original.
- ZArchiver is proprietary. No ZArchiver code, resources or binaries are used.
- A future 7-Zip engine must respect the 7-Zip license; RAR has its own terms.
- AndroidX, Compose and Material 3 use Apache 2.0.
