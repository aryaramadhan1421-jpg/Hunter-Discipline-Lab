# Hunter Discipline V3.2.1 — UX & Safe Area Polish
Standalone Android source candidate, versionCode 6, same application ID as V3.2. SYSTEM RPG untouched.

## Build
Use existing Hunter-Discipline-Lab repository and GitHub Actions workflow included here; preserve its working signing configuration. Run `gradle :app:assembleDebug :app:lintDebug` with JDK 17, Android SDK 35 and Gradle 8.11.1. Download artifact after successful build. Updating existing installation requires same signing key. No APK compiled in the current environment (Android SDK/Gradle unavailable; download host could not be resolved).

## Changes
- Grouped permissions/preferences/privacy settings. Standalone retains notification permission, language, theme, sound and analytics enable setting; integrated host should supply global settings instead. Manage Categories lives in Digital Awareness, not Settings.
- No sticky period filter. Usage Breakdown and Usage Activity share the selected period, with cached data and scroll/section restoration; app and category details have their own period controls. Daily goal and daily limits always use today's data.
- Stable category colors/icons, expandable members from chart/legend, category detail chart, grouped category management with move-app selection. Categories use local package/category heuristics and user overrides. App picker continues to exclude protected apps; category manager includes visible launcher apps.
- Generic eight-step Android permission guide including overlay and revocation, no device brand. Standalone introduction shows four features and appears once; no permissions requested until needed.
- Activity uses a native FrameLayout content host with system bar/cutout/IME insets on Android 30+ and fitsSystemWindows fallback. Actual navigation bar, gesture and keyboard behavior still needs device testing.
- Existing automatic 30-day local history retention and no background analytics polling; stats remain foreground estimates, not Digital Wellbeing system screen time. No new permissions/libraries. Existing overlay, two restriction levels and SFX retained.

## Verification
`bash tests/run.sh`: 31/31 rule tests, 10/10 timeline tests. `python tests/ui_smoke.py`: Chromium 360px simulated bridge flow including synchronized period buttons and nonzero scroll after switching from activity chart, category details, category management, app details, existing restriction creation/end/disable; no JS errors. Native Android compilation, permission screen, safe area, battery and accuracy not verified. Localization is partial.

## Integration checklist (not performed)
Use a single card matching existing Dungeon Gateway below Shadow Conquest, no stats query or summary before entry. Host navigation/insets/theme/language/SFX and global notifications should be reused, no duplicate settings or standalone intro; add brief optional tutorial callout without opening the module. Adapt JS bridge and Android service registration to host application ID, avoid duplicate insets and monitoring, check permission opt-in and migration (permissions are package-specific). Web cannot use the native Android usage/overlay functions. Verify actual R359 or newer host source and device behavior before merging.

## Prior V3.2 notes
# Hunter Discipline V3.2 — Intuitive Experience Update
Standalone Android test candidate, based on V3.1. Same application ID `id.aryastudio.hunterdiscipline`, versionCode 5. SYSTEM RPG source is unchanged. Keep Play Protect enabled; do not run both versions' restriction services at once.

## Build / update
Extract and upload the full source to Hunter-Discipline-Lab. Replace app, tests and root Gradle files; preserve the working GitHub Actions workflow (included with platform-tools fix). Download the APK from a successful workflow. The same application ID allows updating if the signing key matches. Do not uninstall SYSTEM RPG. V3.2 migrates old Flex rules to Strict when read; no temporary access remains.

## V3.2 changes
- Four dashboard cards with distinct headers: Digital Awareness, Daily Limit, Schedule, Instant Restriction. Each restriction card has its own + action; no extra type selection. App picker has a bounded scrollable list and sticky confirmation.
- Daily goal above analytics period filter; color and percent show under/near/over goal. Sticky period filter, interactive donut/usage graph, top five apps and quick timer shortcut for eligible apps. Other Apps group details; automatic categories based on known packages and Android app category, editable category list (heuristic, not infallible). Granted indicators green, illustrated six-step permission guide with Vivo-style menu names; diagrams, not device screenshots.
- Wheel picker for goal and duration, preset durations, no text input; 0–24 hours, 0–59 min, maximum 24h, no zero on save. Schedule retains native HTML time inputs. Native Android touch behavior not tested.
- Normal and Strict only. Strict phrase EN/ID/JA; NFKC normalization, case/punctuation/space insensitive, up to one insertion/deletion/substitution. No countdown or temporary breaks. End daily for current day, schedule for current occurrence (overnight cycle keyed to start date), instant ends and disappears from active list. Disable and Delete distinct. Active recurring rules must be disabled before editing/deleting. Emergency confirmation scopes to the selected rule, no typing or wait; essential system apps protected. Revoking permissions remains possible via Android.
- Native overlay updated with natural App Restricted title, localized quote rotation, framed icon, time card, return home and controls. Underlying app remains in Recents; overlay is not OS-level app suspension. UI click/select sound uses lightweight Android tones, restriction sounds retained, sound toggle and quiet mode checks. Final custom SYSTEM RPG sound assets not included.
- No new permissions, chart libraries or background analytics service. Existing UsageEvents + local daily summary cache retained; hybrid UsageStats historical aggregation remains a follow-up requiring device validation. Estimates and partial coverage remain labeled. Daily allowance enforcement still uses periodic estimates (~15-second usage refresh), not an exact system timer. Some strings remain English; complete localization and theme QA pending.

## QA performed
`bash tests/run.sh`: 31/31 pure Java rule tests; 10/10 usage timeline tests. Chromium mocked bridge smoke at 360px: permissions, charts and top five, goal wheel, category page, daily creation/group/strict, end and disable, schedule and instant forms. No JS errors and no horizontal overflow on checked pages. Android SDK/Gradle unavailable in authoring environment; APK build, native overlay behavior, exact usage comparison, battery and RAM are not yet verified.

## Integration seams
`RuleMath`, `UsageTimeline`, `UsageReader`, `Categories`, `DisciplineStore`, `DeviceAccess`, `SealService`, `Sounds`, and the local WebView UI remain separate. Adapt host bridge, route, theme, language, SFX and storage namespace in SYSTEM RPG. Android permissions belong to the package and do not transfer automatically. Avoid parallel restriction services. Native capability remains Android-only. Actual SYSTEM RPG integration is not performed or tested. No Focus Dungeon, Shadow Conquest or gameplay changes.
