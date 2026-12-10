# Creating Glass Artwork for SwiftOS v3

## Background

SwiftOS v3 uses hand-made 384x216 PNG images in `app/src/main/assets/glass-apps/` to render app tiles on the home screen. Each PNG is named by the app's package name (e.g., `com.netflix.ninja.png`). Apps without a bundled PNG fall back to a generated card with the app's icon, which often looks bad (too small, or square backgrounds filling the tile).

None of the installed apps ship Android TV banner drawables in their APKs — not even Netflix or YouTube. The good-looking tiles come entirely from these bundled PNGs.

## What we created

| App | Package | File |
|---|---|---|
| Stremio | com.stremio.one | `com.stremio.one.png` |
| Apple TV | com.apple.atve.androidtv.appletv | `com.apple.atve.androidtv.appletv.png` |
| YouTube Music | com.google.android.youtube.tvmusic | `com.google.android.youtube.tvmusic.png` |

## Step-by-step process

### 1. Find the app's logo

We used [Dashboard Icons](https://dashboardicons.com) as the primary source. It hosts clean, transparent PNG icons for most popular apps at 512x512.

Download URL pattern:
```
https://cdn.jsdelivr.net/gh/homarr-labs/dashboard-icons/png/{icon-name}.png
```

Examples:
- Stremio: `stremio.png` (512x512, RGBA, purple diamond play icon)
- YouTube Music: `youtube-music.png` (512x512, RGBA, red circle play icon)

For Apple TV, Dashboard Icons only had `apple-tv-plus.png` (black, with a + sign). Instead we used the colorful Apple TV logo from [crystalpng.com](https://crystalpng.com/product/apple-tv-logo/) — a 1080x1080 RGBA PNG with the gradient-colored Apple logo + "tv" text, no + sign.

### 2. Prepare the logo if needed

For Apple TV specifically:
- The downloaded logo was black on transparent — needed to match the dark glass background
- The crystalpng version had the right colors (white/gradient) already
- No cropping was needed since it didn't have the "+" sign

### 3. Generate the glass card

We wrote a Python script (`make_glass.py`) using Pillow that:

1. Creates a 384x216 RGBA canvas
2. Draws a diagonal linear gradient matching SwiftOS's glass background colors (from `GlassArtwork.java`):
   - Top-left: `#414C61`
   - Center: `#1D2A40`
   - Bottom-right: `#1C2945`
3. Applies rounded corners (34px radius, matching the code)
4. Resizes the logo to the target size, maintaining aspect ratio
5. Centers the logo on the card

Usage:
```bash
python3 make_glass.py <icon.png> <output.png> <icon_size>
```

### 4. Size the icon appropriately

We compared against existing artwork to find the right size:
- Netflix's "NETFLIX" text fills ~82% of card width, ~39% of card height
- For square icons (Stremio, YouTube Music): 130px worked well
- For wider logos (Apple TV): 200px to match Netflix's proportions
- The user reviewed each one and requested adjustments before finalizing

### 5. Copy into the project

```bash
cp stremio-glass.png app/src/main/assets/glass-apps/com.stremio.one.png
cp appletv-glass.png app/src/main/assets/glass-apps/com.apple.atve.androidtv.appletv.png
cp ytmusic-glass.png app/src/main/assets/glass-apps/com.google.android.youtube.tvmusic.png
```

The launcher picks them up automatically — no code changes needed.

### 6. Build and install

```bash
./gradlew assembleDebug
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
```

Note: the `-t` flag is needed because this is a debug APK.

## Adding more artwork in the future

To add a new app:

1. Find its package name: `adb shell pm list packages | grep <name>`
2. Download a transparent PNG logo (try dashboardicons.com first)
3. Run: `python3 make_glass.py logo.png app/src/main/assets/glass-apps/<package>.png <size>`
   - Use 130 for square icons, 200 for wide logos, adjust as needed
4. Rebuild and install

## Tools and files

- **Script**: `make_glass.py` (requires Python 3 + Pillow)
- **Logo source**: https://dashboardicons.com (also try crystalpng.com, seeklogo.com for alternatives)
- **Output location**: `app/src/main/assets/glass-apps/`
- **Card dimensions**: 384x216 PNG, 34px corner radius
- **Background gradient**: `#414C61` → `#1D2A40` → `#1C2945` (diagonal)
