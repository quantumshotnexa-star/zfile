# ZArchiver reference study - status and plan

## Important: no APK was provided

No `ZArchiver.apk`, no `AndroidManifest.xml`, no smali and no `lib/` folder were
supplied. Only three screenshots of a file manager were available. So:

- Nothing below is a verified finding from ZArchiver code.
- Every ZArchiver capability listed here is a design plan or an inference.

To make this a real study, attach `ZArchiver.apk`, an `apktool` output tree, or
`jadx` output. Then these checks are possible:

1. Manifest: declared permissions, storage flags, intent filters, providers, root
   or Shizuku service.
2. Native libraries: names and strings of shipped `.so` files to find the
   compression backend and its version.
3. Format list: resource arrays for the archive-type picker.
4. Split archive logic: smali around volume naming (`part`, `001`, `z01`, `r00`).
5. Password flow: dialog resources, wrong-password handling, AES vs ZipCrypto.
6. Root path: SU invocation, libsu use, or a Shizuku binder.

## Feature map

| Capability | Current code | Next step |
| --- | --- | --- |
| Browse storage | Done | Add multi-storage roots, SAF tree |
| Solid Explorer layout | Done | Add thumbnails, drag and drop |
| Multi-select actions | Delete, extract | Copy, move, rename, share |
| ZIP read/extract | Done | Add progress cancel |
| Password ZIP | Not built | Native AES/ZipCrypto engine |
| 7Z, RAR, TAR, GZ, XZ, ISO | Interface only | Link 7-Zip port via JNI |
| Split archives | Name detection only | Assemble volumes, then open |
| Scoped storage | All-files access | Optional SAF-only mode |
| Root / Shizuku | Not built | Optional elevated access |

## Extraction flow (current)

1. The user taps a `.zip` row. The ViewModel selects the row and shows a hint.
2. The user taps Extract in the selection bar.
3. `ArchiveRepository` picks `ZipArchiveEngine` by extension.
4. The engine streams entries into `<name>/` next to the archive.
5. Each target path is resolved with `canonicalPath` and must stay inside the
   destination, otherwise extraction stops.
6. The folder reloads when the job ends.

Limitation: `java.util.zip` cannot read encrypted entries or methods other than
stored/deflate.

## Password-protected archives - design plan

1. Add engines with `supportsPassword = true` and a password callback.
2. Detect encryption first. For ZIP, read general-purpose bit 0, and method 99 for AES.
3. Show a password dialog with a retry path. Never store the password on disk.
4. Prefer a 7-Zip based native library for AES-256 ZIP, RAR5 and 7z.
5. Report a wrong password as its own error.

## Split archives - design plan

1. Name detection exists in `detectVolume` (`.001`, `.partN.rar`, `.z01`, `.r00`).
2. On open, find the first volume and check that all volumes are present.
3. Give the engine one logical stream, or a volume-aware API for RAR and 7z.
4. Extract only from the first volume and hide the other volumes.

## Elevated access - design plan

- Default: all-files access, no root.
- Optional root: `su -c` for copy, move, permissions, with an explicit toggle.
- Optional Shizuku: bind the user service, require user opt-in.
- Never bundle exploit code. Never request root silently.

## Legal notes

- Reverse engineering a proprietary app is restricted by its license and local law.
- This repository contains no ZArchiver code, resources or `.so` files.
- The screenshots were used for layout and color reference only.
