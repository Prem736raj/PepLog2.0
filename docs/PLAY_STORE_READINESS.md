# Cleanup and Play readiness — 3 December 2026

This review covers the source, local build and an API 36 emulator. Play Console declarations, account verification and actual store approval cannot be verified from this folder. Completed verification results and remaining release gates are recorded below.

## Removed code

- Four disconnected modules: `feature:calculator`, `feature:encyclopedia`, `feature:pkcurves`, `feature:health`. The app had no dependency on them and no destination for their screens. Removed their includes, obsolete routes, unused assets and library aliases.
- Unread compound/reference JSON catalogs, generic base ViewModel/state/event scaffolding, unused UI wrappers and Android template tests/resources.
- Startup tamper diagnostics whose results had no consumer or enforcement, plus unused certificate-hash configuration. Device-credential App lock remains.
- Repository/DAO APIs used only by the retired features. Health and calculator storage/backup fields remain for old records. No table, migration, schema file or existing app data was deleted; Room remains version 8.
- Generic lab reference ranges, efficacy descriptions and automatic Low/High/Optimal classification. These ranges did not account for a changed unit or the user's age/lab context. Lab-name shortcuts, entered values, units and history remain.

Deleted source files totaled 65, including the four dormant modules and an unused site-ranking engine. Removed its unreachable suggestion card, unused state and background calculations too. Empty directories may remain on disk. Generated build output is not application source.

## Reliability and UX fixes

- Volume corrections now change volume and status together using the latest stored vial. Correcting an EMPTY vial to a positive volume restores IN_USE while preserving other fields.
- Inventory, site-record, compound-removal and App lock setting failures now show an error instead of escaping from a save coroutine. Repeated concurrent inventory/site actions are guarded.
- A failed derived-report refresh no longer makes a successfully committed protocol or metric save throw a failure. Nightly report refresh can retry derived calculations later.
- In use counts follow the same condition as the corresponding list filter.
- Dilution entry starts blank and records the user's input; removed unused syringe-conversion and guessed shelf-life calculations. Expiry remains the user's recorded expiry.
- Site-history age labels now describe whole elapsed days. They do not assess tissue healing. Records older than 90 days still inform the last-used status. Removed unused site-ranking suggestions entirely; the site map and recorded history remain.
- Legal-page email/web links open through appropriate Android apps with a fallback message when no handler exists. The local WebView disables JavaScript/content access and is released on exit.
- The legal WebView accounts for the navigation bar so the final contact line can be read and tapped above Android's buttons.
- Device-credential results unlock only while the device still has a secure screen lock.
- README and listing draft now describe the features actually shipped.

## Play requirements checked against current official sources

| Area | Finding / action |
| --- | --- |
| Target API | The app targets API 36. New phone apps and updates require at least API 36 from 31 August 2026. [Google requirement](https://support.google.com/googleplay/android-developer/answer/11926878). |
| Health functionality | A personal injection logbook is still health-related. Complete the Health apps declaration. Use accurate health wording and the non-medical-device disclaimer in `PLAY_STORE_LISTING.md`; a disclaimer does not override actual medical functionality. Avoid treatment claims and substance promotion. [Health policy](https://support.google.com/googleplay/android-developer/answer/16679511). |
| Account | Complete Organization verification, including the required organization identity details/D-U-N-S number. This cannot be confirmed from source. [Account requirements](https://support.google.com/googleplay/android-developer/answer/13634885). |
| Permissions | Source requests notifications only; Health Connect is absent. Recheck the merged manifest of the final release for library-added permissions. Use the system photo picker and backup picker; broad photo/storage access is unnecessary. |
| Privacy | In-app policy has the supplied support address and no publication placeholders. Public URL: https://prem736raj.github.io/PepLog2.0/ . Keep hosted and shipped copies synchronized. |
| Data Safety | No application server, account, telemetry SDK or automatic export upload found. Google excludes device-only processing from collection; user-requested sharing has specific exceptions. Assess the exact export flow against those exceptions rather than blindly copying a scanner's suggested collected-data list. [Data Safety definitions](https://support.google.com/googleplay/android-developer/answer/10787469). |
| Device security | App lock is an access gate using Android credentials, not custom database encryption. Shared backups are sensitive and are not covered by the app lock. |
| 16 KB compatibility | The debug APK's four 64-bit native libraries passed LOAD/RELRO alignment checks, and the APK passed `zipalign -c -P 16 4`. Runtime testing on a 16 KB device and checking the final Play-delivered artifact remain release checks. [Android guidance](https://developer.android.com/guide/practices/page-sizes). |
| Listing | `PLAY_STORE_LISTING.md` is a factual draft, not a submitted listing. Use sample records in screenshots, declare the actual age audience/content rating, and do not advertise retired features. |
| Name | Existing `ASO_NAME_RESEARCH.md` records a same-category PepLog name collision. Keep this as an unresolved branding decision before publication; public package search cannot establish reservation or trademark rights. No branding/package change was made in this cleanup. |

## Remaining release gates

1. Keep the local build/test/lint checks below passing for the release candidate. They passed for this cleanup.
2. Run `BETA_TEST_SCRIPT.md` on at least a low-memory phone and a recent phone, including Android 9 support, denied notifications, real scheduled delivery, reboot/battery restrictions, populated upgrades, stock corrections and photo backup/restore. Emulator tests do not establish reliability on every manufacturer.
3. Review the signed internal-track build: release shrinking, startup, background worker creation, App lock, photos and exports. Run Play's pre-launch report and address actual failures.
4. Complete the Organization identity, Health declaration, Data Safety, content rating, target audience and listing fields in Play Console. The automated policy scan cannot compare unpublished Console answers.
5. Decide the final display name after checking the known collision; then align screenshots, legal pages and listing. Changing an already-used application ID creates a separate installation and requires an export/restore path.

## Improvements after the release gates

- Let a fresh user create an inventory name inline instead of first creating a name through the plan/log workflow.
- Provide retry states for failed database reads across every screen; the write failures fixed here do not prove all read/storage failures are handled.
- Measure large-history scrolling and report speed on a real low-memory device before attempting performance rewrites.
- Add translations and accessibility improvements based on actual testing and user feedback. Add further features only when users demonstrate a missing weekly workflow.

## Verification

The full Gradle run completed successfully in 22m 1s after an interrupted earlier run. A final rerun after the site-history cleanup also passed in 54s. Commands: `test :app:lintDebug :app:assembleDebug :core:database:assembleDebugAndroidTest :core:backup:assembleDebugAndroidTest`, one worker, 1 GB Gradle heap, Kotlin compilation in process.

| Module | Distinct unit methods | Passed debug + release executions | Android tests passed on API 36 emulator |
| --- | ---: | ---: | ---: |
| core:backup | 4 | 8 | 1 |
| core:database | 2 | 4 | 10 |
| core:datastore | 6 | 12 | 0 |
| feature:log | 7 | 14 | 0 |
| feature:onboarding | 3 | 6 | 0 |
| feature:protocol | 10 | 20 | 0 |
| **Total** | **32** | **64** | **11** |

No failures, errors or skipped unit tests. The other included modules (`app`, `core:analytics`, `core:common`, `core:model`, `core:ui`, `feature:dashboard`, `feature:injection`, `feature:inventory`, `feature:progress`, `feature:reports`, `feature:settings`) have no unit-test methods of their own. Common decimal and weight helpers are exercised by feature tests. No code-coverage percentage was measured, and the removed Android template assertion was not meaningful screen coverage.

- Lint: **0 errors, 28 warnings** (20 dependency notices, 3 AGP notices, 3 direct-log warnings inside logging code, 1 redundant label, 1 old SDK guard). No unused-resource warnings. Dependency updates require a separate tested change; direct Android Log calls in the Timber tree avoid recursion.
- Room schema: all five exported JSON files remained byte-identical after code generation. No database migration/version change.
- API 36 emulator: all 10 database tests and 1 backup test passed, including both new regressions. App cold start returned `Status: ok`; onboarding, Today and More rendered. Dose and inventory workers returned SUCCESS. The nightly analytics job was scheduled, but its actual timed execution was not established by this smoke check.
- Public policy returned HTTP 200 and matched both local copies byte for byte. SHA256: `a22d6f42922b2d96f62f00898d967ac9e0c09992e4c0a493e2a1a8ecc39f2e8e`.
- Automated Play Policy Insights scan found no active risk in its covered domains; no published listing/Console declarations were available for comparison. Its suggested collected-data list includes user-requested exports and needs the manual Data Safety exception review described above.
- The final legal-page navigation-bar correction passed `:app:assembleDebug :app:lintDebug` in 2m 43s (same 0 errors / 28 warnings). Reinstalled that APK on the API 36 emulator: the entire contact line was visible above three-button navigation; tapping it without an email app showed the fallback message and kept the app open. No fatal app exception was found in the captured smoke-test logs. The unit/database tests above were completed before this isolated layout correction; their code was unchanged.

Evidence is in `.scratch/play_policy_insights_52864705-2216-46a2-a8b7-43558e97fc20/`: `verification.log`, `final-verification.log`, `unit-results.json`, `database-device-tests.log`, `backup-device-tests.log`, `native-alignment.json`, `privacy-verification.txt`, `runtime.log`, `compliance_report.md` and UI captures. Scratch evidence is intentionally ignored by Git.

Local code/build/test verification: **passed**. Store release readiness: **pending real-device/internal-track checks, Console declarations, Organization verification and the known name-collision decision**. This report does not establish that every screen or device is free of bugs.

VERDICT: PASS
