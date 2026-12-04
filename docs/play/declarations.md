# Google Play policy declarations

Last audited: December 4, 2026, against commit `962de2e`.

This document records suggested answers for Google Play's App content
declarations and the evidence behind them. It is repository documentation only:
the forms have not been completed or submitted in Play Console. Final wording and
any legal classification must be confirmed there.

Data safety is documented separately in [`data-safety.md`](data-safety.md). The
privacy policy is in [`../privacy-policy.md`](../privacy-policy.md).

## Audit facts

- `androidApp/src/main/AndroidManifest.xml` declares only `POST_NOTIFICATIONS`,
  `FOREGROUND_SERVICE`, and `FOREGROUND_SERVICE_SPECIAL_USE` for the local brew
  timer. It declares no `INTERNET` permission. The merged debug manifest's only
  other added permission is
  `com.yohai.mycoffee.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, an
  `androidx.core` internal signature permission.
- The brew timer runs in a local foreground service and posts local
  notifications. Its timer state and notification text do not leave the device.
- The Android app has no network client. The separate `server` module is not
  packaged in or called by the Android app; exposing a REST API in that module
  does not change the app's offline behavior. The in-app privacy policy button
  hands a fixed URL to the platform browser; the app does not fetch it.
- The app has no accounts, login, ads or ad SDK, analytics, crash reporting,
  tracking, in-app purchases, or social/UGC sharing.
- Coffee, brew, recipe, and settings data live in a local Room database in the
  `shared` module. The app does not encrypt that database itself and uses no
  SQLCipher or other cryptography API or library.
- `android:allowBackup="true"` is intentional. The backup rules include only the
  Room database, for Android Auto Backup and device-to-device transfer. Android,
  not MyCoffee, performs that backup.

## Content rating questionnaire

Suggested answers. The IARC questionnaire's exact wording and branches change by
category and over time; answer the questions actually shown, using these as the
intended meaning.

| Questionnaire area | Suggested answer |
| --- | --- |
| App or game | **App** (utility), not a game |
| Violence | **No** |
| Blood, gore, or injury | **No** |
| Sexual content or nudity | **No** |
| Profanity or crude language | **No** |
| Controlled substances, alcohol, or tobacco | **No** — the app references coffee beans and brewing only |
| Gambling or simulated gambling | **No** |
| User-generated content or sharing | **No** — free-text notes stay in the local database and are not shared or published |
| Social features or user interaction | **No** |
| Location sharing | **No** |
| Personal information sharing | **No** |
| Digital purchases | **No** |
| Ads | **No** |
| Unrestricted web access or in-app browser | **No** — one fixed privacy policy URL opens in the external browser |
| Miscellaneous mature content | **No** |

Expected result, not guaranteed: **ESRB Everyone**, **PEGI 3**, **USK 0**, and
**IARC 3+**. The rating authorities calculate and may override the final ratings,
so do not force an answer that conflicts with the live questionnaire.

## Target audience and content

Suggested target age groups: **13-15, 16-17, and 18 and over**. Do not select any
group under 13. The app is a general coffee inventory and brewing journal, not
child-directed, and its store listing should not use child-oriented imagery or
language.

If the developer wants to avoid Families-policy obligations entirely, selecting
**18 and over only** is the stricter alternative. Selecting 13-15 may put the app
in scope for Families policy in some locales; the app already has no ads or data
collection, but review that policy before choosing it.

## Ads

Answer: **No, my app does not contain ads.**

Evidence: no advertising SDK or dependency, no `AD_ID` permission, no
cross-promotion, and no paid placement.

## App access

Answer: **All functionality is available without special access.**

There is no login, account, subscription, paywall, invite, location gate, or
other restricted area. A reviewer can use every feature immediately. The privacy
policy link opens externally and does not gate app content.

## News and magazine app

Answer: **No.** The app is not in the News and Magazine category, does not
describe itself as news or a magazine, and contains no news content.

## Government app

Answer: **No.** The app does not communicate government information, offer
government services, or claim government affiliation.

## Health app

Answer: **My app doesn't provide any health features.**

The app tracks coffee bags and brews. It does not provide medical advice,
diagnosis, treatment, fitness or nutrition tracking, or access to health data.

## Financial features

Answer: **My app doesn't provide any financial features.**

There are no payments, banking, loans, credit, crypto, trading, insurance,
financial advice, rewards, or in-app purchases. "Stock" in the app means coffee
inventory, not stock trading.

## Account deletion

Answer: **Not applicable — the app has no accounts.**

There is no account creation, login, or server-side account data, so there is no
account-deletion flow or web deletion resource to provide. Users can delete
individual bags, brews, and recipes in the app. Clearing app storage or
uninstalling removes the local database and settings from that device. A copy may
remain in an Android backup until it is removed or expires under the user's
Google account settings.

## Export compliance (US encryption)

Current Play Console guidance describes a **US export laws acknowledgement**, not
Apple's per-app encryption questionnaire. Acknowledge the declaration if the
Console presents it. Verify the exact questions shown in the account; do not
assume this document matches a future form.

Factual position:

| Scope | Finding | Treatment |
| --- | --- | --- |
| App code | No app-controlled encryption; no crypto API or library; no network transmission | Not an app encryption feature |
| Local database | Standard bundled SQLite through Room; not SQLCipher and not app-encrypted | Not an app encryption feature |
| Android backup | Performed by Android and the user's backup provider; the app neither initiates nor reads it | OS-managed, not app-controlled encryption |
| Android platform | Device storage encryption and app signing/delivery are platform or Play infrastructure | Not an app feature |

Suggested answer: acknowledge US export laws, and if an encryption-specific
question appears, answer **no app-controlled encryption**. Do not claim an
absolute "no encryption" or a specific EAR/ECCN exemption: the app relies on
OS-managed protections, and that legal classification still needs confirmation.

Needs confirmation: the exact Console wording, whether OS-managed backup or disk
encryption is in scope for its export question, and the EAR/ECCN classification.
Resolve this with the Play reviewer or counsel; do not record a definitive
exemption here until then.

## Still requires Play Console action

- Complete the IARC content rating questionnaire and confirm the calculated
  ratings.
- Set the target audience, ads, app access, news, government, health, financial,
  and account-deletion declarations.
- Confirm the privacy policy URL and Data safety answers.
- Complete the US export laws acknowledgement after confirming any
  encryption-specific wording and legal classification.

Re-audit this document before releasing any change that adds network access,
accounts, analytics, ads, purchases, health or financial features, sharing, new
user data, or different backup behavior. The revisit list in
[`data-safety.md`](data-safety.md#revisit-before-shipping-changes) also applies.

## References

- [Play Console declarations overview](https://support.google.com/googleplay/android-developer/answer/9859455)
- [Content rating requirements](https://support.google.com/googleplay/android-developer/answer/9859655)
- [Target audience and content](https://support.google.com/googleplay/android-developer/answer/9867159)
- [Health apps declaration](https://support.google.com/googleplay/android-developer/answer/14738291)
- [Financial features declaration](https://support.google.com/googleplay/android-developer/answer/13849271)
- [Government apps](https://support.google.com/googleplay/android-developer/answer/9514050)
- [News and magazine apps](https://support.google.com/googleplay/android-developer/answer/10523915)
- [Account deletion requirements](https://support.google.com/googleplay/android-developer/answer/13327111)
- [Export compliance](https://support.google.com/googleplay/android-developer/answer/113770)
- `androidApp/src/main/AndroidManifest.xml`
- `androidApp/src/main/res/xml/backup_rules.xml`
- `androidApp/src/main/res/xml/data_extraction_rules.xml`
