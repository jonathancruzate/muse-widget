# Launcher Pack widget design rules

Standing rules for every future Launcher Pack (Meta Muse Widget) build. These are project-scoped: they govern this widget only, not other spaces, widgets, or apps.

- **Accent is WHITE ONLY (Jonathan's corrections, 2026-11-27, stated twice in sequence: "I believe the accent is white", then "No, white only"):** every widget accent, shortcut/grid icon, label, refresh text, and glyph uses the white foreground token. No blue anywhere in the widget styling, including the shortcut blue (#0082FF) sampled from Muse's own widgets. First built in v5.3.4 / v5.3.5 (see BUILD-REPORT-5.3.4.md). Promoted here by Internalization 2026-11-28 (#sprint-20261128-internalization) so future builds read it as a control, not only as history in a versioned build report.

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
Platform override: home-screen widget sizes, RemoteViews, and user-selectable theme options keep their rules; default surfaces take suite tokens. The white-only accent rule above is satisfied by the suite accent in dark mode and superseded in light mode by the near-black accent pill. v5.4.2 (code 55). Header row (Dec 16, 2026 correction, shipped v5.4.3 code 56): every main screen renders its own Samsung header, 22sp title left, real action icons right same line, 44dp, scrolling with content, via SuiteHeader; transient compose sheets and NoDisplay routers exempt; the spaces no-title rule does not carry to native apps.
