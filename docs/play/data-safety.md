# Google Play Data safety declaration

Last audited: December 4, 2026, against commit `a48f259`.

This document records the answers for Google Play's Data safety form and the
evidence behind them. It is repository documentation only: it does not mean the
form has been submitted to or approved by Google Play. Completing the form
requires Play Console access.

## Audit facts

- The Android app declares no `INTERNET` permission. Its only permissions are
  `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`, and
  `FOREGROUND_SERVICE_SPECIAL_USE`, used by the local brew timer. The merged
  debug manifest also has no `INTERNET` permission.
- The brew timer uses a local foreground service and local notifications while
  it runs. Timer state and notification content stay on the device; nothing is
  transmitted.
- The app's data lives in a local Room database in the `shared` module. No app
  code calls a network API, and the separate `server` module is not packaged in
  or called by the Android app. The `server` module exposing a REST API does not
  change this: the Android app has no HTTP client, no server URL, no sync setting,
  and no `INTERNET` permission, so it remains offline and unconnected.
- The app has no accounts, ads, analytics, crash reporting, tracking, or
  third-party sharing SDKs.
- `android:allowBackup="true"` is intentional. `backup_rules.xml` and
  `data_extraction_rules.xml` include only the Room database, for Android Auto
  Backup and device-to-device transfer. Settings are also stored in that
  database.
- Users can delete coffee bags, brew records, and recipes in the app. There is no
  account and no server copy of user data.

## Form answers

| Form question | Answer |
| --- | --- |
| Does your app collect or share any of the required user data types? | **No** |
| Data collected | **None** |
| Data shared | **None** |
| Data processed ephemerally | **None** |
| Is all collected data encrypted in transit? | **N/A** — the app transmits no user data |
| Can users request deletion of their data? | **N/A in the form** — no account or server data; local deletion is described below |
| Prominent disclosure required? | **No** — the app collects no personal or sensitive user data |

When the form's collection answer is **No**, Play Console does not ask the
encryption-in-transit or deletion-request questions. The data-type and purpose
sections also remain empty.

## Android backup is not app collection

Play defines collection as transmitting data from the app off the user's device.
Android Auto Backup is performed by the operating system and the user's Google
account, not by MyCoffee: the app does not initiate, receive, or access the
backup. It is therefore not app collection or sharing for the Data safety form.

It is still off-device storage, so `docs/privacy-policy.md` discloses it. Do not
answer the form's encryption-in-transit question based on Auto Backup; that
question is about transmission by the app. Google handles backup transport and
storage under its own terms.

This distinction depends on the backup remaining OS-managed. If a future change
makes the app upload data itself, or gives the developer access to backups,
treat that as collection and update the form. If Play review disagrees with this
interpretation, record the reviewer's guidance here and update the answers.

## Deletion and account behavior

MyCoffee has no user accounts and no server-side data. Users delete individual
bags, brews, and recipes in the app. Clearing the app's storage in Android
settings or uninstalling the app removes the local database and settings from
that device. A copy may remain in a Google-managed backup until it is removed or
expires under the user's Google account settings. There is no account deletion
request flow because there is no account.

## Revisit before shipping changes

Re-audit this document and the Play Console form before releasing any change
that:

- adds cloud sync or any network transmission, including issue #60;
- adds an account, analytics, crash reporting, advertising, or another SDK;
- adds a user-facing share, export, or upload path;
- changes the backup rules or `android:allowBackup`; or
- adds a new type of user data.

For cloud sync #60 specifically, the backend API can exist without changing the
answers above while the Android app remains offline. The form must declare the
data collected, its purposes, encryption in transit, and the deletion-request
mechanism only when app connectivity is added, and the privacy policy and any
required prominent disclosure must be updated at the same time.

## References

- [Play Data safety guidance](https://support.google.com/googleplay/android-developer/answer/10787469)
- [Live privacy policy](https://yohai109.github.io/MyCoffee/privacy-policy.html)
- `androidApp/src/main/AndroidManifest.xml`
- `androidApp/src/main/res/xml/backup_rules.xml`
- `androidApp/src/main/res/xml/data_extraction_rules.xml`
- `docs/privacy-policy.md`
