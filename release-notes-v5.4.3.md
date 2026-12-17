# v5.4.3 Samsung header rows, Dec 17, 2026

Jonathan's suite fix order Dec 17, 2026, 2:57 AM ET, after the
pill nav icon and headerless native app bugs. This app's screens
called setTitle under a NoActionBar theme, so no title ever
rendered: every main screen was headerless.

Header row added (title left 22sp semibold, real action icons
right same line, 44dp, scrolling with content) via the new
SuiteHeader helper plus ic_header_refresh drawable:

- MusePanelActivity: "Muse" title, refresh icon (refreshUpNext)
- PickerActivity: "Activities"
- SetupWizardActivity: "Muse Launcher setup"
- MuseSearchActivity: "Muse Search"
- MuseGridActivity: "Muse Grid"
- HouseActivity: "House"
- TileConfigureActivity: "Muse tile"
- WidgetCustomizeActivity: already had a layout title, normalized
  24sp bold to the suite 22sp header size

Exempt, recorded: ComposeActivity (transient compose sheet),
LaunchMuseActivity and PackVoiceActivity (NoDisplay transient
routers). No bottom pill nav exists in this app, so no pill nav
icon change. Home-screen widget surfaces keep RemoteViews rules.

APK Meta-Muse-Widget-5.4.3.apk, 491,211 bytes, SHA-256
0b8ecbe661f21a56773bca1157208fb466a7dab028ccbdae76d877d6baf7c266.
Render and no-secrets guards passed. Installed on the Fold8 over
the VM ADB lane, read back versionName 5.4.3 / versionCode 56,
lastUpdateTime 2026-12-17 03:05:35.
