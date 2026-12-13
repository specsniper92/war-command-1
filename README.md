# WAR COMMAND — Android RTS prototype

A new standalone Android project. This first playable prototype includes:
- Landscape battlefield and RTS-style HUD
- Select friendly units and tap the map to move them
- Train tanks and infantry using credits
- Issue an attack order
- Basic enemy units that pursue nearby friendly units
- GitHub Actions workflow that builds and uploads a debug APK

## Build from your Samsung phone

1. Create a new **public or private** GitHub repository named `WAR-COMMAND`.
2. Download and extract this ZIP on your phone.
3. Upload the **contents** of this folder to the repository root (not the enclosing folder).
   Make sure `.github/workflows/android.yml` is included. In GitHub mobile, enable
   **Show hidden files** in your file manager if needed so `.github` is included.
4. Open the repository's **Actions** tab.
5. Select **Build WAR COMMAND APK** and tap **Run workflow** (or wait for the push build).
6. When the run is green, open it and download the artifact named
   `WAR-COMMAND-debug-apk`. Extract it to get `app-debug.apk`.
7. Tap the APK on your phone and allow installation from that source if Android asks.

## Notes
This is an early playable foundation, not yet a full Command & Conquer-scale game.
The turret button is currently a prototype placeholder. Combat, pathfinding,
proper 3D assets, campaign missions, saving, sound, and Play Store signing are
planned next. The debug APK is for testing; Google Play requires a signed release
Android App Bundle (AAB).
