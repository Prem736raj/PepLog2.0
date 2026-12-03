# Competitor and user research: PepLog

Research snapshot: 30 November 2026. Competitor listings are developer claims, not independent verification. Reddit comments are individual experiences, not a representative survey. PepLog status describes code inspection, not proof on every device.

Sources: [Shotsy](https://shotsyapp.com/glp-1-tracker/), [Regimen Play listing](https://play.google.com/store/apps/details?id=com.regimen.app), [GLP-1 Tracker: Injection Log](https://play.google.com/store/apps/details?id=com.vismstudio.glp1), [GLP-1 Tracker: Shots & Weight](https://play.google.com/store/apps/details?id=com.ambarstudios.glp1tracker).

## Feature inventory

| # | Feature found in competitor claims | PepLog status / implication |
|---|---|---|
| 1 | Record injection date and time | Present; physical-device verification still needed. |
| 2 | Record amount and unit | Present, including completed amount/unit correction with stock receipts for newly tracked deductions. |
| 3 | Personal/custom names | Present in quick setup and manual logging. |
| 4 | Multiple schedules | Present; safety and reminder delivery need testing. |
| 5 | Daily schedule | Present. |
| 6 | Weekly schedule | Present. |
| 7 | Selected weekdays | Present. |
| 8 | Every X days / fractional-week interval | Not in quick setup; do not claim equivalent scheduling. |
| 9 | On/off cycles | Advanced protocol code exists; verify end to end. |
| 10 | Different amounts by day/time | No verified general support. |
| 11 | Reminder before a scheduled time | Background checker uses an approximate window; configurable lead time not verified. |
| 12 | Notification status and test | Present in More; test does not guarantee future delivery. |
| 13 | Snooze/continued reminders | Not verified as implemented. |
| 14 | Lock-screen privacy | Reminder uses private visibility; verify on devices. |
| 15 | Home-screen next-shot widget | Not present in launch app. |
| 16 | Injection site record | Present. |
| 17 | Site rotation and prior sites | Site module exists; verify actual linkage to dose records. |
| 18 | Custom injection-site labels | Free-text logging exists; dedicated configurable site list not verified. |
| 19 | Site history in the dose record | History now displays recorded site; test with sample data. |
| 20 | Past-dose entry | Manual log has date/time entry; test edge cases. |
| 21 | Edit recorded date, site and notes | Present; amount editing, undo and deletion now reconcile recorded stock changes. Old entries without receipts need manual stock review. |
| 22 | Search dose history | Added in this change for names, site and notes. |
| 23 | Symptom recording with severity and notes | Progress module has symptom logging; inspect/test workflow. |
| 24 | Weight records and trend | Progress/body metrics exist; verify chart and units. |
| 25 | Weight and dose changes on one timeline | Not verified. |
| 26 | Symptom trends alongside injection dates | Not verified; avoid implying causation. |
| 27 | Body measurements | Present for weight, body fat, muscle and waist. |
| 28 | Private progress photos | Present; portable photo restore needs device testing. |
| 29 | Photo comparison | Module exists; verify in release app. |
| 30 | Inventory and expiry | Present; actual vial usage reconciliation needs testing. |
| 31 | Low-stock notification | Inventory notification code exists; test delivery. |
| 32 | Dose-count/pen tracking | No verified equivalent to individual pen counts. |
| 33 | CSV / JSON exports | Present; confirm a round trip and remember JSON excludes photo entries. |
| 34 | PDF summary | Present; validate content and sharing. |
| 35 | Backup including photos | ZIP export/restore present; legacy and device tests outstanding. |
| 36 | Device credential app lock | Present; verify locked and unlocked paths on device. |
| 37 | No account, offline local records | Current architecture; verify airplane-mode flow. |
| 38 | Health Connect | Deliberately disconnected for current launch; do not re-enable without purpose and policy review. |
| 39 | Concentration / medication-level estimates | Deliberately hidden for current launch; not a measured drug level or a dosing recommendation. |
| 40 | Protein and water goals | No verified equivalent. |
| 41 | Maintenance weight range | No verified equivalent. |
| 42 | Import from other tracking apps | No verified third-party import; PepLog backup restore is not a universal importer. |
| 43 | Localization | No verified broad localization. |
| 44 | Long-term schedule renewal | Reminder work now renews a rolling year while retaining recurrence anchors, explicit ends and deleted occurrences. Device delivery verification remains required. |

## Actual feedback observed

- A [Regimen Play reviewer](https://play.google.com/store/apps/details?id=com.regimen.app) reported that a network connection was required and was unhappy about offline access. This is one report, not evidence of every user's experience.
- In a [Zepbound discussion](https://www.reddit.com/r/Zepbound/comments/1wz5iup/best_tracking_apps/), one commenter liked combining shots, sites, symptoms and weight but criticized small and overlapping chart labels. Another commenter identifying as an app developer recommended simple weekly logging and keeping basic features accessible; their product perspective is not independent research.
- In a [Mounjaro discussion](https://www.reddit.com/r/Mounjaro/comments/1ukioek/tracking_apps_which_one_and_how_many/), one user requested more or custom injection sites and described waiting for Android features. A developer also participated in that discussion.
- In a [MounjaroUK discussion](https://www.reddit.com/r/mounjarouk/comments/1t7a7sz/thank_you_mounjarouk_you_told_us_what_was_missing/), a developer summarized requests including flexible intervals, symptom tracking, maintenance ranges and imports; a commenter reported unrelated injections being counted in another injection sequence. These are leads for testing, not prevalence estimates.
- In an [app-tracking discussion](https://www.reddit.com/r/Zepbound/comments/1xpuxtk/app_tracking/), users mentioned shot placement, weight, symptoms, inventory and import. In a separate [privacy discussion](https://www.reddit.com/r/Mounjaro/comments/1prwrn6/what_tracker_do_you_use/), one person preferred a text document to giving health information to a data collector.

## Priorities, based on judgment

1. Fix the one-year schedule horizon, verify reminder delivery and add safe corrections/undo with inventory reconciliation.
2. Make the weekly workflow fast: date, amount, site and optional note, then easy access to the record.
3. Connect optional weight/symptom records with dates without claiming an injection caused an outcome; make charts readable at large text sizes.
4. Verify backup and restore, particularly upgrades and photo archives, before adding import from other apps.
5. Consider a privacy-preserving next-reminder widget after schedule reliability is resolved. Do not implement cloud sync, medication-level estimates or treatment advice merely because competitors advertise them.
