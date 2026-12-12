# Hunter Discipline V3.0 — Unified Edition (test candidate)

Standalone Android project derived from Lab V2.1; local WebView UI uses the approved prototype's Midnight Hunter tokens. No SYSTEM RPG source is changed. App ID `id.aryastudio.hunterdiscipline` is intentionally different from the Lab; do not run two restriction services at the same time. No INTERNET permission, remote assets, accessibility service, or device administration. All stats are device-local. Android permissions remain under user control.

## Build in existing Hunter-Discipline-Lab repo
Upload the contents of this source ZIP (not the outer folder or ZIP). Replace `app`, `tests`, and root Gradle files. The existing fixed workflow can build it. The included `.github/workflows/build-apk.yml` keeps `packages: platform-tools` to avoid the old SDK tools error. If browser upload omits `.github`, keep the previously working workflow (artifact name may still say Lab). Actions -> successful build -> Artifacts -> extract app-debug.apk. Debug signing keys can change between runners; this is a separate test app, do not uninstall SYSTEM RPG.

## Functional implementation and limits
- Android UsageEvents estimates foreground app duration and launches (not exact device screen time); periods today/7/30 days reflect only available event history. Missing/old history, split-screen and overlay time can affect totals. A daily limit uses the same estimate, refreshed asynchronously approximately every 15 seconds, not an exact enforced deadline. No long-term daily summaries yet; clear local history clears encounter counters, not Android's own history.
- Daily per-app/group, schedule with selected weekdays/overnight intervals, instant rules. Strictest applicable rule wins; other matching rules continue to apply. Flex has one five-minute break per local day (instant: once per session), Normal simple confirmation, Flex/Strict typed confirmation. Emergency release remains available in Settings. No countdown before exit.
- User selects eligible launcher apps; protected/system apps (including preinstalled system apps) excluded in this candidate. Notification permission required for restriction; usage analytics uses Usage Access alone. Permission guidance is text; Android handles biometric verification. Feature switches, consent and OS permission management remain independent.
- Native overlay is opaque over app content, with actual icon, reason/time, Home and controls; Android status/navigation/security surfaces stay accessible. SFX is a short Android tone with cooldown and silent/DND/music checks, not a custom RPG asset yet.
- Service only starts for enabled rules after explicit user action; screen-off pauses polling, scheduled inactive periods check approximately every 15 seconds while screen on; screen-on resumes checks. Android may stop the service; resume manually from dashboard. No automatic restart after reboot/force stop yet. Battery and detection latency not measured. Permission revocation checked while service polls or app resumes. No battery exemption requested.
- English UI with selected ID/JA strings and localized exit phrases; full translation and native overlay light-theme parity remain TODO. Icons are real Android app icons; no fake sample data in production. Standalone WebView UI is local and navigation/network restricted.

## Integration seams (not a drop-in integration yet)
- `RuleMath`: pure Java scheduling, quotas and exit validation.
- `DisciplineStore`: local persistence + rule schema (`id`, `name`, `type`, `mode`, `minutes`, `apps`, `group`, `start/end`, `mask`, `until`, `enabled`, break state).
- `UsageReader`: Android usage-event adapter.
- `DeviceAccess`: OS authorization and launcher app enumeration.
- `SealService`: native overlay/foreground service, currently calls the standalone activity for controls; replace host routing on integration.
- `Sounds`: Android audio feedback; later map to existing SYSTEM RPG SFX preference and assets.
- `MainActivity.Bridge`: local UI host adapter; assets/index.html carries prototype styling. Move bridge into RPG's existing Android host, map permission flow, native settings, theme and navigation, re-test app ID/signing, lifecycle and service together. No Focus Dungeon changes.

## Verification
`bash tests/run.sh`: 25/25 pure Java rule tests. JS syntax checked via Node. Browser UI smoke test with mocked Android bridge at 360 px (intro, permissions, app selection, strict rule save, analytics period, app detail): passed. No Android SDK available in authoring environment: Gradle compile/lint, APK installation, Android overlay runtime, accuracy, battery, localization and all-theme regression remain unverified. Treat as a test candidate, not production release.

## Suggested test order
1. Install with Play Protect active, no other restriction service enabled. Open without granting anything.
2. Grant only Usage Access and view actual stats; compare an eligible app with Digital Wellbeing. Check history availability.
3. Grant Overlay and Notifications; start a one-minute Normal instant rule with one nonessential app. Test Home and automatic expiry.
4. Verify Flex and Strict, text confirmation, emergency exit and overlapping rules.
5. Test daily and group limits, schedule across midnight, permission revoke, screen lock/unlock and service interruption. Check battery over comparable use patterns before integration.
