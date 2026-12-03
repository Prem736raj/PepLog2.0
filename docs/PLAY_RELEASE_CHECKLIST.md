# PepLog Play release checklist

## Completed in the repository

- All PepLog features are free. There is no Play Billing dependency, subscription state, paywall, purchase flow, billing permission, or billing-only network configuration.
- Optional App lock delegates authentication to the Android device credential and enables secure-window protection.
- First-use setup can create a local protocol, compound and daily or weekday schedule in one transaction.
- Backup restoration and Room migrations require tests with populated legacy data; a successful build alone does not verify them.
- Rerun `test`, `:app:assembleDebug` and `:app:lintDebug` before publishing. Release packaging requires configured signing.

## Owner actions before publishing

- Verify the rolling schedule renewal on devices beyond year one; it must preserve original weekdays/cycles, end dates and deleted occurrences.
- Create or select the permanent release keystore. Copy `keystore.properties.template` to the ignored `keystore.properties`, fill it locally, and never commit the file or its passwords. Verify the final application ID and signing certificate in Play Console.
- Enter `https://prem736raj.github.io/PepLog2.0/` as the privacy-policy URL in Play Console. The policy is published with the owner-provided contact `developeraisteps@gmail.com`; HTTP 200 and equality with the shipped copy were verified again on 3 December 2026. Keep the hosted page synchronized with `docs/privacy/index.html` and `app/src/main/assets/privacy_policy.html` when either changes.
- The hosted policy's source is `index.html` on the dedicated `privacy-policy-2026-12-01` branch. Editing a local HTML file or the master branch alone does not update that page.
- Prepare the Play listing assets, screenshots, support URL, app category, age/content rating, and store description. Lead with private local records, reminders, inventory, and export/restore; do not make treatment, efficacy, or dosing claims.
- Complete the Data Safety and health app declarations from the actual release build, including local records, notifications and user-requested exports. Confirm the answers again after any SDK or data-handling change.
- Complete Organization account identity verification/D-U-N-S requirements. Review `PLAY_STORE_READINESS.md` and use the factual draft in `PLAY_STORE_LISTING.md`, including the medical disclaimer and consultation reminder.
- Verify the merged release manifest does not declare Health Connect permissions for this launch and review the notification permission rationale.
- Build a signed AAB and verify it with Play Console's internal testing track. Confirm the release contains no billing permission or payment UI.

## Physical-device gate

Test at least one low-end and one recent Android device across supported API levels. Cover fresh install, upgrade from a populated older database, offline use, denied/granted notifications, reminder delivery, app lock cancel/success, screenshot protection, photo export/restore, rotation, process death, and back navigation. Use `docs/BETA_TEST_SCRIPT.md` with sample data.
