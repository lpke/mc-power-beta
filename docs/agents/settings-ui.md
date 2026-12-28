# Settings, defaults and shared UI

- `PowerConfig` is the only settings writer: `config/power-beta.json`.
  Rule groups identify world scope without repeated row labels.
  Defaults and interrupted-save recovery run from the language adapter **before**
  mixin plugins and configuration entrypoints. Preserve stable setting, world,
  track and preset IDs. Global schema 9 and world-rule/template format 4 are the
  supported formats. Music data format 4 is current. Earlier configuration/music
  documents require an explicit backed-up conversion before installation. Older
  rule formats and pre-rule worlds require separate native validation. Reject unsupported data with recovery guidance;
  never reconstruct permissions from retired global settings. Retain opaque historical
  evidence already stored in configuration documents without consuming it.
  Validate converted values and verify durable backups before replacing originals.
  Unsupported/future formats block writes or world opening with a useful recovery UI.
  Fresh installs copy `defaults/power-beta.json`; keep unrelated historical importers out.
  Document current/supported formats in release notes whenever either format changes.
  Gameplay hotkeys queue settings snapshots through `PowerConfig`; never flush files
  on the input or render path. Flush queued saves before menu backups and on shutdown.
  Single-field gameplay edits use deferred patches rather than reading a section first.
  Patches share snapshot ordering and failed-write retries, and retain unrelated fields.
  The config API retains its `gcapi3` binary identity for external dependencies.
- `ConfigSession.settings()` is a `SettingList`. Look settings up by ID with `find`, `get` or
  `hasPrefix` instead of scanning; screens do this for every row.
- Saved-world rule edits use the shared registry and editor without loading a world. Back up and verify metadata, reject concurrent changes and unsupported data, and preserve player data, game mode, the previous metadata file.
- The game uses Gson 2.8.9. Do not rely on record deserialization without an explicit
  adapter. Test persisted data with that version, including rollback and restart.
- Options edits use `ConfigSession`. Auto-apply defaults on; manual Apply commits and
  Cancel restores previews. Dirty exits offer Save, Discard and Keep editing. Creation
  edits affect only the future-world draft. Main-menu templates, creation and loaded
  world rules share search and editor behavior. Preserve Custom drafts when cycling
  presets. Custom starts in Survival; block the Cheats preset visibly if its
  Creative starting mode lacks permission.
  Update linked values together. Preserve search, scroll, related-view history and
  modifier ownership when rebuilding rows. Share render and hit-test geometry.
- Follow [UI conventions](ui-conventions.md) for controls, menus, warning overlays,
  sliders, text input and drag behavior across all screens.
- Reset values depend on the user's Defaults base: Power Beta, Refined Beta 1.7.3
  or Beta 1.7.3. Power Beta keeps the `power_beta` ID; retired base IDs are rejected
  without reloading or resetting settings. Keep the backend/catalog
  fallback values stable so changes to one base do not change another. Power Beta's
  explicit overrides and fresh-install JSON must agree. Never copy personal controls,
  paths, music libraries, HUD layouts or world IDs into defaults. Ore vein mining
  starts with ores only; Creative/Spectator use modern response and standard speed.
  All three flight modes default sprint activation to Toggle in every base.
  All bases start at GUI scale 4. `DefaultBases` resolves stable setting IDs against the explicit
  `default-bases.json` overrides; retain each setting's shared fallback default
  when copying drafts. Use as base changes reset targets and unedited creation
  templates together; preserve global preferences, customized templates and unsupported data.
  Load resets global preferences and creation templates, never existing world rules
  or recovery data. Saved music, title and F3 presets remain user data. Keep reset
  controls in every editor consistent with the selected base. Existing installations
  skip the first-launch chooser; fresh exports keep setupComplete false until chosen.
- `settings-layout.json` owns tab/group order; catalog `order` values arrange
  settings inside groups. Presentation metadata applies to every adapter without
  changing storage IDs. Keep the flight sprint binding shared; Creative, Spectator and freecam own separate sprint preferences.
  The focus-loss pause preference is `power_controls:general.pauseOnLostFocus`.
- Numeric display units do not change stored values. Percentages belong in slider
  values, not setting names; exact-entry fields retain plain numeric text and convert
  through the same display units. Duration editors use seconds;
  processing budgets remain per tick. Validate item/filter IDs before accepting
  drafts, and keep temporary errors outside row layout.
- Particle options use positive On/Off presentation. Keep existing negative
  `disable*` storage IDs and values stable through the shared Glass conversion;
  preview, Apply, Cancel and defaults must use the same inversion.
- Paired color and opacity controls keep their original storage IDs and types, share
  one picker draft and reset/Undo boundary, and hide only the paired opacity row.
  `ColorValue` preserves legacy palette indices 0–3; custom palette colors use
  `0x1000000 | RGB`, including black and RGB values 1–3.
- Item and block settings use the shared graphical picker and focus its search on
  opening, including embedded preferred-item pickers. Keep each editor draft local
  until Done, validate custom IDs against loaded registries, retain metadata variants
  where the stored format supports them, and never touch gameplay inventories.

- Block-rule and item-picker exits confirm unsaved drafts, including nested tool selections.
  Modal input must not reach the editor behind it. Underwater overlay overrides affect
  only rendering; full bright temporarily hides that texture without changing its preference.
  Full bright uses normal terrain fog underwater, preserving fog-distance controls and
  native water physics, lava fog and cloud fog. Disabling it restores native water fog.
  The water-material override is scoped to fog rendering on its owning thread, including
  StationAPI's color hooks; it must not affect other fluid queries.

- Creation-template review revisions are independent of configuration and world-rule
  formats. Preserve unsupported template documents for review while unrelated
  preferences remain readable. Use RuleDefaults for selected-base targets and
  acknowledged revisions; strict RuleSet readers still reject incompatible values.
  Advance RuleDefaults.REVISION and RELEASE whenever creation-rule schemas or
  predefined rule defaults change, so customized templates receive the new review.
  Reset and Keep require conditional, backed-up PowerConfig section replacement.
- Options search scope is visit-independent session state, restricted to ordinary Options.
  Search breadcrumbs and tab filtering use the actual available editor destination; map
  sidebars and isolated rules editors retain their own fixed search scopes.
  All ordinary tabs share one All/This tab choice, starting at All. Controls always
  searches controls, has no scope button, and never changes the shared choice.

- Standalone creation/saved-world rule editors do not own music widgets. Shared render,
  tooltip and input paths must check the widget is active before accessing it.
  Continuous mining removes only the singleplayer empty-swing cooldown at its source;
  preserve unrelated attack delays, native damage, Creative held repeats and multiplayer.
  Map spawn-light shading uses its own radius and bounded, tick-owned loaded-terrain
  surveys; rendering reads snapshots and disabled maps perform no survey work.
