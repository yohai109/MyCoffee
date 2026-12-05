# Store listing assets

Repository-owned copy and graphics for the Google Play listing of MyCoffee.
Everything here is versioned so the listing can be reproduced and reviewed.

Last updated: December 5, 2026, against the `v1.0.0` release commit.

## Status

| Item | Status |
| --- | --- |
| Short description | Complete — 77 characters |
| Full description | Complete — 1,919 characters |
| Category, tags, contact, privacy URL | Documented in [`listing.md`](listing.md) |
| First-track release notes | Complete — 203 characters |
| 512×512 app icon | Complete |
| 1024×500 feature graphic | Complete |
| Phone screenshots | 2 captured from the running app |
| 7-inch tablet screenshots | 2 captured from the running app |
| 10-inch tablet screenshots | 3 captured from the running app |
| Play Console entry and submission | Not done — requires Play Console access |

The issue should stay open until the remaining Play Console entry is done.

## Assets

| File | Dimensions | Format |
| --- | --- | --- |
| [`graphics/app-icon-512.png`](graphics/app-icon-512.png) | 512×512 | PNG, 8-bit RGBA (32-bit), fully opaque |
| [`graphics/feature-graphic-1024x500.png`](graphics/feature-graphic-1024x500.png) | 1024×500 | PNG, 8-bit RGB |
| [`screenshots/phone/01-stock.png`](screenshots/phone/01-stock.png) | 1080×1920 | PNG, 8-bit RGB |
| [`screenshots/phone/02-brew.png`](screenshots/phone/02-brew.png) | 1080×1920 | PNG, 8-bit RGB |
| [`screenshots/tablet-7/01-stock.png`](screenshots/tablet-7/01-stock.png) | 1200×1920 | PNG, 8-bit RGB |
| [`screenshots/tablet-7/02-brew.png`](screenshots/tablet-7/02-brew.png) | 1200×1920 | PNG, 8-bit RGB |
| [`screenshots/tablet-10/01-stock.png`](screenshots/tablet-10/01-stock.png) | 1600×2560 | PNG, 8-bit RGB |
| [`screenshots/tablet-10/02-brew.png`](screenshots/tablet-10/02-brew.png) | 1600×2560 | PNG, 8-bit RGB |
| [`screenshots/tablet-10/03-settings.png`](screenshots/tablet-10/03-settings.png) | 1600×2560 | PNG, 8-bit RGB |

The phone screenshots are 9:16. The tablet screenshots are 5:8, inside Play's
16:9–9:16 range, and show the wider adaptive layout.

## Graphic provenance

The icon and feature graphic reuse the shipped coffee-cup paths from
`androidApp/src/main/res/drawable-v24/ic_launcher_foreground.xml` and the palette
in `composeApp/.../ui/theme/Color.kt`:

- Icon background: `#171312`, cup: `#E3C5A5`, muted copper halo: `#C97850`.
- Feature graphic: same cup, `MyCoffee` in a serif face, and the in-app subtitle
  “Your coffee, at a glance.”
- No generative image tool was used. Both files were rendered at the exact final
  size and contain only flat shapes and text.

## Screenshot provenance

The screenshots are real captures of the Android app built from this commit.
No UI was mocked, recreated, or edited.

- Capture date: December 4, 2026 (phone and 7-inch), December 5, 2026 (10-inch).
- Device: Android 14 (API 34) AVD, Pixel 6 profile, software CPU emulation
  (TCG) because this environment does not grant `/dev/kvm` access.
- Phone window: 1080×1920 at 320 dpi.
- 7-inch tablet window: 1200×1920 at 240 dpi.
- 10-inch tablet window: 1600×2560 at 240 dpi.
- Command: `adb exec-out screencap -p`, then converted from RGBA to 24-bit RGB
  so the files meet Play's 24-bit PNG requirement.
- Sample data: four coffee bags, four brew records, and four recipes were entered
  into the app's local Room database for the capture. They are illustrative
  examples, not claims about a user's data or app features.

The 10-inch captures show the platform launcher taskbar at the bottom; they are
otherwise unedited. With two phone screenshots the listing meets Play's minimum
but is below the recommended four to eight; more phone shots are optional.

## Validation

Run from the repository root:

```shell
file docs/play/store-listing/graphics/*.png docs/play/store-listing/screenshots/*/*.png
wc -m docs/play/store-listing/short-description.txt \
      docs/play/store-listing/full-description.txt \
      docs/play/store-listing/release-notes.txt
git diff --check
```

Expected results:

- Icon: `512 x 512`, 8-bit RGBA. Its IHDR color type is 6 and a full alpha scan
  reports minimum and maximum alpha 255, so it is 32-bit and fully opaque.
- Feature graphic: `1024 x 500`, 8-bit RGB.
- Phone screenshots: `1080 x 1920`, 8-bit RGB, no alpha channel.
- Tablet screenshots: `1200 x 1920` (7-inch) and `1600 x 2560` (10-inch), 8-bit RGB,
  no alpha channel.
- Short description: 77 characters plus the trailing newline.
- Full description: 1,919 characters plus the trailing newline.
- Release notes: 203 characters plus the trailing newline.
- `git diff --check` reports nothing.

## Remaining Play Console work

These steps cannot be done from the repository:

1. Open the app in Play Console and enter the fields from
   [`listing.md`](listing.md).
2. Upload the icon and feature graphic.
3. Upload the phone, 7-inch, and 10-inch tablet screenshots.
4. Confirm the contact email, privacy policy URL, category, and tags.
5. Create the first track and paste the release notes.
6. Complete the App content forms using
   [`../data-safety.md`](../data-safety.md) and
   [`../declarations.md`](../declarations.md), then submit for review.
