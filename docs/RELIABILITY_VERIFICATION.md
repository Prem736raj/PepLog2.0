# Reliability verification — 2 December 2026

Application ID: `com.peplog.app`. Displayed app name: PepLog.

## Completed changes

- Open-ended schedules renew from background reminder work. Renewal keeps the original recurrence anchor, respects end dates and inactive plans, and preserves deleted occurrences.
- Completed records support amount/unit correction, undo and deletion. Exact applied vial changes are saved with the dose in one database transaction and reversed once. Insufficient stock cannot produce an oversized refund.
- Room schema 8 adds stock receipts and deleted-occurrence records. Dose and protocol upserts preserve linked history. Backup format 2 includes both new tables; format 1 remains readable.
- Report calculations group records once, run away from the UI thread and replace summary rows in one transaction. Progress save failures are reported to the user.
- The package, module namespaces, Kotlin imports/source folders, schema folder and shrinker rules use the new identifier. The previous developer label is absent from the inspected project sources and packaged code/resources/assets.
- The privacy and terms contact is `developeraisteps@gmail.com`. The policy is published at [the public policy URL](https://prem736raj.github.io/PepLog2.0/).
- A runtime check exposed broken background-worker construction. The AndroidX Hilt compiler was missing or replaced by the runtime artifact in KSP dependencies. The correct compiler now generates worker factories and registrations for reminders, inventory alerts and report updates. The disconnected Health Connect module remains disconnected.

## Build and unit-test evidence

The final worker-fix run completed:

```text
test :app:lintDebug :app:assembleDebug
BUILD SUCCESSFUL
1344 actionable tasks: 1344 executed
```

Resource settings used on this Windows workstation:

```powershell
$env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
.\gradlew.bat test :app:lintDebug :app:assembleDebug `
  --configure-on-demand --max-workers=1 `
  '-Dorg.gradle.jvmargs=-Xmx1024m -Dfile.encoding=UTF-8' `
  '-Pkotlin.compiler.execution.strategy=in-process' --console=plain
```

- Debug: **43 tests, 0 failures, 0 errors, 0 skipped**.
- Release: **43 tests, 0 failures, 0 errors, 0 skipped**.
- Total: **86 executions of 43 distinct test methods**.
- Lint: **0 errors, 36 warnings**. Warnings concern dependency/tool versions, logging, an obsolete SDK check and unused resources.
- Debug assembly: passed. The packaged application ID and launch activity were checked.

### Unit-test counts by module

Zero means that module has no dedicated unit-test executions; these counts are not a code-coverage percentage.

| Module | Debug | Release |
|---|---:|---:|
| app | 1 | 1 |
| core:ui | 0 | 0 |
| core:database | 2 | 2 |
| core:common | 0 | 0 |
| core:model | 0 | 0 |
| core:datastore | 6 | 6 |
| core:backup | 4 | 4 |
| core:analytics | 0 | 0 |
| feature:dashboard | 0 | 0 |
| feature:protocol | 10 | 10 |
| feature:log | 7 | 7 |
| feature:calculator | 0 | 0 |
| feature:encyclopedia | 7 | 7 |
| feature:pkcurves | 3 | 3 |
| feature:injection | 0 | 0 |
| feature:inventory | 0 | 0 |
| feature:progress | 0 | 0 |
| feature:health | 0 | 0 |
| feature:reports | 0 | 0 |
| feature:settings | 0 | 0 |
| feature:onboarding | 3 | 3 |

## Android database tests

Device: Android 16 / API 36 emulator, `DevicePulse_API36`. Test data was isolated in the two library test packages.

```text
core.database.RecordMigrationTest: .
core.database.RecordReliabilityTest: .......
Time: 30.198
OK (8 tests)

core.backup.CorrectionRestoreTest: .
Time: 1.49
OK (1 test)
```

The nine tests covered:

1. Schema 7 → 8 with an existing completed dose and vial.
2. Amount correction, undo, recording again and repeated deletion with exact stock reversal.
3. Eight concurrent completion attempts deducting stock once.
4. Insufficient volume and mg/IU/mcg corrections without inventing stock or an IU conversion.
5. An initially recorded IU entry later corrected explicitly to a mass unit.
6. Legacy completed entries without stock receipts.
7. Renewal beyond two years, repeated renewal, deleted occurrences and archived plans.
8. 5,000 historical records and 20 repeated amount corrections.
9. Export/restore preserving receipts and exclusions, followed by refund and rejection of an invalid restore before data replacement.

The first test-package launch failed because the test runner was not packaged. Both modules now explicitly include it; the rebuilt packages passed the tests above.

## App smoke checks

Observed using sample records in the emulator:

- Fresh introduction → manual record → Today → More → History.
- Corrected the amount using comma input `2,5`, changed the unit and observed `2.5 mg` in history.
- Force-stopped and reopened the app; the corrected record remained saved.
- Confirmed undo; history showed `PENDING` and the Manage action.
- Confirmed deletion; history showed the empty state.
- Notification-disabled status was explained in More.
- After installing the worker fix, the app launched successfully and WorkManager reported:

```text
Worker result SUCCESS ... InventoryNotificationWorker
Worker result SUCCESS ... DoseReminderWorker
Worker result SUCCESS ... DoseReminderWorker
```

The generated debug and release application graphs contain all three active worker registrations, including `AnalyticsRecomputeWorker`. Nightly timing and actual notification delivery under device battery restrictions remain device checks.

The emulator displayed a System UI wait dialog during an earlier cold boot. Smoke checks continued after dismissing it; emulator startup times are not handset performance measurements.

## Privacy publication

The hosted page returned HTTP 200. Its bytes matched both the local HTML and the policy packaged in the final APK.

```text
SHA-256: a22d6f42922b2d96f62f00898d967ac9e0c09992e4c0a493e2a1a8ecc39f2e8e
```

Hosted source: `index.html` on `privacy-policy-2026-12-01`. Publication left the repository's master branch unchanged. App source changes are in this local workspace.

## Remaining device checks and limits

Use `docs/BETA_TEST_SCRIPT.md` for the real-phone checklist, especially notification permission, sleep/battery restrictions, reboot, large text, photo archives, low storage and interrupted saves/restores. Automated checks and an emulator smoke flow do not cover every screen or handset.

- Old records have no original stock receipt. Their doses can be corrected, but inventory may need manual adjustment. A deleted original vial cannot receive an automatic refund.
- IU has no universal mass conversion. IU entries do not automatically deduct a calculated mass or volume.
- The new application ID installs separately. Export from the previous installation and restore into the new one; keep the previous installation until records and photos have been compared.
- Public name searches do not reserve Play packages or establish trademark clearance. See `docs/ASO_NAME_RESEARCH.md` for the dated findings and candidates.

VERDICT: PASS
