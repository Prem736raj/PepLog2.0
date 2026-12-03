# Reliability work

Scope: local scheduling, stock-corrected dose changes, backup compatibility, crash-error handling, privacy contact, ASO research and the owner's subsequent request to remove the previous developer name. Application ID and Kotlin namespace are now `com.peplog.app`; the displayed app name remains PepLog.

Planning decision: deep; dependency-level inspection; transaction and integration verification; single agent. Reasons: schema migration, shared repository behavior, background work, old records and backups.

Decisions:

- Use a shared bounded schedule generator and renew from background reminder work; preserve the original recurrence anchor and stop at explicit end dates.
- Save exact applied vial changes in the same Room transaction as the dose transition. Refund the recorded change before edits, undo or deletion. Do not infer legacy stock changes.
- Preserve deleted occurrences so periodic renewal does not recreate them; include both bookkeeping tables in backup format 2. Continue accepting format 1.
- Replace dose/protocol REPLACE writes with upsert so updating parent records does not cascade-delete child history.
- Publish a standalone policy with the owner-provided email on a dedicated GitHub Pages branch. Public URL: `https://prem736raj.github.io/PepLog2.0/`; HTTP 200 and exact byte equality with the app copy verified on 1 December 2026. Publication left the master branch unchanged.
- Rename source packages, module namespaces, Hilt/Room references, schema asset folder and shrinker rules together. The new application ID has separate Android storage; preserve backup compatibility for moving records.
- Runtime logs exposed missing assisted worker factories: `NoSuchMethodException` while WorkManager tried to construct `DoseReminderWorker`. The app and analytics module incorrectly used the runtime `hilt-work` artifact as a KSP processor, and worker-owning feature modules omitted the AndroidX processor. Use `androidx.hilt:hilt-compiler` in every worker-owning module and verify real execution after rebuilding.

Required verification:

Completed results are recorded in `docs/RELIABILITY_VERIFICATION.md`: full unit tests, lint, assembly, nine Android database tests, the sample UI flow, and successful reminder/inventory worker execution. The real-phone checklist remains in `docs/BETA_TEST_SCRIPT.md`.

- Generator regression tests beyond year one and bounded explicit ends.
- Room migration 7 → 8 with existing records.
- Transaction tests for duplicate completion, amount edit, undo, delete, legacy records, insufficient stock, and a large history.
- Restore round trip preserving correction receipts and exclusions, plus rejection before mutation for invalid receipts.
- Full unit-test task, app lint and debug assembly; record the actual result, including failures.
- Emulator checks for dose correction and status actions. Physical-device and manufacturer-specific reminder delivery remain separate checks.
- Verify generated factory bindings for all active workers and observe the actual dose reminder worker report success on Android. A successful notification test button alone is insufficient.
