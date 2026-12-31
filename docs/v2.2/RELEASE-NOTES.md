# FreeSize 2.2.0 — Glass Depth

FreeSize is a native Android 13+ workspace for arranging up to three independent Android apps through XR glasses.

## What's new
- Coherent dark frosted UI, compact 2.1-style app library, shared design tokens and Glass Depth launcher icon.
- Top toolbar with controls for reposition/swap, aspect ratio, size, content scaling, per-app border, maximize/restore, switch, restart, Back and close; bottom dock with app library, layout, Fit All/Actual Size, interactive overview, save, Home and close all. Manual access to both surfaces from the main panel.
- Single-window grid-snapped drag with nine position presets and continuous sliders; multi-window horizontal/vertical and two three-window grid orientations, with drag-to-swap or select-two swapping. Freeform and Undo are removed.
- Visual ratio categories (Portrait, Landscape, Square, Display) require an explicit ratio choice. Saved custom ratios appear in their corresponding categories. Unified density slider with Automatic and Original.
- Per-app border tri-state; interactive workspace overview with panning and click-to-centre; grouped additional settings and geometry resets.

## Install or update
The release package is `com.freesize.app`, version 2.2.0 (code 9). The published APK must match the original certificate fingerprint; verify SHA256SUMS.txt. Install over official 2.1.0 without uninstalling; back up important configured data first. If Android rejects the signature, stop rather than uninstall stable. The isolated 2.2 Test package is separate, does not migrate into the official package and may be uninstalled after successful upgrade. Run only one FreeSize host at a time.

The owner accepted all nine revised UI hardware checks on the VITURE Pro Neckband on 1 January 2027, with prior functional hardware checks for input, layouts, swap, dock, border, workspace and glasses display modes. The final Glass Depth icon and official in-place upgrade were not physically tested as of the acceptance report. Automated and signing verification do not certify every runtime behavior.

## Known thermal limitation
Severe throttling was observed with three media windows at 1920 × 2160; no thermal fix or sustained-load validation is claimed. Avoid that workload; stop if the device is hot or warns, allow cooling and keep system thermal protections enabled. [Issue #10](https://github.com/ketley2aug/FreeSize/issues/10) remains open. Resize beyond 100% is deferred (future target 30–150%).
