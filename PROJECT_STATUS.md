# FreeSize 2.2.0

Owner accepted the 2.2 revised UI test (9/9) on 1 January 2027 and selected Glass Depth for the release icon. The official package remains `com.freesize.app`, version code 9, with original signature verification and protected publication. The release icon and original-signed upgrade are not yet device-tested. The [thermal investigation](https://github.com/ketley2aug/FreeSize/issues/10) is unresolved; window sizes remain 30–100%. See [validation](HARDWARE-VALIDATION.md), [design system](docs/v2.2-DESIGN-SYSTEM.md) and [release notes](docs/v2.2/RELEASE-NOTES.md).

## Historical status • v1.5

Package com.freesize.app, versionName 1.5, versionCode 6, same signing certificate as v1.4 (SHA-256 65639e5306e5...2c16c6).

## Software-verified
- Compiled and signed with tools/build.sh (manual toolchain).
- Pure-Java tests pass: GestureTest, HotspotTest, PositionTest, PersonalizationTest (ratios, density, presets, favourites/recents, appearance, defaults, global reset vs presets, library merge).

## Hardware verified
- Owner checklist: 27/28 initially accepted after correction of the reported missing Delete button; all five targeted retests passed on corrected commit cd0bc57.
- Official signing run 49981309536 passed with original certificate and v3 signature.

## Not verified
- Gradle build, other Android devices, and exhaustive long-duration testing.

## Deferred
- Cursor customization: no safe, testable seam without touching the protected input/hosting path.
- Milestone F (optimisation) is next.

## Known limitations
- Apps respond differently to density changes (some ignore, some restart a screen).
- Accepted v1.4 limits unchanged (Home after click inside app, nav strip with Immersive, unrecognised remote button).
- Settings and library recreate when Appearance changes.
