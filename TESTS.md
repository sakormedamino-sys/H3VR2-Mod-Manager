# Silky beta 2 test record

Beta 2 restores the original HDOG order (manifest, core, item bundles). Beta 1 wrote AK74 at offset 5 when Cursed came first. This is a suspected compatibility issue, not a confirmed diagnosis.

Desktop checks on beta 2 passed for the signed APK, alignment, both solo and mixed 512 MiB builds, 428 edits per pack, and the regression suite. UnityPy resolved FA_CLB_AK74, the AK74 texture and sprite and all three stock dependencies in both outputs. The AK74 bundle matched the earlier V1 pack byte for byte. Quest retest pending. After installing over beta 1, close the game and press Apply selection again.

# Beta 1 test record

Windows x64, JDK 21, 512 MiB Java heap, stock H3VR2 build 20261221A. Desktop patcher results are separate from headset tests.

## Quest 3S / Android API 34

- Signed beta installed alongside the original manager. Cold launch reported success in 299 ms.
- Confirmed the screen shows build 20261221A, Juggernaut, patrols and Cursed, all initially unchecked. Apply and Remove were disabled before folder access.
- The access button opened the correct Android permission page for Silky H3VR2 Manager.
- Verified the current two active HDOG files match their PC backups before live patching. Applying mods and gameplay still pending.

## Passed on PC

- Solo Cursed. 253 bundles and 428 exact field edits. Parsed both output manifests, all targeted asset mappings and each edited Unity object.
- Mixed Cursed, AK12, Mod_Uzi and Juggernaut with patrols. Built both Cursed-first and Cursed-last. All 258 entries present in each, identical parsed manifests and identical non-manifest blobs. All 253 Cursed bundles matched a prior V1 pack. Rechecked 428 edits in mixed output.
- Regression.java. Empty selection, invalid zip, newer format requirement, missing bundle entry, duplicate bundle, standalone overlay, UwU overlap, existing selection retained, temp cleanup, incomplete original manager pair, original core preserved, Cursed layered on Juggernaut, fork-only uninstall.
- CatalogCheck.java. Live catalog and Juggernaut download, ID, version and byte count.
- APK. Android Build Tools 35.0.0 signature, alignment, package identity, launcher, asset paths and archive integrity.

## Repeat locally

Use a clean working directory for output, never the actual game folder. From the repo root with JDK 21 on PATH, use these PowerShell commands after setting $pack, $uwu, $ak and $uzi to your own input paths.

~~~powershell
New-Item -ItemType Directory -Force build/qa | Out-Null
javac -encoding UTF-8 -d build/qa app/src/com/h3vr2mods/core/*.java app/src/com/h3vr2mods/manager/Catalog.java tests/*.java
java -Xmx512m -cp build/qa com.h3vr2mods.core.Regression $pack $uwu
java -cp build/qa com.h3vr2mods.manager.CatalogCheck
$c='app/assets/mods/Silky-Cursed.h3mod'
$j='app/assets/mods/Mod_Juggernaut.h3mod::patrols'
java -Xmx512m -cp build/qa com.h3vr2mods.core.Cli $pack build/solo $c
java -Xmx512m -cp build/qa com.h3vr2mods.core.Cli $pack build/trial $c $ak $uzi $j
java -Xmx512m -cp build/qa com.h3vr2mods.core.Cli $pack build/reverse $ak $uzi $j $c
java -Xmx512m -cp build/qa com.h3vr2mods.core.CheckRecipe $c build/solo
java -Xmx512m -cp build/qa com.h3vr2mods.core.CheckRecipe $c build/trial
~~~

## Before sharing as a working release

1. Sideload on a charged Quest. Confirm both managers can launch separately, permission flow, file picker, checkbox persistence, online catalog, offline startup and errors.
2. With the game closed and current packs backed up, start with a clean game or one ordinary mod applied by the original manager. Do not stack another Cursed install or UwU-Mix.
3. Apply Cursed. Observe memory, free space and completion. Relaunch the game. Spawn a fresh firearm, magazine, rounds, attachment and the original mod. Check insertion, manual sliding, release, firing and save/reload.
4. Repeat with multiple mods. Confirm conflict handling, removal, interrupted install recovery and original mods after removal. Check low disk behavior on a disposable setup.

Not covered by desktop tests: crashes during rename, hardware memory pressure, every third-party mod, every ammo pairing, the M24A2 release with foreign magazines or future game builds.
