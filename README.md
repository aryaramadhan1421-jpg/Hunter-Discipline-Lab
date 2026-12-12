# Hunter Discipline Lab V2.1 — Restriction Upgrade

Standalone Android experiment; not a SYSTEM RPG update. Package `id.aryastudio.disciplinelab`, versionCode 2. Offline. No Accessibility Service, internet permission, or automatic restart. Keep Play Protect enabled.

## Install / build
- Existing Hunter-Discipline-Lab repository: upload the `app` and `tests` folders from the incremental ZIP to the repository root (replace changed files). Existing working workflow is sufficient. The full source ZIP also includes the corrected workflow (`packages: platform-tools`) for new repositories.
- Commit changes. Run Actions > Build Hunter Discipline Lab APK, if not automatically triggered. Download APK artifact after a successful build. Artifact may retain its V2 label if existing workflow is reused; app version is 2.1.0-lab2.
- GitHub-hosted debug builds may use different signing keys between runs. If Android refuses an update due to a signature conflict, uninstall only Hunter Discipline Lab (its selection/preferences will be lost), not SYSTEM RPG. Do not disable Play Protect.

## Modes
- Normal: confirm to stop without countdown.
- Flex: one temporary access window, at most five minutes (never beyond session end); resume early if desired. Ordinary early exit requires 10 seconds of reflection.
- Strict: ordinary early exit requires 60 seconds of reflection plus typing `I choose to end my focus session.` exactly. Countdown runs on elapsed realtime and is validated by the service, not just UI. No ordinary temporary access.
- Emergency unlock remains immediate for every mode via activity, overlay and notification. Android settings and system controls remain accessible. A user can always stop the app or revoke permissions; this is a voluntary focus tool, not tamper-proof device management.
- All mode and selection settings are fixed for the duration of the active session (including Normal). This is deliberate in this experiment; no editing live session targets yet.

## Test plan
1. Open the app, allow usage access, overlay and notifications only if you trust the app. The readiness card explains missing permissions. No new sensitive permissions compared with V2.
2. Pick one nonessential user-installed app; verify original icon, search and selection count, Save toast and selection after restart.
3. Start a 1-minute Normal session. Open the selected app, return Home and reopen. Verify blocker shows, timer works, emergency unlock works and automatic end releases overlay. Verify a nonselected app and phone/settings still work.
4. Start 5-minute Flex, test early exit countdown then cancel. Test one break (use a longer session for a full 5-minute break), early resume, and no second break.
5. Start 5-minute Strict, request exit, verify wrong phrase and early confirmation do not work, then wait 60 seconds and enter exact phrase. Test notification Controls and emergency unlock separately.
6. Compare 400 and 250 ms detection using the same app, and check battery usage on Android after comparable sessions. Polling slows to 1200 ms while screen is off/locked. Usage Access observes after launch; a brief flash remains possible. These are polling intervals, not guaranteed response times.
7. Check English, Indonesian and Japanese main controls, picker, and overlay. Technical diagnostics and the confirmation sentence remain English in some cases; localization is not fully polished. Check small screen and large font.
8. Confirm screen lock, app switch, expiration, permission revocation and service stop safely remove overlay. If blocked unexpectedly, use emergency unlock or Android app settings.

## Verification
`bash tests/run.sh` — 30/30 pure Java rule checks (mode, duration, exit eligibility, temporary access, safe target logic). Android SDK is not available locally; APK build, Android lint, UI layout, overlay behavior, latency and battery consumption are not yet verified on device. No claim that Play Protect will accept every build. Existing V2 behavior was reported working on Vivo Y29; V2.1 still needs testing.
