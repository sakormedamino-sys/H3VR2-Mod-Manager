# Silky H3VR2 Manager / Quest beta 5

An unofficial fork of [faulteatscabages/H3VR2-Mod-Manager](https://github.com/faulteatscabages/H3VR2-Mod-Manager), based on upstream commit [`9b7bf48`](https://github.com/faulteatscabages/H3VR2-Mod-Manager/tree/9b7bf48ab4b7d8c37c509b7e897f37c71c2436d9). The original manager and its upstream changes are by **faulteatscabages**. Fork-specific manager changes and the Cursed Compatibility mod recipe are by **Silky**. Both are under the MIT License; see [LICENSE](LICENSE) and [CREDITS.md](CREDITS.md).

This is a community fork. It is not affiliated with or endorsed by the upstream author or Rust Ltd. H3VR2 and its game content remain the property of their respective rights holders. See [UPSTREAM.md](UPSTREAM.md) for the retained upstream documentation and [TESTS.md](TESTS.md) for desktop results and the headset checklist.

## Using the beta

1. Sideload Silky-Manager-1.3-beta5.apk with SideQuest or adb. The app ID is com.silky.h3vr2.manager. The original manager can stay installed.
2. Start H3VR2 once to get the content files, then quit it. Leave at least 2 GB free for Cursed. Larger combinations may need more.
3. Open Silky H3VR2 Manager under Unknown Sources. Tap Allow access to game files and enable Allow from this source if prompted. Reopen the app if needed.
4. Use Add mod file for format 2 .h3mod files. Cursed and Juggernaut are optional, bundled choices. The remote catalog offers additional or newer mods when available. App updates from the upstream catalog are disabled.
5. Check the mods you want active in this fork and press Apply selection. Wait for Done before launching the game. Every Apply replaces this fork's entire selection.

Cursed requires H3VR2 20261221A. Its 253 stock bundles cover 66 firearms, 56 ammo holders and 131 attachments. It keeps the original magazine insertion controls. A matching mount or magazine well is still needed. Some combinations can jam, clip or refuse to eject. The private custom weapon pack and the later personal custom ammo edits are not included.

## Coexistence

The original manager keeps its private library. This fork can read its applied pack pair without importing its checkboxes. Avoid selecting the same content twice. Cursed conflicts with UwU-Mix and previous Cursed installs covering the same assets. Remove the standalone Cursed overlay from its own app first. Other unknown HDOG packs block Apply.

Use **Remove Silky mods** before changing the original selection, updating the game, or uninstalling this app. Apply the original manager first and Silky last. Never run both patchers simultaneously. Recheck the installed mods after an update. Changes made by other tools do not automatically refresh a merged manifest.

If interrupted, quit the game. To return to the pre-fork setup, move only footlong.aa0_silky.hdog and footlong.zzzy_silky.hdog plus any matching .bak or .tmp files out of Android/obb/com.rustltd.h3vr2/. Do not move footlong.base.hdog or the original manager's files.

## Implementation

The original patcher retains a map of every output byte array. This fork streams each UABR to a temporary HDOG, keeping the core, manifest, names and current bundle in memory. It keeps the stock GUID map separate so another mod can still clone the stock donor after a replacement. It rejects collisions and fails the selection together. Two-file replacement uses backups and rollback for ordinary I/O errors. A process kill between renames is not atomic.

Separate filenames rely on the game's first-blob and last-manifest lookup order. The earlier file contains the merged core and new bundles. The later file contains the merged manifest. No existing pack is rewritten. For selections without core edits, the active core is copied unchanged.

## Build

Use JDK 21, Android SDK platform 34 and Build Tools 35.0.0 on Windows. Set JAVA_HOME and ANDROID_HOME. Run build-windows.ps1 from the repository in PowerShell. Supply your own signing key and password via SILKY_KEYSTORE and SILKY_SIGN. The script expects one signing key. The original macOS build helper and catalog tooling are retained for reference. Do not publish game packs or signing credentials.
