# v5.5.0 Shizuku optional boost tier, Dec 22, 2026

Suite-wide Shizuku rollout (Jonathan approved Dec 22, 2026),
following the Muse Device Assistance v1.57.0 reference pattern.
Shizuku is an optional boost tier, never a dependency: this app
works fully without it, with no prompt and no nag.

Verdict for Muse Launcher Pack: detection and status only, plus
one narrow ping verb. Shell identity gains a launcher front
door nothing honest: its actions are intents, RemoteViews
updates, Quick Settings tiles, and user-granted reads (calendar,
Health Connect sleep). Input injection and force-stop are not
launcher jobs, and shell-granting its own calendar or health
access would bypass the user-grant design. No generic shell
passthrough, ever.

What is new:

- Quiet "Shizuku boost (optional)" row in the setup wizard:
  installed, running, granted, versions, uid. Absent Shizuku is
  one "Boost: off" line.
- One-tap grant request button, shown only when Shizuku is
  installed and running but ungranted. It only requests; the
  grant is Jonathan's tap inside Shizuku. The app never grants
  itself access.
- "Verify boost" ping through a narrow UserService when granted,
  reporting the shell uid with `lane=shizuku`.
- Quiet `MuseWidgetBoost` logcat status on the launcher entry
  point for ADB verification.
- Vendored official dev.rikka.shizuku 13.1.5
  api/provider/aidl/shared (house pattern, hashes enforced in
  build.sh), no AndroidX. Record:
  `docs/v5.5.0-shizuku-boost-2026-12-22.md`.

APK Meta-Muse-Widget-5.5.0.apk, 515,787 bytes, SHA-256
75eeb8e7d9b5fbc53f7513a37e4025e914879afb388923dbe5ca298a7f8d7c78.
Shizuku libs, dex, render, and no-secrets guards passed.
Installed on the Fold8 over the VM ADB lane, read back version
5.5.0 / versionCode 57. Shizuku access granted over ADB
(`pm grant ... moe.shizuku.manager.permission.API_V23`), read
back granted=true.
