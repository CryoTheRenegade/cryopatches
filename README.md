<img src="assets/icon.svg" width="64" height="64" alt="">

# CryoPatches

Unofficial patches for use with [Morphe](https://morphe.software). Not affiliated with Morphe, Sony or Google.

Created in [T3 Code](https://t3.codes).

## How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/CryoTheRenegade/cryopatches

<a href="https://morphe.software/add-source?github=CryoTheRenegade/cryopatches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## Patches list

<!-- PATCHES_START -->
> **[v1.0.0](https://github.com/CryoTheRenegade/cryopatches/releases/tag/v1.0.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**1 patch** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Sony \| Sound Connect**](PATCHES.md#sony--sound-connect-comsonysongpalmdr) | 1 | `13.3.0`, `12.4.2` | [`com.sony.songpal.mdr`](https://play.google.com/store/apps/details?id=com.sony.songpal.mdr) |
<!-- PATCHES_END -->

### Morphe YouTube Music Quick Access

- YouTube Music must use the default Morphe package name, `app.morphe.android.apps.youtube.music`.
- A patched Sound Connect has a different signature, so uninstall the original app first. This removes its local data.
- After patching, open Quick Access in Sound Connect, select YouTube Music and allow the permissions it asks for.

## Building locally

Run `./gradlew buildAndroid`. The patches file is `patches/build/libs/patches-*.mpp`, which can be applied with
[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop).

## License

[GNU General Public License v3.0](LICENSE). Based on the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template), see [NOTICE](NOTICE).
