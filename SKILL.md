# Muse Launcher Pack: Muse's home-screen front door to Muse

- **v5.5.0 (versionCode 57) Shizuku optional boost tier, 2026-12-22:** suite-wide rollout (Jonathan approved), Device Assistance v1.57.0 reference pattern. Verdict for this app: detection and status only, plus one narrow ping verb. Shell identity gains a launcher front door nothing honest (actions are intents, RemoteViews, QS tiles, user-granted calendar and Health Connect reads; shell-granting its own calendar or health access would bypass the user-grant design). Quiet "Shizuku boost (optional)" row in the setup wizard, one-tap grant REQUEST button only when Shizuku is installed and running but ungranted (never self-grant, no nag when absent, fully works without Shizuku), "Verify boost" ping through `BoostUserService` when granted (result names `lane=shizuku`), quiet `MuseWidgetBoost` logcat status on the launcher entry. No generic shell passthrough. Vendored official dev.rikka.shizuku 13.1.5 api/provider/aidl/shared, house pattern (AAR+POM in `libs-src/`, extracted jars in `libs/`, local-only, hashes enforced in `build.sh`), no AndroidX (dex guard). APK 515,787 bytes, SHA-256 `75eeb8e7d9b5fbc53f7513a37e4025e914879afb388923dbe5ca298a7f8d7c78`, guards passed. Record: `docs/v5.5.0-shizuku-boost-2026-12-22.md`, notes `release-notes-v5.5.0.md`.

- **v5.4.3 (versionCode 56) Samsung header rows, 2026-12-17:** suite fix order after the pill icon and headerless bugs. Screens called setTitle under NoActionBar, so nothing rendered. SuiteHeader helper adds the header row (22sp title left, real action icons right, 44dp) to Panel (refresh icon), Picker, SetupWizard, Search, Grid, House, TileConfigure; Customize title normalized 24sp to 22sp. Exempt: Compose (transient sheet), LaunchMuse and PackVoice (NoDisplay routers). No pill nav exists in this app. APK 491,211 bytes, SHA-256 `0b8ecbe661f21a56773bca1157208fb466a7dab028ccbdae76d877d6baf7c266`, guards passed, installed on the Fold8 read back 5.4.3/56. Record: `release-notes-v5.4.3.md`.

The widget and companion app Muse built for Jonathan, first on his
Galaxy S24+ and now installed on his Fold8, S24+, and Surface Duo
(v5.4.2 verified on all three Dec 15, 2026):
a search-bar widget, a local Muse panel (activity + widget), and an
activities shortcut system for the Muse app (`com.facebook.aura`),
all on stock One UI Home. It was built when Muse shipped no widgets
of its own. **Placement status (2026-11-07): Muse now ships native
Spaces widgets, and Jonathan replaced the Muse Panel widget on his
home screen with them — the Daily Brief space widget is the one he
showed live that evening. Do not assume the Panel widget is placed
or is his primary home-screen surface. **His decision the same
evening: keep this app for its search bar and shortcuts** — the app
is not retired; only the Panel widget was replaced on his home
screen. A note of the change is in the
project's GitHub README (Status note — 2026-11-07).** Project:
`~/workspace/muse-widget/` (public repo
`jonathancruzate/muse-widget`, renamed from meta-muse-widget);
the full build history is `BUILD-REPORT.md` in that folder.

This skill ships with the app (Jonathan's standing rule, 2026-11-03:
every APK we build carries a skill teaching Muse how to interact with
and use it). The in-repo copy is
`~/workspace/muse-widget/SKILL.md` (the GitHub export copy is
`~/workspace/muse-widget/github-export/SKILL.md`); the installed copy is
`~/workspace/custom-skills/local-meta-muse-widget/SKILL.md`. They are
the same document — update both in the same handling, always.

## Identity and version truth

- **Package:** `com.jonathancruzate.metamusewidget` (renamed in
  v4.11.0 from `com.samsung.oneui9.metamusewidget` to match the
  GitHub project name; the old package line is abandoned). Display
  label: **Muse Launcher Pack** since v5.0.0 (was Muse Widget
  through v4.12.2). minSdk 24, targetSdk 35.
- **Current build: v5.5.0 (versionCode 57), Dec 22, 2026, the Shizuku optional boost tier (status and ping only, see the v5.5.0 bullet at the top).** Prior: v5.4.3 (code 56), Dec 17, 2026, Samsung header rows; v5.4.2 (code 55), Dec 15, 2026, the panel data lane deletion release (see the deletion section at the end); v5.4.1 (code 54), Dec 15, 2026, the Panel merge-back release. Suite build v5.4.0 (code 53), Dec 14, 2026. Older record: PUBLIC v5.3.1 (versionCode 46) — widget name/update-time text matched to the Muse app's Spaces widget styles (from his installed Muse 15.0.0.3.156: name 15sp wght 600 #111112 ls .015; update time 13sp #99000409, night #99F2F7FF, ls .01; system font stands in for Optimistic in public). **PRIVATE v5.3.2 (versionCode 47)** — same source + the real Optimistic VF bundled (private/build-private.sh; phone-only, NEVER published; public versioning resumes at 5.3.3). Prior: v5.3.0 (versionCode 45)** —
  `Meta-Muse-Widget-5.2.0.apk` in the project root, SHA-256
  `0f2ef6d7854cab6248c6822cb5ed755a344b9cdb3d9479c8985ab85a84468fff`.
  The v5 line is the Muse Launcher Pack (below); intermediate
  builds v5.0.0 (code 42) and v5.1.0 (code 43) are in
  BUILD-REPORT.md with their hashes.
  Version truth lives in `build.sh` (its `--version-code` /
  `--version-name` on the aapt2 link line); per-version notes live in
  `BUILD-REPORT.md`, current through v5.4.2. Versioned APKs accumulate in
  the project root; never treat an older APK there as current.
- **Signing:** keystore `keystore/metamuse.keystore` (alias
  `onemuse`), cert SHA-256
  `2746d2a2d6dbe0fda4271acd14f4e5ab990da4e9155e7f9e75ae07fca4b814da`
  since v4.11.0, so builds install over each other in place. (The
  pre-rename line used cert `34ef6099…`; the legacy keystore is kept
  as `keystore/keystore-legacy-oneui9.keystore`.)
- **What is actually installed on the phone is unverified from the
  repo** — check before assuming (see Verify below). Chat-delivered
  APKs can sit uninstalled while the repo moves on.
- **v5.3.0 (versionCode 45) — Muse-app aesthetic match
  (2026-11-13):** palette remapped to the official Muse app's
  VDS tokens decomposed from com.facebook.aura 13.0.0.4.159
  (accent #0064D4 / dark #007FFD, grounds #FCFCFC / #050505,
  cards #FFFFFF / #1F1F1F, text #111112 / #F5F5F5, card radius
  20dp; tokens doc in muse-ux-ui-rea). Supersedes D6's rose.
  Installed and dumpsys-verified the same night.


## The fact that shapes everything: Muse's deeplinks are gated

Muse's `hatch://` URIs are protected by Meta's TrustedCaller check —
the handler and the main activity verify the caller's signing
certificate against Meta's own root CA, so **no third-party app can
fire a data-carrying Muse deeplink** (proven by REA, not inferred:
`refs/REA-DEEPLINK-FINDINGS.md`). The full 71-URI catalog is recorded
in `BUILD-REPORT.md` and `refs/` for reference, but the shipped app
holds only the 27 working activities (the gated copy-a-URI rows were
removed in v4.12.1). The surfaces that DO work, and that every
feature is built on:

- **`ACTION_ASSIST` into Muse's main activity** — no data, no gate;
  Muse opens the main chat with the composer primed. The extra
  `com.facebook.aura.extra.ASSIST_QUERY` prefills the composer text.
  This is how the ask page sends, and how prompt-stem activities work.
- **Plain package launch** (open Muse) and the Router's fallback
  chain behind it: direct main-activity hop → gated handler →
  any-handler VIEW → web/app-link fallback → plain launch → Play
  Store → "not found" toast.
- **The Voice handoff:** the Voice activity dispatches to the Muse
  Voice Mode Shortcut app
  (`com.jonathancruzate.metamusevoicemodeshortcut/.ShortcutActivity`),
  whose accessibility service taps Muse's own voice button (a
  toggle). If that app is missing, a toast explains and the assist
  surface opens instead — never a dead end.

## What the app contains (per AndroidManifest.xml)

**Pre-pack widgets (all placed from the launcher's widget picker,
group "Muse Widget"; the Launcher Pack providers are listed in
the v5.x section below, seven providers in total):**

1. **Search bar** (`SearchBarWidgetProvider`) — the 4×1 pill:
   tap opens the ask page; the M logo has its own tap that opens
   the Muse app; the right-hand button is a customizable shortcut
   (any activity, Assistant, Open app, or None to hide it).
   Re-renders on the 30-min platform cadence.
2. **Muse panel** (`MusePanelWidgetProvider`, v4.8.0+) —
   resizable local panel, size-adaptive (compact / medium / full
   densities): greeting and date, Up Next from the calendar,
   house mode from the Device Assistance context snapshot.
   Refresh: a self-scheduled ~15-min
   `AlarmManager.setAndAllowWhileIdle` chain firing the provider's
   own `com.jonathancruzate.metamusewidget.action.PANEL_WIDGET_REFRESH`
   broadcast, the 30-min `updatePeriodMillis` backstop, an
   in-widget Refresh row, and a poke from Device Assistance
   house-mode context broadcasts. No network fetch.
3. **Shortcut panel** (`ShortcutPanelWidgetProvider`, v4.10.0+) —
   up to eight activity shortcuts in a 4×2 focus block. The cell
   set is one global setting edited in Customize (default: New
   thread, Search, Goals, Upcoming tasks, Feed, Explore, Memory,
   Assistant); an empty set renders one setup cell opening Settings.

**In-app surfaces:**

- **The app itself is the Customize screen**
  (`WidgetCustomizeActivity` — launcher activity AND the widgets'
  configure activity, global scope from the launcher, per-widget
  scope from the add flow / long-press pencil): live preview, bar
  style (One UI / Pixel), color themes (One UI, System palette,
  Custom hue/saturation, Stephany — hidden, 5-tap unlock on the
  preview pill), transparency, right-button shortcut, shortcut-panel
  cells, and (v4.12.2) the **Voice mode**
  section showing the companion shortcut app's accessibility-service
  state with an Enable button into Android Accessibility settings.
- **Ask page** (`ComposeActivity`, not exported): suggestions
  (recents, starters, live Google Suggest predictions), Enter sends
  the text into Muse's composer via the ASSIST surface. Accepts a
  prefilled prompt stem from the picker.
- **Muse companion panel** (`MusePanelActivity`, not exported):
  greeting + date, Up next (next calendar event in 24h; needs
  READ_CALENDAR, degrades silently), Ask Muse rows, Home
  controls (house mode row from the Device Assistance context
  snapshot, plus SmartThings / Google Home apps opened by
  package). Entry points are in-app only: the QS tile and the
  "Muse today" app-icon shortcut.
- **Activities picker** (`PickerActivity`, not exported): the 27
  activities in grouped sections; prompt-stem rows prefill the ask
  page, direct rows (Voice, Assistant, Open Muse app) fire at once.
- **QS tiles:** `AskTileService` (ask page) and `MuseTileService`
  (panel) — the user adds them to his QS panel himself.
- **App-icon shortcuts** (long-press): Ask Muse, New chat, Muse
  today, Activities — routed through `WidgetCustomizeActivity` as
  `widget://shortcut/…` intents.
- **Router trampoline** (`LaunchMuseActivity`, not exported,
  no-history): fires one target with the fallback chain above.

Permissions: QUERY_ALL_PACKAGES (find Muse + fallback packages),
INTERNET (Google Suggest on the ask page only), READ_CALENDAR
(Up next), READ_EXTERNAL_STORAGE ≤ API 32 (wallpaper for the
glass pill), health READ_SLEEP (Sleep tile).

## The panel data lane: retired 2026-11-29, deleted 2026-12-15

The panel data lane (a user-pasted endpoint serving a merged
brief and house JSON, produced by a Daily Brief push script)
was retired on 2026-11-29 at Jonathan's order, when the
mode-sync Worker and its routes were deleted. On Dec 15, 2026
at 9:50 PM ET he ordered the dead lane deleted from the app
instead of left showing "No panel endpoint set", and v5.4.2
does that: no endpoint setting, no feed client, no cache, no
producer script, no design doc, no slug file, and none of the
purely feed-driven tile kinds (brief, decide, transit, money,
people). Panel, the panel widget, and the surviving tiles
(Up Next, House, Media, Voice, Clock, Sleep, Launcher setup)
read on-device sources only: calendar, Device Assistance
context snapshots, Health Connect, pairing state, the clock.
Stored tiles carrying a deleted kind remap to Up Next on
render; stack cards reassign from the local kind set. A
one-time cleanup in PanelLocalData removes the orphaned cache
file, endpoint preference, and any posted leave-by
notification; remove that stub in a later version. Do not
revive the lane, re-add an endpoint setting, or re-add the
producer without a fresh order from Jonathan. Historical
entries in BUILD-REPORT.md and the README changelog describe
the lane as it was; they are history, not current state.

## Build lane

Raw (non-Gradle) build, entirely from the project folder:

```
cd ~/workspace/muse-widget && ./build.sh
```

Vendored Android SDK in `tools/` (build-tools 35.0.0, platform
android-35) + the Temurin JDK 21 from the local-rea tools. Output:
`Meta-Muse-Widget-<version>.apk` in the project root. Bump the
version in build.sh's aapt2 link line, and add the version note to
`BUILD-REPORT.md`, in the same handling.

**Two build guards FAIL the build — never bypass them:**

1. **Render guard** (v4.6.2, extended v4.8.0): every element of
   every compiled widget layout must be a RemoteViews-supported
   class; `iv_logo_hit` in resources.arsc also fails it.
2. **No-secrets guard** (v4.7.0): fails on Worker secret or
   MacroDroid webhook values in dex or source, and on the
   strings "panel-data" / "PanelConfig" in the dex, kept as a
   regression check after the lane deletion.

Audit the other raw builds for the androidx empty-library trap
(AGENTS.md): this app is plain Java against android.jar with no
androidx dependencies, so that trap does not apply here as built —
re-check if a dependency is ever added.

## The regression that must never recur

**v4.3.2 added a plain transparent `<View>` (`iv_logo_hit`) as a
logo tap overlay in the search-bar layout. `android.view.View` is
not RemoteViews-supported, so One UI Home failed to inflate the
widget — "Couldn't add widget", picker preview broken — and every
build from v4.3.2 through v4.5.2 carried it** (the swarm's first
rollback aimed at v4.3.2 as the baseline and missed that it was
already broken; REA's binary diff against his stated last-known-good
v4.3.1 found it — `refs/REA-RENDER-DIFF-431.md`). Rules:

- **Never put a plain `View` (or any non-RemoteViews class) in a
  widget layout.** Click targets go on supported views themselves
  (the logo tap lives on the `iv_muse_logo` ImageView — the v4.5.3
  fix).
- **No vector drawables as RemoteViews content either** (v4.5.1):
  the host process has no vector-compat inflater; rasterize glyphs
  to PNG.
- When a widget breaks, diff against **his stated last-known-good
  binary**, never an inferred baseline (AGENTS.md standing rule).
- Wedged host state can outlive a code fix: the recovery ladder is
  picker preview renders → remove widget → re-add (a widget placed
  before the configure activity existed also needs one remove /
  re-add before the long-press Settings entry appears).

**Frozen surface:** `SearchBarWidgetProvider.java` has been
byte-identical (SHA-256 `d8916d3b…`) since the v4.5.3 restoration —
its rendering path is proven on-device; do not edit it casually.
The one deliberate exception was v4.10.0 (an activity branch ahead
of its legacy shortcut handling; layout and rendering untouched).

## Install / upgrade / verify

- **Upgrade in place:** same package + same cert since v4.11.0
  means a new build installs over the old (ADB install -r lane, or
  the GitHub Release that Obtainium tracks for on-phone updates).
  The v4.11.0 package rename itself was the exception: uninstall
  first, re-add widgets, re-set preferences.
- **Verify what's on the phone** before claiming a version is
  live: read `dumpsys package com.jonathancruzate.metamusewidget`
  for the installed versionCode and compare to build.sh (55 for
  v5.4.2). Widget state is host state — confirm placement/render
  on-device (picker preview + home screen), never from the APK.
- Panel widget stale despite the refresh chain: if One UI Device
  care has the app in deep sleep, even allow-while-idle alarms are
  held until the app is opened once; the remedy is the app's
  battery setting (Unrestricted) — his tap, flag it to him.

## Workflow use

- When Jonathan wants a Muse action from the home screen, the
  answer is an **activity**: check the picker's 27 first
  (`UriCatalog`) before proposing anything new, and remember new
  activities are prompt stems or ungated surfaces — never a new
  `hatch://` deeplink.
- When he reports the panel/widget stale or wrong, check local
  sources in order: calendar permission for Up Next, Device
  Assistance pairing and context broadcasts for house mode and
  media, Health Connect grant for Sleep, then host refresh
  state (render break, wedged state, deep sleep).
- Every build/change upstreams in the same handling: source push
  to `jonathancruzate/muse-widget` (the `github-export/` tree
  is the export mirror — reconcile it, don't copy blindly; it has
  diverged before), GitHub Release where it ships one, BUILD-REPORT
  note, and this skill if the procedure changed.

## Pointers

- `BUILD-REPORT.md` — the full version-by-version record (URI
  catalog §, the v4.3.2 bisect, every guard's origin).
- `refs/REA-DEEPLINK-FINDINGS.md` — the TrustedCaller gate proof.
- `refs/REA-RENDER-DIFF-431.md` — the plain-View root cause.
- `refs/PIXEL-FINDINGS.md`, `refs/REA-G-COLOR-ENGINE.md`,
  `refs/REFS-FINDINGS.md` — the decomposed One UI / Pixel values
  the styling is built from.
- `github-export/README.md` — the public-facing release notes
  (carries the v4.12.2 note).


## Muse Launcher Pack (v5.x, built 2026-11-12)

The app is now the widget-pack layer of the Muse Launcher
(design + execution record: the companion-layer goal's
`Muse-Launcher-Pack-Design.md`; theme kit beside it). One UI
Home stays the launcher; the pack adds:

- **Providers:** MuseOmnibarWidgetProvider (search/today/
  voice pill), MuseTileWidgetProvider (one provider,
  per-instance kind via TileConfigureActivity; kinds: up_next,
  house, media, voice, clock, sleep, setup, all local),
  MuseStackWidgetProvider (4x2 Context Stack cards; local
  kinds up_next, house, media, clock, sleep),
  MuseGridWidgetProvider (favorite apps),
  MuseHouseWidgetProvider (House Control: house mode from
  the Device Assistance context snapshot + DND/media/voice/
  today through Device Assistance). The three pre-pack widgets are unchanged; the
  search-bar surfaces are FROZEN (baseline hashes in
  BUILD-REPORT v5.0.0 entry; note the provider hash moved in
  v4.10.0, so the v4.5.3-era recorded hash is stale).
- **Activities:** MuseSearchActivity, MuseGridActivity
  (App Pairs sequenced via DA app_launch when paired),
  HouseActivity, SetupWizardActivity (self-checking setup +
  drift report via PackDrift), PackVoiceActivity.
- **Device Assistance local channel:** DaClient ->
  ContentProvider call() on DA's LocalChannel (cert-verified
  + pairing token; see the Device Assistance skill). Pack
  prefs live in PackPrefs (file "muse_pack"), NOT the frozen
  WidgetPrefs.
- **Sleep tile:** framework Health Connect read of last
  night's sessions (API 34+), on-device only, grant is the
  user's in Health Connect.
- **Build law additions:** NO lambdas anywhere in this app
  (javac runs -bootclasspath + source 8; LambdaMetafactory is
  absent and the build fails on any lambda). Compile jar is
  android-36 since v5.1.0. The render + no-secrets guards
  cover every new layout/provider automatically.

## Design: Muse Android suite design system (Dec 14, 2026)

This app follows the shared suite spec at
`~/workspace/android-suite-design/DESIGN-SYSTEM.md` (derived from
`local-muse-spaces-apps`): canvas `#F3F3F1` / `#000000`, card
`#FFFFFF` / `#1C1C1E`, selected fill `#E7E7EA` / `#3A3A3C`, primary
text `#1B1B1B` / `#F2F2F7`, muted `#6E6E73` / `#98989F`, hairline
`#E3E3E0` / `#2C2C2E`, urgent `#D93025` / `#FF453A`, accent is the
near-black / near-white pill. Cards 20dp radius (28dp large detail),
pill actions, flat hairline rows, 16dp screen padding, title 22sp
medium, row name 16sp medium, body 14sp, muted 13sp, same-line
same-height controls, text fits its element, one control per
function, no decision-narrating notes. Light and dark both follow
the system. UI only: behavior, permissions, and signing preserved.
Platform override: home-screen widget sizes, RemoteViews, and the user-selectable theme options (Stephany, system palette, custom hue) keep their platform and user-choice rules; the default surfaces take suite tokens, 20dp card radius, 28dp large panel card, pill actions. v5.4.2 (code 55).

## Muse Panel merged back (2026-12-15)

Jonathan's order Dec 15, 2026 at 9:38 PM ET: "Merge Panel back into
Launcher Pack and remove the separate app." Done the same evening as
Launcher Pack v5.4.1 (code 54), APK SHA-256
348c02a5c77a065d34f0561197ce5ee0cdf26aedd283835ef9e6c56ee8151e85.

Panel lives inside Launcher Pack: MusePanelActivity, the resizable
panel widget (MusePanelWidgetProvider), and the Muse / Ask Muse QS
tiles are all in this app, reached through the "Muse today" app-icon
shortcut (widget://shortcut/muse), the QS tile, and the widget
picker. There is no separate Panel app anymore. The standalone
Muse Panel 1.0.0 (com.jonathancruzate.musepanel), first packaged
Dec 14, 2026 during the suite redesign, was a split of an older
line; a full diff found zero Panel-only source or resource files,
the Dec 14 suite styling already identical in both, and Launcher
Pack ahead wherever they differed, so no code port was needed and
5.4.1 is a version-bump merge release. Panel's build-time baked
panel endpoint and its gated-URI copy mode were deliberately not
brought back. Standalone Panel was absent on Fold8, Duo, and S24+
at verification time Dec 15, 2026, with absence verified by package
read-back on all three; 5.4.1 was installed and Panel-verified on
all three. The standalone source is archived privately at
~/workspace/archive/retired-apps/muse-panel-1.0.0-retired-2026-12-15
(keystore never committed). Do not rebuild, reinstall, or
re-split the standalone Panel app without a fresh order. There is
no installed local-muse-panel skill; this skill is the Panel
surface's skill.

## Panel data lane deleted (2026-12-15, v5.4.2)

Jonathan's order Dec 15, 2026 at 9:50 PM ET, on hearing Panel
showed "No panel endpoint set" for the lane retired Nov 29,
2026: delete it instead of leaving it dead. v5.4.2 (code 55)
removes PanelDataClient, PanelWidgetData's feed shaping
(local helpers now live in PanelLocalData), LiveUpdateFeeder
and its POST_NOTIFICATIONS permission, the endpoint setting
in Customize and WidgetPrefs, the setup wizard endpoint row,
the Muse today brief card, the brief/decide/transit/money/
people tile kinds, tools/panel-brief-push.py,
refs/LIVE-DATA-LANE-DESIGN.md, and the retired slug file.
House mode now comes from the Device Assistance context
snapshot everywhere it shows. APK SHA-256
31de8ca2d5b6c65b5cc81988707be3d3c03207fd1bd1c21e86a4018f4f8d76ca.
Installed and verified Dec 15, 2026 evening on Duo first, then
Fold8 and S24+, each reading back 5.4.2 code 55. Panel rendered
local greeting, date, Up Next, Ask Muse, and Home controls with
zero endpoint or brief text; Customize had zero endpoint text on
all three; all seven widget providers and both QS tile services
were present; standalone Panel remained absent. Duo debug mode
was off and its display OFF at closeout.
