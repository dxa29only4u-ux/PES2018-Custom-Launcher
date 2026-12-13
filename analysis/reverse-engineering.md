# PES 2018 JP APK — static reverse-engineering notes

Analysis target: `com.pes2018.purple_aee-signed_sign_opt_sign.apk`.

- Package: `com.pes2018.purple`
- Version: `2.0.4`
- Minimum SDK: 28; target SDK: 35
- DEX files: `classes.dex`, `classes2.dex`, `classes3.dex`
- Native libraries include `libmain100.so`, `libmain105.so`, `libmain_hook.so`, and `libhook_impl.so` for arm64-v8a.

## Main components

| Component | Role |
|---|---|
| `com.pes2018.purple.PurpleMainActivity` | Exported launcher activity and navigation host |
| `com.pes2018.port.PesActivity` | Game activity in process `:game`; not exported |
| `com.pes2018.purple.PurpleSettingsActivity` | Settings |
| `com.pes2018.purple.PurpleControlsEditorActivity` | Touch/control layout editor |
| `com.pes2018.purple.PurpleGameService` | Foreground game-session service in `:game` |
| `com.pes2018.purple.DownloadService` | Download/background-work service |
| `com.pes2018.purple.PurpleBootProvider` | File-provider style content access for captures |

## Game discovery and validation
- `PurpleMainActivity.gameInstalled()` reads the saved game directory through `PesPrefs.gameDirectory()` and delegates to `GameFolder.looksInstalled()`.
- `GameFolder.looksInstalled()` checks for `default.xex`.
- `GameFolder.autoDetect()` searches candidate directories such as Downloads, Games, and app-related storage roots.
- `GameFolder.verifyXex()` hashes `default.xex` using SHA-256 and compares it with a built-in digest.
- File operations request broad file access through `FileBrowser.ensureAccess()` / `FileBrowser.hasAccess()`.

## Launch sequence
1. `PurpleMainActivity.launchGame()` checks installation and file access; it may request a game folder.
2. It checks the Vulkan-driver condition using `VulkanCheck`.
3. `launchGameNow()` displays progress and starts background work.
4. Preparation includes save migration/backup, patch migration/repair, patch settling, and DLC-list synchronization.
5. The final launch code starts `com.pes2018.port.PesActivity`.

The manifest declares `PesActivity` as `android:exported="false"` in process `:game`. A separate companion app cannot start it directly. This app therefore calls `getLaunchIntentForPackage("com.pes2018.purple")` and delegates the internal sequence to the original launcher.

## Download subsystem
- `IsoInstall` contains the game-download/archive-install flow.
- `downloadGame()` starts background work and tracks pause/cancel/progress.
- `downloadFile()` / `downloadPartFile()` use a `.part` staging file; `canResumeDownload()` checks partial state.
- `gameDownloadUrls()` composes HTTPS URLs from a built-in URL and configured mirrors.
- `FastDownloader.open()` enforces HTTPS and sets request headers.
- `probe()` checks range support and content length; `multi()` / `chunk()` use byte-range requests and parallel workers where supported, with a single-stream fallback.
- It checks for HTML responses where a direct file is expected and handles retry/backoff.

## Limits
This is static inspection of manifest, DEX metadata, strings, and references. Native game libraries were not decompiled into source. Runtime behavior, network redirects, server availability, and device-specific launch success were not tested. The original APK, DEX, native libraries, and game assets are not redistributed.
