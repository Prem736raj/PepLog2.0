# PepLog device testing checklist

Use sample records only. For each failure record app version, device, Android version, steps, expected result and actual result. Do not rely on test reminders for real treatment.

## Devices and setup

- Test a low-memory and a recent phone; include Android 9 if available and Android 13 or later for notification permission. Try different manufacturers.
- Test fresh install and upgrade from a populated older installation. Keep a separate backup before upgrading or restoring.
- Test offline, with large text, a comma-decimal keyboard, rotation and dark mode.

The current application ID is `com.peplog.app`. A build with a different application ID installs separately and cannot read the previous app's private storage. When moving from an older package, export a photo-inclusive ZIP in the old app, restore it in the new app, compare the records and photos, and keep the old installation until the comparison passes. Test the v7 → v8 database migration separately with the automated migration fixture or a populated v7 test build using the same application ID.

## First use and schedules

1. Start fresh. Choose **Log an injection**, save a sample name, amount, date and site. Check Today and History after restarting.
2. On another fresh install choose **Set up a first reminder**. Create daily, weekly and multiple-weekday examples. Check first-date preview and next date, including after the selected time and across midnight.
3. Enter `0.25` and `0,25` separately in dose, inventory and measurement screens; verify the same value is saved. Mixed separators and invalid or empty input must not silently save a different amount.
4. Confirm the one-tap action is hidden for a future-day entry. Log a due entry and tap repeatedly; verify one record and one inventory deduction.
5. Edit the recorded amount, unit, time, site and notes in More → Dose history; check Today after restart. Test invalid amounts, future times and daylight-saving transitions where applicable. Undo a taken entry, record it again, then delete it with confirmation. Check the history and stock after every step.

## Reminders and privacy

6. On Android 13 or later, grant and deny notifications in separate runs. Confirm denial is explained and the rest of the app works. Enable notifications in system settings and check a later reminder.
7. Create a sample schedule with a due reminder, leave the app and let the phone sleep. Repeat with battery restrictions, a reboot and a delayed wake. The **Send test** button checks notification delivery; also verify an actual scheduled alert arrives from background work. WorkManager is inexact; record actual delivery times. Separately check a sample low-stock/expiry alert and the scheduled report refresh.
8. Pause a protocol and disable a compound; confirm pending reminders do not appear. Resume and check the next eligible reminder. Inspect lock-screen privacy.
   Verify automatic renewal beyond the first year on a test device with a sample long-running schedule. Renewal must keep the original weekday/cycle and respect end dates, archived plans and disabled compounds. A deleted occurrence must stay deleted after renewal and restart. WorkManager can run late and does not run while an app is force-stopped; reopen the app after that test.
9. Enable app lock on a phone with a screen lock. Test unlock, cancel, background/foreground, process death, recent-app previews, screenshots and device credential changes.

## Records, inventory and backups

10. Add a sample vial and log a compatible sample dose. Confirm volume changes once, including repeated taps. Edit its amount in mg and mcg, undo, record again and delete; confirm the exact applied volume is refunded once. Exercise IU (no automatic mass conversion), missing concentration, insufficient volume, empty vial, a deleted vial and different compounds. Edit an old completed record without a stock receipt: no guessed refund is allowed; the manual-adjustment explanation must be visible.
11. Export CSV, JSON, PDF and a photo-inclusive ZIP. Restore ZIP on a clean test installation and compare records and photos. Restore JSON separately and confirm it contains no photo entries. After restore, edit/undo/delete a taken record and confirm stock still reconciles; previously deleted scheduled occurrences must stay deleted. Try corrupt, incomplete and oversized backups; existing records must survive a rejected restore. Restore a format-1 backup separately and check the legacy-stock explanation.
12. Verify photos, injection-site records, reports and navigation after restart. Test back, rotation, large text and screen-reader labels. Check the reference library, calculator, PK chart and Health Connect are not presented as launch features.
13. Upgrade a populated v7 database to v8, and separately test supported older versions; verify names, protocols, dose records, inventory and photos. Separately restore a legacy ZIP with photos. Record the starting app/database version and missing data.
14. Load at least 5,000 sample historical records spread across dates. Search, filter, change an amount repeatedly, open reports and restart. Record freezes, crashes and elapsed times; test low storage and process death during save/restore without using real health data.
15. Mark a vial empty, then correct its volume to a positive value. Confirm the status and In use count update; strength, concentration and expiry must stay unchanged. Exercise save failures in inventory, site history, compound deletion and App lock: show an error, keep the dialog/record available where applicable, and allow a retry.
16. Open Privacy and Terms offline. Tap the support email with and without an email app installed. Back out safely; no blank WebView or crash. Confirm site-history colors describe elapsed time and never claim a site has medically healed.

## Reporting

- Mark each step pass, fail or not tested; record notification delays and battery settings.
- Capture crashes and confusing text without including real names, health records, screenshots of private data or backup contents.
- Repeat release-candidate checks using the signed Play internal-test build. Emulator results alone are not enough.
