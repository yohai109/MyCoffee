# Google Play store listing

Copy and store metadata for MyCoffee. This is repository documentation only: it
does not mean the listing or any Play Console form has been submitted. Submitting
the fields requires Play Console access.

Last audited: December 4, 2026, against commit `666f7e4`.

## Fields

| Play Console field | Value |
| --- | --- |
| App name | MyCoffee |
| Short description | [`short-description.txt`](short-description.txt) — 77 characters |
| Full description | [`full-description.txt`](full-description.txt) — 1,919 characters |
| App category | Food & Drink |
| Tags | coffee, brewing, coffee journal, coffee inventory, recipes |
| Contact email | yohai109@gmail.com |
| Website (optional) | https://github.com/yohai109/MyCoffee |
| Privacy policy URL | https://yohai109.github.io/MyCoffee/privacy-policy.html |
| First-track release notes | [`release-notes.txt`](release-notes.txt) — 203 characters |
| Contains ads | No |
| In-app purchases | No |

The privacy policy URL is the live GitHub Pages URL already linked from the app.
The contact email is the address published in that policy.

## Suggested tags

Play Console tag choices change over time and are locale-dependent. Use these
meanings, in this order, and keep the closest five that the console offers:

- coffee
- brewing
- coffee journal
- coffee inventory
- recipes

Do not add keyword variants for the same meaning or tags the app does not
support, such as cloud sync, social, or shopping.

## Copy limits

- App name: 30 characters. `MyCoffee` uses 8.
- Short description: 80 characters. The copy uses 77.
- Full description: 4,000 characters. The copy uses 1,919.
- Release notes: 500 characters per language. The copy uses 203.

## Claims check

The copy only describes shipped behavior:

- Coffee bag fields, freshness, open/finished states, ratings, low-stock
  indicator, and the shelf summary are in `StockScreen.kt`.
- Brew logging, recent brews, and brew analytics are in `BrewScreen.kt`.
- Recipe search, copy, edit, delete, and fields are in `RecipeScreen.kt`.
- Timer presets and custom duration are in `TimerScreen.kt`.
- Units, defaults, and theme settings are in `SettingsScreen.kt`.
- The no-network, no-account, no-ads, and local-database claims are documented in
  [`../data-safety.md`](../data-safety.md), [`../declarations.md`](../declarations.md),
  and [`../../privacy-policy.md`](../../privacy-policy.md).

The description deliberately does not claim cloud sync, login, export/import,
purchases, accounts, or iOS/desktop availability on this Play listing. The brew
timer keeps running with a local notification while the timer is active.

## Store assets

| Asset | File | Requirement |
| --- | --- | --- |
| App icon | [`graphics/app-icon-512.png`](graphics/app-icon-512.png) | 512×512 PNG, 32-bit, no transparency |
| Feature graphic | [`graphics/feature-graphic-1024x500.png`](graphics/feature-graphic-1024x500.png) | 1024×500 PNG/JPEG |
| Phone screenshots | [`screenshots/phone/`](screenshots/phone/) | At least 2, 16:9 or 9:16, 320–3840 px |
| 7-inch tablet screenshots | [`screenshots/tablet-7/`](screenshots/tablet-7/) | Recommended |
| 10-inch tablet screenshots | [`screenshots/tablet-10/`](screenshots/tablet-10/) | Recommended |

See [`README.md`](README.md) for asset provenance, validation results, and the
remaining Play Console work.
