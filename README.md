# PepLog

<!-- project-tour -->
![PepLog · Kotlin · Hilt · WorkManager](docs/showcase/header.svg)

PepLog is an offline Android logbook for personal injection records, reminders, vial inventory, injection sites and personal health metrics.

PepLog is not a medical device and does not diagnose, treat, cure, or prevent any medical condition. Consult a healthcare professional for medical advice, diagnosis or treatment. Follow your clinician's and product's instructions.

[Watch the walkthrough](https://prem736raj.github.io/#PepLog2.0) · [Background summaries](https://github.com/Prem736raj/PepLog2.0/blob/master/core/analytics/src/main/java/com/peplog/app/core/analytics/worker/AnalyticsRecomputeWorker.kt) · [Portfolio](https://prem736raj.github.io/#PepLog2.0) · [Report a security concern](SECURITY.md)

<img src="https://prem736raj.github.io/assets/PepLog2.0/01-Welcome.png" alt="Welcome" width="23%"> <img src="https://prem736raj.github.io/assets/PepLog2.0/02-Today.png" alt="Today" width="23%"> <img src="https://prem736raj.github.io/assets/PepLog2.0/03-Protocols.png" alt="Protocols" width="23%"> <img src="https://prem736raj.github.io/assets/PepLog2.0/04-Insights.png" alt="Insights" width="23%">

*Android 16 emulator · demonstration data only*

## Try it

Choose **Continue to Today** to explore the dashboard without entering personal information. Check the empty states in **Protocols** and **Insights**.

## How it works

**Local record → Room storage → background summaries → Insights**

A background worker recomputes summaries on a schedule. It retries failures a limited number of times and reports when it cannot finish.

<!-- /project-tour -->

## What the app includes

- Plans with user-entered names, amounts, units, route, schedule times, changes over time, selected weekdays and on/off cycles.
- A rolling schedule with automatic renewal, dose logging and inventory deduction when a compatible recorded concentration is available.
- Idempotent dose completion so repeated taps do not consume the same inventory twice.
- Vial inventory, expiration reminders, lot notes, remaining-volume adjustments, and reconstitution records.
- Injection-site history with user-recorded pain and recovery notes. Time-since-use colors are history, not a healing assessment.
- A local progress area for biomarkers, wellness entries, body metrics, and private progress-photo copies.
- Adherence and personal trend reports computed on the device.
- Local CSV/JSON export, a clinician summary PDF, and a photo-inclusive restore-ready ZIP through Android's system share sheet. PepLog does not upload exports by itself.
- Optional local dose reminders and background inventory checks when notification permission is granted.

## Privacy and security posture

- PepLog has no PepLog-operated account or application server.
- App data is kept in private Android storage and excluded from Android backup extraction by default.
- The app requests notification permission for reminders. It does not connect to Health Connect. This build makes no PepLog network requests and has no cloud-sync integration.
- Exports use Android `FileProvider` URIs rather than exposing filesystem paths.
- Optional App lock uses Android's existing device credential; PepLog never stores a PIN, password, or biometric template. It is an access gate, not a custom database-encryption layer. Treat shared exports as sensitive.
- Every feature is free to use: there are no subscriptions, in-app purchases, ads, or account requirement.
- Privacy policy: https://prem736raj.github.io/PepLog2.0/ ; support: developeraisteps@gmail.com. The same policy is available offline in the app.

## Product positioning

PepLog records what the user entered; it does not choose a dose, treatment or substance. Reminders use Android WorkManager and may arrive late under battery restrictions. They are not safety-critical alarms.

Nine feature modules are active: onboarding, dashboard, protocol, log, inventory, injection, progress, reports and settings. Disconnected calculator, encyclopedia, PK and Health Connect modules were removed. Legacy database tables and backup fields remain so old records can still be restored; the database schema remains version 8.

## Build locally

```text
./gradlew test
./gradlew :app:assembleDebug
```

The app module targets API 36, with a minimum API level of 28. Signed release packaging intentionally fails unless an ignored `keystore.properties` file points to the real release keystore; `packageRelease` is useful for producing an unsigned local inspection APK. Never commit that file or any signing credential.

The application ID is `com.peplog.app`. Before a Play release, complete Organization account verification, health and Data Safety declarations, listing assets and content rating, then verify the signed internal-test build on real devices. See `docs/PLAY_RELEASE_CHECKLIST.md`, `docs/BETA_TEST_SCRIPT.md` and `docs/PLAY_STORE_READINESS.md`.
