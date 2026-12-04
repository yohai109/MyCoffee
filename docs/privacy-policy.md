# MyCoffee Privacy Policy

**Effective date:** December 4, 2026

MyCoffee is a coffee inventory and brewing journal. This policy explains what
information the app stores, where it is stored, and the choices you have.

## Information stored on your device

MyCoffee stores the information you enter so it can show it back to you:

- **Coffee inventory:** coffee name, roaster, roast date, open and finish dates,
  bag state, bag size, optional remaining weight, rating, origin, process,
  tasting notes, altitude, and species.
- **Brew records:** the related coffee, brew date, brew method, dose, brew time,
  yield, and any notes, tasting notes, tags, or observations you add.
- **Brew recipes:** recipe name, brew method, dose, yield, brew time, water
  temperature, and notes.
- **Settings:** unit preference, default bag size, theme preference, default
  brew method, and default brew recipe values.

MyCoffee does not ask for your name, email address, contacts, location, or
account credentials. It does not collect device identifiers, usage analytics,
crash reports, or advertising data.

## How your information is used

Your information is used only to provide the app's features: showing your
coffee shelf, keeping a brew journal, remembering recipes and settings, and
calculating the summaries shown in the app. All processing happens locally on
your device.

## Timer notifications

The Android brew timer can keep running while the app is in the background or
the screen is locked. While it runs, MyCoffee uses an Android foreground service
and a local notification showing the remaining time. When the timer finishes,
the app posts a local completion notification. These notifications are generated
on your device. Timer state and notification content are not sent anywhere, and
the app still does not request the Android `INTERNET` permission.

If you deny the Android notification permission, the timer still runs in the app,
but Android will not show the running or completion notifications.

## No server transmission

MyCoffee does not send your coffee, brew, recipe, or settings data to a server
operated by the developer or to any third party. The Android app does not
request the Android `INTERNET` permission, and it does not use the project's
separate server module. The repository also contains a separate, self-hosted
server module, but the app does not connect to it or configure it. The app has
no user accounts and no cloud sync service.

## Android backups

The Android app declares `android:allowBackup="true"`. Its backup rules include
only the app's local database, which holds your coffee, brew, recipe, and
settings data. If Android backup is enabled on your device and in your Google
account, Android may include that database in a system backup and restore it
through Android Auto Backup. Android may also transfer it directly to a new
device during device-to-device setup. Cloud backups may be stored by Google as
part of Android Auto Backup and are governed by Google's terms and your backup
settings. The developer does not control, receive, or access those backups.

You can prevent Android from backing up MyCoffee's data by turning off Android
backup for your device, or for MyCoffee specifically if your device offers that
setting. You can also remove local data by clearing the app's storage or
uninstalling the app. Copies already held in a Google backup are managed
through your Google account and may need to be removed there.

## No analytics, ads, accounts, or third-party sharing

MyCoffee does not include analytics, advertising, tracking, crash-reporting, or
account systems. The developer does not sell, rent, or share your information
with third parties. The only exception is the Android system backup described
above, which is performed by Android and your backup provider under their own
terms.

## Deleting your information

You can delete individual coffee bags, brew records, and recipes in the app.
Clearing MyCoffee's storage in Android settings or uninstalling the app removes
the local database and settings from that device. If Android backup is enabled,
a copy may remain in your Google backup until it is removed or expires under
your Google account settings.

## Changes to this policy

If this policy changes, the updated policy will be published at this URL with a
new effective date.

## Contact

For privacy questions about MyCoffee, contact:

**Yohai Knaani**  
[yohai109@gmail.com](mailto:yohai109@gmail.com)
