`bucket-475` checks native water/lava bucket replacement drops with the fix on/off,
including torches, redstone, flowers and saplings, plus air, water, solid blocks and
Nether evaporation. Run in a focused, muted disposable world after `new-world`.

`cave-map-473 run|capture` checks cave height, exact selected-level terrain/cache,
slider/reset/freecam, current layer labels and hidden Surface controls at320/854.
Use a muted focused disposable world with a1708x960 or larger client.

- `creative-440` checks the six default tabs, seven native fill groups, pinned
  ID-ordered Search and supported variants, silent navigation/deletion, cursor-only
  palette wheel exchange, shared selectable fuzzy search, custom holes, remembered
  tab pages and isolated editor drafts with the one-click shared picker. It captures
  the palette and editor at 320x240 and 640x420. Run in a focused muted disposable
  world. It restores rules, mode, inventory, cursor, wheel settings and layout without
  writing configuration. Physical checks still cover Ctrl/Shift pointer selection,
  multi-cell drag release and Shift-delete click audio. The automatic check renders
  normal and F3+H damaged-sword tooltips through the native event and text pipeline,
  checking ID/metadata, durability and narrow-GUI clipping.
  `creative-440 editor` opens a seeded, isolated pointer draft and logs GUI/display
  coordinates. Follow its single, Ctrl-multiple, Shift-range and tab-drag instructions
  with native mouse input, then run each `creative-440 pointer-check STAGE`. Each
  stage checks the resulting slots, selection, release ownership and unchanged native
  inventory/configuration. `creative-440 stop` verifies preservation and restores the
  previous screen. Do not press Save while using this pointer fixture.

# Runtime checks

- `cursor-latency-473 arm LABEL [WARMUP_MS] [VERIFIED_X_CLOCK_OFFSET_MS]` starts
  an in-memory observer in a focused, muted disposable world. Warmup defaults to
  2000 ms. Use the same fixture JAR, native workload, frame cap, VSync and window
  size for baseline/candidate runs. Give stock/patched compositor and mod versions
  separate labels. Record the first release after launch and repeated releases
  separately so cold setup cannot disappear into warm percentiles. Avoid other
  validation commands, screenshots, GL readbacks and synchronous report writes
  during trials. `finish` disarms capture before exporting JSON under
  `power-beta-data/reports/cursor-latency-473`.
  Reports include raw monotonic release entry/exit, actual LWJGL swap entry/return,
  mouse/keyboard dispatch and screen-handler timestamps, plus p50/p95/p99/max
  durations and frame gaps. Already-free releases are separate from transitions.
  Each stream holds 65536 samples and reports dropped rows. Swap returns do not
  prove presentation or scanout. The first queue dispatch after release may be
  synthetic, stale or idle input. Timestamped queue proxies exclude zero native
  timestamps and mouse warp events with code -2. Match deliberately injected
  events in the raw rows to assess input response. A base Screen handler return
  does not prove that a click succeeded; overrides that skip the base method are
  absent from those handler samples.
  Native event ages are omitted unless the caller supplies an independently
  verified offset in milliseconds, where JVM monotonic milliseconds minus offset
  matches X server milliseconds modulo 2^32. Zero/synthetic timestamps and ages
  above ten seconds are excluded. Never assume X event timestamps and JVM
  `nanoTime` share an epoch. These latency hooks use no newer production cursor
  classes, allowing the same observer to measure exact 4.7.2 comparison artifacts.

- `gui-cursor-473 prepare native|raw`, `load [gate] LAYERS
  inventory|pause|chat|chest`, `state`, and `finish` exercise cursor release after
  a busy rendered frame. Use 0–4096 blended layers in a muted, focused disposable
  world on a private Wayland compositor. `gate` pauses before release for an external
  compositor scheduling test. The JSON report includes native coordinates and
  renderer identity. Independently observe the
  compositor pointer: XQueryPointer and AWT can both miss the original bug.
  `chest-prepare` places and aims at a temporary empty native chest for a physical
  right-click check; the next `prepare` or `finish` restores its terrain.
  Also run `tools/wayland_drags.py` with the private compositor's fake-input helper
  for rapid inventory gestures, immediate movement and real inventory clicks.

- `cape-gallery-473` writes two 1600x900 native player/cape contact sheets under
  `power-beta-data/reports/release-473/cape-gallery`: backward walk/sprint strides
  and minecart rider directions with Faster minecarts off/on. It uses isolated,
  unregistered actors, a diagnostic cape and controlled interpolation offsets;
  `panels.json` records observed cape rotations and actual rendered leg poses.
  Use a muted disposable singleplayer client at least 1600x900. No skin download,
  player/inventory edits or world edits are required. Settings and GL state are restored.

- `cape-checks` includes backward walking/sprinting across 128 native leg poses,
  armor clearance, negative pitch, and moving minecarts with Faster minecarts on/off
  at five partial ticks and four facing directions. It checks the actual cape GL
  rotations, unchanged movement and immediate dismount behavior. Use an unmounted,
  muted disposable singleplayer client with a loaded skin and loaded chunk-center
  terrain at Y112. Its temporary track, preferences and player animation fields are restored.

- `spawner-471` verifies `//set spawner[mob=...]`, mob completion and native living
  registry values, new-spawner defaults, existing Delay preservation, exact NBT
  undo/redo, mob replacement masks, invalid-pattern atomicity and edit permissions.
  Use a focused muted disposable singleplayer world with loaded air at two adjacent
  chunk-center cells at Y112. The fixture isolates its command history and restores
  rules, editor session, terrain and native block entities.

- `bow-471` verifies modern bow ownership of both left-click and held mining in
  either hand, exact eye-minus-0.1f launches for native/modern crouching and compact
  poses in both perspectives, and source-derived FOV drawing/release/partial-tick,
  pause, toggle and world-reset behavior. Use a focused, muted disposable singleplayer
  world with both mouse buttons released. It restores settings, inventory, pose,
  input providers and owned entities/terrain. Also run `modern-bow-470` and
  `creative-bow-471` for the established durability/physics and native Creative paths.

- `previous-command-471 setup|seed|chat|state|menu|close|clear|ordinary-chat|finish` checks native
  slash submission followed by a physical F9 repeat. The input-471 driver runs it
  after keyboard checks. It verifies one execution per press, no chat opening even
  when Chat and Open commands share F9, ordinary-chat retention, unchanged recall history,
  two queued taps, menu suppression, empty-state feedback and clearing the world visit.
  Unbinding repeat restores ordinary Chat on that same key. It restores
  bindings, notes and saved settings; use only in a muted disposable singleplayer world.

- `input-471 setup|state|reset|debug BOOL|bind CODE MASK|menu|close|finish` observes
  native keyboard events and held state without saving preferences. Run
  `python3 validation-mod/tools/input_471_regressions.py /disposable/.minecraft --display :N`
  against a muted singleplayer clone on its separate Xvfb display. It checks Ctrl+S
  with both Ctrl keys, both release orders, held W, menus and focus loss; plain F3
  and Ctrl+F3; native F13–F24 polling/events; and backslash/pipe. `finish` restores
  bindings, modifier masks and debug preferences and checks unchanged saved settings.

- `release-468 capture|check` captures the split crafting preferences at 854x480
  and 320x240, then checks native recursive partial transfers in both directions,
  independent table/personal toggles, full NBT/count retention, journal stalling,
  cancellation and exception cleanup. Use a focused muted disposable singleplayer
  world with display at least 1708x960. Run capture before check. Reports are in
  `power-beta-data/reports/release-468`. Also run `inventory-451 test` for queued
  personal-grid transfers and stale-owner regression checks.

- `release-467-ui capture|check` captures track context ownership at 854x480 and
  320x240 in Library, playlists, Favorites and Queue. Run capture before check in
  a focused muted disposable world at least 1708x960. It verifies retained owner
  highlight, blocked underlay hover, duplicate queue rows and dismissal by Escape
  and outside click. Reports go under `power-beta-data/reports/release-467/ui`.

- `release-466-ui capture|check` captures tab-local Back buttons, remembered playlist
  views, group control order, pointer tooltips and folder warnings at 854x480 and
  320x240. Run capture before check in a focused, muted, idle disposable world
  with silent routing and a window at least 1708x960. The checks cover tab state,
  dirty-draft guards, visit cleanup, slider geometry and every whole-percent volume
  value. Screenshots and observations go under `power-beta-data/reports/release-466/ui`.

- `release-465-ui capture|check` captures Music local/top Back controls, protected
  title icons, group sliders, Back destination tooltips and yellow dropdown states
  at 854x480 and 320x240 before checking navigation, dirty drafts and exact bounds.
  Use focused, muted, idle singleplayer with silent routing and a window at least
  1708x960. Actual screenshots and observations are listed under
  `power-beta-data/reports/release-465/ui`; reference images remain in `probes`.
- `release-465-audio` uses staged real OpenAL checks on the same silent output.
  Run `start`, `mute-native`, `unmute-native`, `resume-native`, `preview-start`,
  `mute-master`, `unmute-master`, `resume-preview`, `end-preview`,
  `resume-background`, `seek-start`, `resume-seek`, `check-seek`, allowing one or
  two seconds of native ticks between commands. For each `previous MODE`, use
  `background-ten`, `background-over`, `preview-ten`, `preview-over` or `gap`;
  preview modes additionally need `previous-preview` before `previous-press` and
  `previous-result`. After `preview-over`, run `previous-restore` and
  `previous-restored` to check the retained seek stream. End with `stop`, then
  `finish` after source removal. The fixture temporarily unmutes its own native
  sources, verifies the silent sink and restores settings and runtime state.
  It writes `power-beta-data/reports/release-465/audio.json`.

- `release-464-audio`, `release-464-map-logo`, `release-464-music-ui` and
  `release-464-shared-ui` accept `capture|check` in a muted disposable singleplayer
  client. Capture changed views before acceptance checks, using a focused window
  of at least 1708x960. Native screenshots and observations go under
  `power-beta-data/reports/release-464`. The fixtures restore their owned settings,
  drafts, queue, files and runtime state. Do not install them in the primary.

- `release-464-polish capture|check` captures catalog controls, row hovers, drag
  labels, Library folders, readonly titles, clean/dirty footers and warnings at
  854x480 and 320x240 before acceptance checks. It checks pointer ownership,
  the 8-pixel drag threshold, shared hover/drop bounds, centered warning text and
  visible-row indexing. Options Save/Reset and Defaults Load warnings also check
  button hover, blocked underlay hover and pointer cancellation. Use the same
  focused, muted disposable client. Actual
  images are listed in `power-beta-data/reports/release-464/polish/captures.json`;
  font references and acceptance images stay in its `probes` directory. Folder
  ownership is synthetic and uses existing songs, without importing files.
  Native 4096-row render timings are observations, not comparative FPS claims.

- `release-463 capture|check` verifies full-size Audio sliders, HUD editor actions,
  saved-playlist row playback, ordered manual/queue continuation, isolated drafts,
  pause/resume and now-playing navigation at 854x480 and 320x240. It also checks
  a distinct menu playlist. Use a focused muted disposable singleplayer client
  of at least 1708x960; capture before check. Images are written under
  `power-beta-data/reports/release-463/ui`.

- `release-462 capture|check` covers active-playlist navigation and draft guards,
  individual song additions, stable grouped counts, dropdown/song hover colors,
  playing and paused names, Audio defaults and color/recipe spacing at 854x480 and
  320x240. Use a focused muted disposable client of at least 1708x960. Run capture
  before check; screenshots go under `power-beta-data/reports/release-462/ui`.
  The fixture restores its files, configuration, queue and runtime state.

- `audio-ui-461 capture-rules` captures connected rule-default tabs at the title screen.
  In a muted disposable singleplayer world, `audio-ui-461 capture|check` covers Audio,
  individual-sound search, playlist editing, protected views, grouped layouts, context
  menus, selectors and scrubbers at 854x480 and 320x240. `map-ui-461 capture|check`
  covers connected color, title-lettering and recipe tabs, map/photo/waypoint contexts,
  waypoint widths and minimap wheel input with a stalled settings writer.
  Captures require a focused client window of at least 1708x960 and go under
  `power-beta-data/reports/release-461`. Run captures before acceptance checks.
  `audio-transition-461 check` requires idle music and checks explicit requests,
  automatic selection, preview/pause/history and late old-world jukebox starts.
  Fixtures restore their configuration, queue, files and runtime state.

- `music-playlists-460 prepare` stages two temporary imported folders with valid bundled Ogg samples.
  Wait for the scanner, then `music-playlists-460 capture` writes 32 native screenshots at 320x240 and 854x480.
  Captured views are `library`, `favorites`, `playlists`, `audio-playback`,
  `audio-controls`, `menu`, `library-expanded`, `folder-picker`, `folder-remove`,
  `new`, `editor`, `grouped`, `add-library`, `from-playlist` and `context`.
  Two extra 320x240 captures, `grouped-scrolled` and `add-library-scrolled`, show
  full song controls after scrolling the heading away in the smallest viewport.
  Other staging views include `settings`, `selector`, `beta`, `group-gain` and `queue`. Use a muted disposable
  singleplayer world, the verified silent Pulse sink and a client window of at least
  1708x960. Images and `captures.json` go to `power-beta-data/reports/music-playlists-460`.
  `music-playlists-460 view VIEW` stages one view at 640x420; `stop` restores it.
  After reviewing captures, `music-playlists-460 run` checks native main Audio
  selection/Edit, all editor tabs, Library folder/reload controls, collapsed groups,
  isolated membership/order/group gains and exact entry, direct flat drag/release/cancel,
  grouped/filter drag guards, ordered From playlist append, group Add, fixed-name Favorites drafts,
  parent song context actions, separate Library group order,
  Shuffle and ordered reservations, Save/Discard, fixed Beta originals and Copy,
  saved empty/missing references, menu assignments, auto/manual Options and independent
  queue persistence, selected-playlist deletion, dirty-draft modals, global-search Back
  and ordinary Audio settings keyboard controls. It restores configuration, music and options.txt byte-for-byte,
  runtime audio/queue/preferences, and only removes backups and sample folders that it created.
  To check removed-source ownership, use `prepare`, wait, `source-start`, `source-sticky`,
  `source-remove`, wait, `source-check`, `source-restore`, wait, `source-restored-check`, then `stop`. The check verifies current ID, label, group, song gain
  and duration while the removed source disappears from future track resolution.
  `menu-pools`, also included in `run`, checks native candidate order, overlap and gain
  ownership for same-world/Beta/saved/empty menu selections.
  It starts no playback and keeps the loaded world. Run `audio-maintenance` for native
  multi-folder import selection, inline source removal, Options Apply/Discard, failed-save rollback and source-file preservation. Existing
  `audio-groups-gain-*`, seek, history and pause/resume steps check actual playback.

- `map-449 run` checks open-menu map mouse ownership, other modals, Pause label eligibility and session-only World Map visibility. `prepare inventory|pause-wheel|right|middle|left`, actual pointer action, `check`, then `stop` covers native mouse batches. The prepare token is combined, for example `prepare inventory-wheel`.
- `waypoint-449` covers relative command/editor coordinates, one commit-time reported origin, bounds, invalid drafts and retained data.
- `photo-449 check|open|view ROTATION TILT [ZOOM]|capture|close` checks fitted native projection, renderer-grid ownership and normal screenshot capture. Use a focused muted disposable client with loaded water and at least 1280×720 for captures.

- `native-y-reporting-448` and `y-commands-448` check reporting, command defaults and physical/literal exceptions across Survival, Creative, Spectator, freecam, flight, falling, feet preference and low poses. Use a focused muted disposable singleplayer client. Both restore their provider/player/settings state.

- `tweak-lifecycle-exit-448` arms safe temporary actions, exits through native world unloading and checks cleanup without settings or inventory changes. It intentionally ends at the title screen; use `new-world` afterward.

- `tweak-lifecycle-448` checks every Active tweaks entry and shared exit cleanup, including restock/tool-switch restart serialization, pending-work cancellation and retained preferences/user data. Use a focused muted Survival clone with idle inventory and no carried container.

- `camera-target-448`, `placement-pose-448` and `physical-pose-448` check actual native camera/ray agreement, adjacent face bands, placement/reach, independent item rays, reload initialization and fishing casts across crouch, compact and transitional poses. Use a focused muted singleplayer clone with idle inventory actions; fixtures restore the local scene and player/settings state.

- `map-toggles-448 capture|run` captures the World Map checkbox panel and expanded minimap menu, then checks all ten actions, middle-click IDs, sidebar drafts and disabled extra work. Use a focused muted disposable singleplayer client of at least 1280×720; it also checks narrow and embedded layouts. For settled captures, use `prepare-wheel map|gear`, wait for native saving to finish, `capture-current`, then `stop`.

- `release-448 capture` captures the new Extra sounds control before acceptance tests. `mining-overlay-448 capture|run` captures native crack geometry before checking all six faces, standing/crouched poses, distance and stereo offsets against ordinary/active-vein draws, including underside depth and GL cleanup. Use a focused muted singleplayer clone with loaded air near its chunk center at Y108.

- `waypoint-448` checks optional add coordinates and reported-position fallback through all command aliases, help, permissions and completion. It verifies unchanged player position, loaded chunks, preferences and legacy warps in a muted disposable singleplayer world with an idle waypoint store. Its temporary points remain in memory only.

- `recipe-hotkey-448 run` checks inactive gameplay, unsupported screens, mouse ownership and native inventory/table/furnace toggles. `prepare gameplay|pause|chest|inventory|table|furnace|search`, physical F12, `check`, then `stop` covers queued native input in a focused, muted Survival clone. The fixture restores settings, inventory and bindings.

- `ui-447 capture|run` captures minimap ticks and Creative header buttons, then checks tick centering, unchecked boxes, equal button borders and dropdown input at narrow/wide sizes. Use a focused, muted singleplayer clone.

- `minimap-446 capture|run` captures the session mob-head toggle, then checks middle-click, hold-key handoff, menu ownership, disabled-work gates and settings preservation in a muted clone. `prepare keyboard|mouse`, `check-on|off|held|latched-held|inactive` and `stop` observe physical focus/hold gestures without saving settings.

- `ui-446 capture|run` adds native empty-cell feedback, clearing-drag, Undo and cancellation checks to the recipe/Search suite. Capture before acceptance; reports are under `power-beta-data/reports/ui-446`, with Search images under `ui-445`.

- `ui-445 capture` writes near-final recipe/Search images before acceptance checks.
  `ui-445 run` checks ghost cleanup, native slot/font pixels, current caret geometry and
  empty-cell selection/Undo isolation at 320/640 logical widths. Reports are under
  `power-beta-data/reports/ui-445`. Use a focused muted Survival clone at 1280×720
  or larger, with no inventory transaction in progress.
- `inventory-look-445 run` captures actual player-model poses in Survival, Creative,
  Spectator and recipe/palette views at narrow/wide sizes. `prepare survival|creative|spectator|recipe|palette`,
  held/released `check` and `stop` cover real pointer looking. Keep the clone muted;
  follow the logged originating press coordinates and restore through `stop`.

- `text-inputs-444` checks live On/Off right-click clearing in native/config widgets
  and recipe searches at 320 and 640 pixels, including bounds, disabled fields,
  selection, text limits, callbacks, modal ownership and native inventory preservation.
  Run in a focused, muted, disposable Survival world. `palette-442` also checks
  Creative Search autofocus only on tab entry, remembered-tab reopening, clearing
  and cursor decrement over matching, different and empty catalog cells.

- `creative-444` checks direct tab-name editing and focus-only confirmation at
  320x240 and 640x420, diamond icons for new tabs, plain/Ctrl-right drag clearing
  committed on the owning release, unknown-ID retention and one-step Undo.
  It captures a three-item group preview and checks the spaced group drop, plus
  photo framing across resolutions and zoom/daylight retention through resizing.
  Requires a focused, muted disposable singleplayer client at least 1708x960.
  Configuration and native inventory snapshots must remain unchanged.

- `gui-items-444` compares custom GUI and shared picker/editor icons against native
  inventory pixels for grass, stone, leaves, metadata wool, redstone and a damaged
  counted sword. It checks normal/scaled rendering after deliberately dark prior
  lighting and verifies light, material, color, texture and matrix restoration.
  Requires framebuffer support in a disposable client and never edits inventory.

- `creative-443-revision` checks selected-origin Ctrl deselection and Ctrl-right
  item clearing with one Undo step. Native cases use `prepare deselect-ctrl-first`,
  `deselect-button-first`, `clear-ctrl-first` or `clear-button-first`, then the logged
  pointer gesture, `check`, optional `undo`, and `stop`.

- `creative-443` checks scrollbar event ownership, immediate item dragging, Ctrl-drag
  selection, editable names and the Reset/Cancel/Undo/Save footer at small and wide sizes.
  Use `creative-443 prepare list|grid|item|paint`, `hold-check`, `check` and `stop`
  for real pointer checks, following its coordinates and modifier release instructions.
- `creative-443-containers run` requires either Shift key physically held and checks
  native container clear hints, rendering order, GL state and item preservation.
  `prepare`, `check` and `stop` exercise a physical Shift-click with isolated items.

- `creative-443-movement prepare focused|focused-flying|unfocused|recipe` opens an isolated native
  inventory with inventory movement enabled. Keep physical W held for at least one
  second, then run `creative-443-movement check` while still holding it. The focused
  Creative and recipe searches must accept W with zero horizontal displacement
  across actual world ticks; the unfocused Search control must move over 0.1 blocks.
  Release W and run `creative-443-movement stop` before another case. The fixture
  restores inventory, preferences, bindings, mode, flight, velocity and position.
  Use a muted disposable world with clear, loaded ground ahead of the player.
  `creative-443-movement sorting` checks current immediate-editor Escape and
  screen-change cleanup, then confirms a stale sorting close preserves recipe-search focus.

- `current-formats-442` validates schema 9, both format-4 templates and every saved
  world metadata/previous/dimension file, including native offhand/kept-item decoding
  after registry initialization. It checks byte preservation, old/future rejection
  and fresh native-world creation. Requires a muted disposable singleplayer clone.

- `water-sounds-432` requires a muted disposable world routed to the verified silent
  Pulse sink. It checks native head crossings at source/flowing surfaces in both
  perspectives, 40-tick fade-in and 20-tick fade-out, actual streaming playback and
  gain, exclusive random bands, immediate toggle cleanup, pause/world/mode boundaries,
  settings preview/Cancel and all 45 modern water decodes through EOS.
- `fluid-sounds-440` checks water entry for every native creature, items and vehicles,
  first-tick and repeat suppression, rider volume and boat shielding, independent lava
  ambience/pop switches, remote ownership and
  individual previews. Requires the same muted disposable world and verified silent sink.
  `release-300-extra-sounds` also tests every water/lava bucket toggle combination.
- `player-fire-extinguish-448` checks the native water fire-clear and existing water
  fizz, once-only playback, disabled/dry/expired/immune/mob/remote cases, an injected
  rain-style wet query, native randomness, base reset/Load targets, preview/Cancel,
  actual preview gain/pitch and live volume edits. Requires the same silent clone.
  Its detached test players and terrain are restored before returning.
- `extra-sound-decoders-432` compares all 89 bundled extra-effect variants against
  the unchanged decoder on the same bytes, verifies exact source frame counts and
  writes disposable PCM evidence for comparison with FFmpeg.

- `minimap-444 run` checks quick actions and pause inheritance. Use `minimap-444 aim`
  in the disposable client to look down before `prepare left|right|middle0..middle4|disabled-middle`,
  then hold Enlarge and send the indicated native mouse press before `check`.
  `stop` restores a prepared case.

- `minimap-441 prepare CASE`, `check`, `check-release` and `stop` verify real wheel
  ownership while Enlarge minimap is held. Cases cover enabled/disabled, hidden maps,
  F3, zoom limits, camera zoom, Spectator speed, chord release order and hotbar rows.
  Follow the logged physical-key instructions; release keys after each case.
- `recipe-441` checks Alt-click variants, untouched-icon wheel page scrolling, last-batch
  removal and reuse, and Shift-right-click maximum crafting. It blocks the journal
  worker to prove no early publication, then checks all batches complete in one tick.
  Partial/zero capacity, tagged ingredients, native container returns, stale owners,
  per-batch callback failures, external-owner guards and unsupported subclasses are
  included. Use a focused, muted disposable Survival world with one nearby loaded air
  block. The fixture restores settings, inventory and its temporary crafting table.
  `recipe-441 prepare variants|max|wheel`, `check` and `stop` also check physical
  Alt-click, Shift-right-click and wheel input at the logged client coordinates.
  Use a wide native GUI and follow each logged action before checking.
- `recipe-availability-444` measures recipe-book startup and the slowest refresh tick,
  compares the completed display with uncached native checks, and verifies ingredient
  removal invalidates it without writing inventory. Use a focused, muted disposable
  Survival world. The fixture restores its inventory and settings.

- `sorting-worlds-440` checks separate active layouts and named presets across two
  world IDs, retained legacy/global preferences and unchanged native inventory data.
  It restores the complete settings document and runtime caches.
- `recipe-402` includes personal-grid fallback with crafting storage disabled and
  queued Shift-drag sources. `tool-whitelist-420` checks saving a retained historical
  selection. `offhand-actions-400 native` checks count-only equip continuity and
  normal animation for changed native data or an empty hand. Run these in a focused,
  muted disposable world. The offhand native fixture needs its ordinary air-only scene.

- `menu-423 check` checks the actual inventory and pause menu at all four minimap
  corners, modal ownership, immediate cave cancellation, selected cave-mode restoration
  and exclusion of unrelated screens. It captures every corner and restores preferences.
  Run in a focused disposable world. `menu-423 pause` and `menu-423 inventory` open the
  native hosts for pointer, focus-loss and waypoint-layering checks.

- `release-420 commands`, `release-420 sprint` and `release-420 spectator` check live
  command dispatch/help permissions, native one-hit attacks, ladder ascent/stamina,
  inventory sprint ownership and loaded camera interaction rays at configured reach.
  They restore settings previews, rules, mode, native player/input state, inventory and
  their bounded terrain scene, including block-entity data. Run in a focused disposable world.
- `release-420 hold-use` arms the real binding and observes ordinary native ticks for
  initial block use, held repeats, offhand food and one Creative boat/minecart per
  activation. Wait for `HOLD420 done`; `hold-use-status` and `hold-use-stop` inspect or
  cancel the run. A final Fast placement phase checks partial-stack restocking and
  resumed batches. The fixture restores its input, inventory and terrain on completion.
- `release-420 debug-toggles` watches F3-owned F20–F23 presses for AutoMine, AutoWalk, FastPlace and FakeSneak. `debug-toggles-ordinary` verifies activation inside each native key-down callback; automatic mining/walking stop immediately after observation. Use `debug-toggles-check` after releasing the keys and `debug-toggles-stop` to restore bindings/settings.
- `release-420 debug-hotbar` arms distinct tagged native inventory rows and watches
  every normal tick for changed bytes, a prepared/queued row or a saved row selection.
  Send fast native F3+Q in one input batch with each release order, then run
  `release-420 debug-hotbar-check` after each. Use `release-420 debug-hotbar-stop`
  to restore the inventory, keys, settings preview and debug overlay.
  `debug-hotbar-preheld` admits a Q preview before F3 and checks its cancellation;
  `debug-hotbar-ordinary` is the positive control for one immediate ordinary Q-release swap.
  Stop the preceding watcher before starting either variant.
- `release-420 line-lock` uses the real Auto-walk and line-lock bindings, installed
  Entity.move clamp and native travel. It checks forward/backward diagonal displacement
  in both lane axes, unchanged view, real/ghost-wall sprint, other-entity exclusion and
  toggle-off movement. It restores player, input, rules, previews and bounded terrain.

- `crawling-420` checks real trapdoor entry with all water/sprint combinations,
  native crawl distance and wall collision, single input scaling, safe disabled
  exits, crouch/standing heights, saved feet and player/armor model isolation.
  It compares the default open-air crouch camera against native Beta through repeated
  presses, releases and frame interpolation in both perspectives. It also checks the
  optional deeper camera, live changes and native-smoothed save/reload feet.
  It checks multiplayer, Spectator, other-player and unloaded-terrain exclusions.
  Run in a focused muted disposable world; it restores its scene and settings.

- `debug-410 controls420` checks the new temporary control registrations, live chicken
  hitbox dimensions, Delete-to-clear binding capture and narrow/wide prompt captures.
  Physical checks still cover F3+H in inventories, F3+Q without ordinary shortcuts,
  both F3 release orders, F3+Esc release/repress, F3+T progress/fade, and forward/backward
  auto-walk line lock against lane edges and real walls while sprinting.
- `debug-410 minimap420` checks the gear's modal pointer/keyboard ownership, native
  inventory retention, Escape cleanup and an actual menu capture above the container.

- `performance-421 load FOLDER` opens an existing cloned save without generating a substitute world.
  `preview ID JSON` and `restore` use an isolated Options preview, without saving preferences.
  `remember`, `return`, and `position X Y Z YAW PITCH` control repeatable views. `autosave SECONDS`
  explicitly changes the live test world's interval, which the ordinary option initializes at load.
  `held ID` and `held -1` temporarily replace and restore the selected stack in the clone.
  `map` opens the World Map; `resume` closes it. `state` records the actual light source and view.
  Always start comparisons from the same saved world/config/cache snapshot, outside normal instances,
  with a muted audio sink. Keep builds out of timed runs and separate warmup from steady samples.
- `performance-420 ui LABEL [SECONDS]` measures the whole native drawing call, including HUD/GUI,
  and keeps the current screen fixed. Other actions measure world rendering only. Reports also retain
  main-thread allocated-byte deltas and frame counts over 8.33, 16.67 and 33.33 ms.
  The allocation counter includes observer overhead. Parent/child CPU timings overlap.
  Native display-update intervals are recorded separately from world-render start intervals;
  neither measures physical monitor scanout or input-to-photon latency.
- `mesh-water-421 LABEL` compares native rebuilds against the frozen 4.2.0 water-lighting reference.
  It warms both arms, checks exact packed GPU bytes and alternates ABBA batches over identical
  sections and fixed simulation. Scratch meshes and byte readbacks use a private GPU pool so
  driver allocation/readback state cannot contaminate later live-world travel samples.
  The reference exists only inside this validation mod.
- `mesh-water-430 LABEL` uses the same paired native/GPU-byte comparison against
  frozen 4.2.3 water lighting. `water-columns-430` compares exact shade bits across
  ascending, descending and shuffled height queries at three daylight levels.
  `leaf-lighting-430` checks the transformed native brightness method with the leaf
  option on/off, different sampled materials and emissions, and exact shade bits.
  Repeat in cloned Bliss and the water/roof fixture scene. For timed VirtualGL
  runs, use `VGL_READBACK=none` to exclude test-display pixel copies; retain normal
  readback for visual inspection. Do not compare timings from different display modes.
- `map-hot-421` checks exact coordinate and UV bits against 4.2.0 for 2,000 clipped polygons.
  `culling-421` races native world setup against immutable renderer-capability reads, checks inherited
  and missing renderers and rejects any observed culling-worker access to mutable native resolution
  or native chunk loading. Run after a real world has rendered for at least a few seconds.
- `mesh-cache-420 LABEL` rebuilds twelve loaded native sections in one tick with
  caching enabled and bypassed. It warms both arms, checks identical packed GPU
  bytes, then records 24 ABBA pairs with frozen simulation/daylight in the performance
  report directory. Run without other builds or CPU-heavy tests.
- `vbo-421` queues 40,000 native draw commands, grows a private vertex pool and verifies
  all five command words, bounded command storage, retained queue ownership and no GL error.
  `performance-421 vbo` reports the live pool capacities without reading its GPU bytes.
  Performance reports include overlapping upload, compaction and growth timers.
- `terrain-cache-420` compares native render-region reads across every mesh-border
  cell, tests active-mesh invalidation after a real block edit, and checks that
  dynamic custom chunks bypass the cache. It restores its single edited block.
- `performance-420 start LABEL [SECONDS]` records actual world-frame CPU/GPU,
  frame intervals, ticks, terrain builds, map work, chunk disk reads, generation
  and population. The default is ten seconds; reports stay in the clone under
  `power-beta-data/reports/performance-420`. GPU queries never block and sample
  storage is bounded. `turn LABEL` rotates two degrees per tick; `travel LABEL`
  requires an already flying or Spectator player and moves half a block east per
  tick. Both restore their owned pose on completion. Run the same travel twice
  after settling to distinguish new terrain from explored terrain. Use `status`
  or `stop` to inspect or cancel. Keep the disposable window focused and use a
  real GPU for performance comparisons; the report records its renderer.

- After `new-world`, run `spectator-inventory-404`, `spectator-containers-404` and
  `commands-403` for 4.0.4. These check blocked drops, retained full-data cursors,
  immutable native-style container views, fuzzy token replacement and captures.
  The old spectator-inventory-401 command now follows the no-dropping behavior.

- After `new-world`, `release-322 ui` checks direct Options return, manual drafts and
  the single-row zoom footer. Use `sidebar-prepare`, physical Tab hold, `sidebar-held`,
  physical release and `sidebar-released` for sidebar input and the world-only Mobs lock.
  For both `flight-creative` and `flight-survival`, hold W, tap left Ctrl, run `land`,
  wait for native ground collision, then `land-check`. Release W and run `stopped`.
  These phases edit only the disposable test world.
  After saving Mobs On and restarting the clone, `release-322 lock-read` checks persistence.

Build after the root JAR with `./gradlew -p validation-mod --no-daemon build`.
`sorting-472 capture` captures the Inventory sorting group at large and 320-wide
GUI sizes and checks the new restock row's order and default in all three bases.
Run it before `inventory-tools-400 native`, which also checks hotbar top-ups,
empty/full/oversized slots, native data, protected/preferred slots, reverse order,
chest/dispenser exclusions and canceled/stale durable plans.
`particles-472 capture` records the unassigned control and saved particle setting.
`particles-472 native` checks both native emitters, saved/temporary state combinations,
unrelated effects, global suppression, HUD state and menu isolation. For physical
input run `arm`, tap F10, `off`, tap F10, `on`, then `finish`. The lifecycle fixture
includes this override and its real world-exit reset.
`python3 validation-mod/tools/gui_cursor_472.py GAME --display :N` checks queued
gameplay motion at native chest, inventory, pause and chat openings with both mouse
helpers. It compares immediate/later logical and physical positions, post-open
movement, inventory-looking restoration and menu navigation. `--observe --skip-drags`
records baseline failures. Run only against a focused, muted disposable Xvfb clone.
`release-171 picker` checks search autofocus and immediate typing in every block/item
domain at narrow/wide sizes. `sorting-403` also checks the embedded preferred-item picker.
`particles-472 positive` checks all17 live positive values, previews and Cancel;
`positive-save` checks native Apply/reopen and restores the original document.
`snow-472 capture|native` checks direct snow replacement, bucket exchanges,
Nether evaporation, clicked-face orientation and unchanged snow-layer behavior.
`ui-473` runs at a muted disposable title screen. It checks the block-rule hover
paint across labels, tool controls and Remove, plus clean/edited Direct Connect
and Add Server Escape routes and unchanged server data. Captures include 320x240
and 854x480 layouts, so the native window must be at least 1708x960.
`boat-turn-473 native|observe` holds full steering lock in both directions with
every speed/steering/protection/placement setting combination. It samples the
actual boat and player renderers at five fractions per tick in first/back/front
views, records rider body/head and camera angles, and checks render-state isolation.
Run in a muted, focused disposable world outside free look/freecam and vehicles.
It temporarily builds and restores an elevated pool, translating the rig between
ticks to keep the native motion on that uniform test surface. `observe` writes
the same summary and full-speed improved-steering CSV without failing on jumps.
`trapdoor-climb-473 native` checks every open/facing/ladder-metadata combination,
ordinary ladders, missing/mismatched support, multiplayer isolation, native upward
climbing and ladder fall/sneak limits in all four directions. It also verifies
that toggling the feature preserves native trapdoor placement eligibility and
orientation. The backed-up fixture blocks and player state are restored.
`trapdoor-climb-473 capture` records the setting at 320x240/854x480 and checks all
base defaults. The rule follows installed 26.3 client SHA-1
`e877b6a07acd633fb3bb475002175cec036e7b87`: open trapdoor, ladder immediately below,
same facing. Trapdoor placement and support rules are unchanged.
`crouch-reach-473` uses real crouch ticks, the native singleplayer interaction
manager and a native right click to place beside a wall three blocks below its
supporting top block, in all four directions. It proves the lowered-eye target is
beyond Beta's four blocks and inside modern Survival's 4.5 blocks, verifies the
old ray misses, and records native placement, item-data/count and fixed feet.
It checks feature-off/standing scopes, entity/custom/Creative ranges, foreign and
remote players, compact poses and detached-camera exclusion. Terrain, owner,
camera and settings are restored; only the disposable probe inventory changes.
`vein-progress-473` accumulates real native mining progress to 90% normally, then
holds crouch and finishes. Only that block may break. It also checks full-cost
veins, crouch release/reacquire, tool/config/pause/lifecycle ownership loss,
target changes, native cancel/restart, Crouching only off and a disabled path with
zero qualification reads. A separate native manager verifies the injected progress
bridge against actual partial damage, other targets and native cancellation.
All breaks use native held mining, including native
wear and coal drops. The disposable probe, original terrain/settings and only
the fixture's own dropped items are restored or retired.
`sprint-472 capture` checks the multidirectional setting and base defaults. Run
`arm`, hold F9, `native`, release F9, then `finish` for eight native movement/jump
directions, disabled behavior and permission revocation.
Install the resulting validation JAR only in a disposable Power Beta clone.
Fixtures can replace settings and edit worlds. They are never part of the export.
Mute the clone before launch and route any audio checks to a silent sink or capture device.

After `new-world`, `release-321 ui` checks direct Minimap sidebar entry, narrow/disabled
fallbacks, manual drafts, native Escape/reopen/Cancel/Apply, toolbar ownership and slider
save boundaries. It also checks exact zoom levels, Undo, Defaults and dirty exits at narrow
and wide sizes. `release-321 audio` checks every Extra sounds preview and full decoding of
all twelve current bucket variants through the game's codec. Keep the clone on a silent
sink. `release-321 steps` checks native footstep thresholds, flight, multiplayer and the
live Freecam HUD provider. `release-321 zoom` checks exact decimal endpoints, bounded
terrain paints and retained coverage while moving during blocked target loading.
`release-321 zoom-write`, quit/restart, then `zoom-read` checks durable exact levels and
restores the original preferences. `zoom-watch`, a physical Zoom in press, then
`zoom-watch-check` records intermediate native rendered frames without per-frame I/O.


4.0.1 native checks, after `new-world`:

- `spectator-inventory-401` checks Creative permission switching, native item data, offhand, crafting, open-inventory dropping and closed/world restrictions. It captures the inventory views and restores fixture state.
- `sorting-401` retains historical pre-4.0.3 draft and geometry checks. Use `sorting-403` for the current sorting editor.
- `recipe-401` reproduces empty-offhand swapping with the book open, native dropping during a prepared fill, subsequent crafting and accurate capacity/busy/recovery feedback. Run in actual Survival. Its final controlled callback-failure check verifies rollback and failure shutdown.
- `held-light-400 mining` checks rendered lighting while breaking a real block with an offhand torch, including section seams and separate refresh/preparation budgets. Keep the muted clone focused until `held-light-400 status` reports completion.

4.0.2 checks, after `new-world`:

- `sorting-layer-402` retains historical hotkey draft/save expectations from 4.0.2. Use `sorting-403` for current immediate publication, modal ownership and captures.
- `commands-403` checks live Wooden Planks aliases, the last partial/complete suggestion row and native Tab completion without executing a command.
- `sorting-403` checks immediate hotkey layout/preset publication, slot double-clicks, the Item/Clear/Reset row, ordinary menu drafts and Escape returning to the same native container. Captures and a native render observer verify that modal layers skip the underlying inventory.
- Run `controls-403 open`, hold W and Tab in the disposable window, then run `controls-403 check` and release both keys. It checks actual held movement during recipe search, inventory mob-head priority, compact glyph bounds, both Creative Survival recipe-button styles, hidden Creative hotbars and pause-menu map/photo returns. `controls-403 cancel` restores an unfinished setup.
- `recipe-402` checks recipe-cell craft-one, grid ingredient removal, wheel quantity/inversion, durable 2x2 storage fallback, capacity refusal, native item data, callbacks and stale-plan cancellation.
- `container-offhand-402` checks offhand geometry and native ownership across every Beta container, double-click gathering, pickup refill priority, transfers, disabled extraction and narrow/wide captures.
- `fluid-sounds-420` requires the verified silent Pulse sink and muted client. It checks native lava/splash/swim conditions and particles, all eighteen registered decodes against the pinned native codec through EOS, previews, subtitles and selected-base settings without saving preferences. Codec evidence reports source granules and decoded durations separately because Beta's native decoder can omit tail packets or retain padding.
- `kept-load-420` checks native signed-byte count wraps, exact item/slot conflicts and source-evidence retention on unregistered scratch players. It leaves live recovery state untouched.
- `tool-whitelist-420` captures the Allowed tools picker at 320 and 640 pixels and checks isolated sword exclusions, Done and Discard without changing items or saved settings.
- `command-names-402` checks live registry parsing and completion for plain and explicitly qualified item/block names, preserving inventory and settings.

4.0.0 native checks, after `new-world`:

- `recipe-400 registry`, `crafting-native`, `furnace-native` and `visual` check native recipes, metadata, safe placement and wide/narrow UI captures. Run `furnace-rollback` last because it deliberately exercises failure shutdown.
- `inventory-400 native` checks offhand full data, death snapshots, journal-lock failure, slow durable writes and callback rollback. Run `persist-start`, quit and restart the disposable client, load the same world, then run `persist-finish` for process persistence.
- `inventory-tools-400 native` checks sorting, pointer-selected hotkey targets, matching transfers and native slot ownership. `headers` captures single/double chests at narrow and wide sizes, verifies button clearance and checks that native item tooltips cover the controls. `modal` checks Creative and recipe-modal input exclusion.
- `auto-tools-400 native` exercises tool selection/whitelists, instant-break exclusions, borrowed shovels, vein ownership, main/offhand restocking and cancellation through real native callbacks.
- `subtitles-400 native` checks muted sound events, native/freecam directional bases, lifecycle clearing and bounded event bursts.
- `saved-hotbars-400` checks all nine native rows, slow durable loading and foreign/permission cancellation. `death-restoration-400` checks owned rollback, foreign callbacks, pending claims and kept-player transfer.
- `settings-400 native` exercises actual Options resets in all three bases, nested HUD drafts, Undo/Discard/Apply, saved-hotbar retention and subtitle renderer visibility. It captures narrow and wide controls for review. `placement` checks default subtitle avoidance and the first drag/nudge plus Undo.
- `input-400 prepare CASE`, `state`, `check-held`, `check-repeat`, `check-partial`, `check` and `stop` support OS-driven Save/Load, repeat/release-order, row-priority and offhand checks. The fixture observes real production handlers without calling them. Preserve ownership until `stop`; it restores temporary bindings, inventory and saved user data.
- `offhand-actions-400 native` checks actual bow, ammunition, fishing, food, placement, bucket and map ownership through Minecraft's use pipeline. `visual` captures normal first/third-person frames and map equip transitions; wait until `status` reports completion. `stop` restores the captured state. Its temporary maps use memory-only storage and never allocate saved map IDs.
- `held-light-400 start` runs timed native renderer phases and writes captures and CPU/GPU measurements. Keep the disposable window focused until `status` reports completion. The fixture waits only for its own stereo texture reload. `capture-pair` runs a bounded multi-tile cold/warm pair; `capture-cold` and `capture-warm` check capture ownership.
- At the title screen, `world-tools-400 native` checks actual menu visibility, verified backup/copy, concurrency, unsupported data and symlink refusal. `create`, then `created`, opens its recreated test world; `cleanup` removes only files bearing that run's token.

Inspect failure counts as well as `COMMAND DONE`. Keep ownership records until fixture cleanup completes.

4.7.4 checks in a muted, focused disposable client at least 1708×960 pixels:

- `picker-474 capture`, then `picker-474 check` covers nested Required tools and all item/block picker domains, selected/unselected hover, full row bounds, isolated drafts and modal hover suppression at 320/854.
- `flight-474 native` checks real native bob matrices, walk/fall interpolation, flight velocity handoff, no-op writes, save restoration and ordinary falling. `flight-474 arm`, double-tap the native Jump binding, then `flight-474 check` covers actual input while falling. Arm temporarily grants the required world rules and restores them on check; finish the armed check before another fixture.
- `boat-turn-473 observe` records a baseline; `boat-turn-473 native` requires smooth torso acceleration, native recursive vehicle ticks, partial-frame mouse movement, full-turn wraps and exact camera/position/render boundary continuity across 32 settings/direction combinations.
- `cape-gallery-473` captures backward, sideways and minecart native poses before `cape-checks` validates actual starts/stops, full strides, armor clearance, disabled native transforms and rendering without simulation writes. Both fixtures use deterministic bundled textures.
- `trapdoor-climb-473 native` includes unsupported four-direction passage through open leaves, descent/retreat, disabled/invalid/nonplayer/multiplayer collisions and unchanged placement.
- `crouch-474 capture`, then `crouch-474` covers conditional settings/search at 320/854, all Modern crouching/camera combinations, native perspectives, press/release/live changes, reach, targeting, flexible placement, physical projectiles, modern bow release, reload and forced low-pose safety. Also run `camera-target-448`, `physical-pose-448`, `placement-pose-448`, `native-y-reporting-448` and `mining-overlay-448 run` for the shared contracts and crack geometry.
- `cave-map-473 capture`, then `cave-map-473 run` includes square reset/standard gap checks and tooltip-free slider/reset captures at 320/854, plus native cave sampling, height controls and freecam behavior.

Write a command to `.minecraft/power-beta-validation.command`. Results append to
`power-beta-validation.log`; wait for `COMMAND DONE` and inspect failures.

- `creation-rules` now renders the actual Custom editor at narrow and wide sizes,
  checks isolated drafts, preset copying and world save/reload. At the title screen,
  `release-300-rule-editors` renders the same standalone editors at three GUI sizes,
  including a saved test world without opening it. `release-300-mining-air` exercises native empty
  clicks, temporary preference inversion, immediate held mining, unrelated cooldowns
  and multiplayer authority. `release-300-map-light` checks radius and scan budgets,
  native spawning floors, clipped overlay pixels and zero disabled survey work.
  Run mining and map-light checks only in a loaded disposable world.

- After `new-world`, `release-300-exact-frames` compares both border shapes pixel-for-pixel
  against reference atlas operations at four sizes and two scales. `release-300 refinement`
  also checks stationary visible updates behind missing tiles with one upload per frame.
  `release-300-ui-polish`, `release-300-waypoint-polish`, `release-300-sprint-polish`
  and `release-300-extra-sounds` check native picker modals, pause shortcuts, waypoint
  actions/drafts/commands, mode-owned stamina/FOV/HUD, and successful action sound events.
  `release-300-sprint-polish` also checks native-height stamina sprites, pause visibility,
  combined/separate HUD anchors and visibility, immediate drag/nudge behavior, preview
  pixels with gameplay disabled, Undo and Discard. `release-300-stamina show|pause|editor`
  temporarily arms a visible partial reserve for visual checks; `release-300-stamina restore`
  restores settings, world rules and player mode afterward.
  `release-300-freecam-commands` checks native chat selection/edit/undo, denied rules
  and camera-ray navigation in a restored loaded chunk. These checks restore settings
  and use only the muted disposable world.

- After `new-world`, `release-300-rerelease` checks active-tab highlight clearing,
  native minimap drag/release and Cancel, RGBA/wheel draft transfer and native release
  ownership at 320×180 and 640×360, minimap arrow policy and defaults. It also invokes
  the actual camera setup across walking phases and compares nearby/800m waypoint
  labels with bobbing on/off. Optional phases: `ui`, `hud`, `colors`, `camera`, `defaults`.
  Focus the muted disposable client first; preferences and native camera state restore.

- After `new-world`, `release-300 ui` checks the actual Related control/setting
  navigation and retained HUD draft, minimap appearance Undo/Cancel/Done and temporary
  toast suppression, nested RGB/opacity editing for every stored color type, World Map
  context actions, Waypoints modal ownership and native screenshot output. Individual
  phases are `navigation`, `hud`, `colors` and `map`. Captures use 1280x720 and, when
  the isolated display is large enough, 5120x2160. Resize and repeat `map` if the wide
  check reports SKIP. Reports stay in `power-beta-data/reports/release-300`; the native
  map screenshot also stays in the clone's `screenshots` folder.
  `caves` checks native loaded-column floors, thick ceilings, exact same-layer height
  namespaces and surveyed void, restoring every edited block. It also checks fast/fancy
  native tree canopies versus solid roofs and verifies full-bright toggle/restore pixels
  in retained minimap, World Map and HUD-preview buffers without rewriting terrain. `sprint` checks real
  Creative/Survival takeoff, held/released sprint keys at 100% ground speed, actual
  flight displacement, `/fly` reset order, movement/menu cancellation and denied flight.
  `background` checks independent minimap/World Map buffer release, immediately inert
  sampling/palette/radar/path, bounded dirty-cache retirement, zero accepted worker tasks
  across fresh all-off ticks, independent world/death waypoint storage and explicit
  Waypoints loading. It polls once per native tick and restores the original screen and
  preferences after `RELEASE300 BACKGROUND COMPLETE`; `COMMAND DONE` only confirms
  dispatch. `background-stop` restores immediately. `state` includes this phase and the
  accepted-task counter. Captures temporarily use consistent native/enhanced GUI scale
  2 and restore it without saving; test actual scale 4 separately at the native window.
  `map-interactions` checks scale-line native pointer offsets/release ownership, the first
  destination Clear hit target, four-second waypoint deletion confirmation and notice expiry.
  It shadows waypoint state and restores it before any store save. `map-interactions focus-arm`
  leaves a scale drag armed; move focus physically away, then run `map-interactions focus-check`.
  `map-interactions paused` observes real native ticks until paused world time remains fixed
  while terrain sampling progresses; wait for `RELEASE300 MAP PAUSED COMPLETE`.
  `map-interactions stop` restores an armed interaction screen without verification.
  For native 5K drag timing, open the map, run `framecap 60` then `pan-start`, perform
  a continuous physical left drag, release and run `pan-check`. Repeat at `framecap 125`.
  The 1024-frame in-memory ring reports actual map render FPS, native tick rate, distinct
  view-update Hz and median/p95 frame/change intervals; CSV/JSON are written only by
  `pan-check`. It asserts view updates exceed 20 Hz and distinguishes slow full-map
  rendering from tick-bound panning. `framecap restore` restores the original in-memory
  cap. No cap command saves preferences. `state` reports the OpenGL vendor/renderer.
  Prefix these commands with `release-300 `.
  Focus the muted isolated client first. Keys, settings, player data and world rules
  restore afterward. `state` prints read-only map/cache/worker/sprint metrics;
  `open map|hud|waypoints` leaves the requested UI open, and `capture NAME` saves its
  current logical size at 2x resolution when the isolated display has room.

- After `new-world`, `release-261 terrain` checks native shallow/deep water, glass,
  ice and thin/full snow in loaded columns. `cadence` checks 1/5/20 Hz sampling,
  periodic native edits and column budgets using disposable caches. `pose` checks
  interpolated native positions and wrapped heading without changing simulation.
  `render` checks the minimap FBO and GL restoration across GUI scales, shapes,
  rotation, opacity and terrain styles, followed by native text rendering.
  `textures` runs the native texture-pack switch/restore check and needs the bundled
  `1.14 Textures.zip`. Prefix each phase with `release-261 `.
  `rules` runs `/gamerule allow_sprinting true` and `/gamerule allowSprinting false`,
  verifies each durable metadata save and immediate cancellation with chat open,
  checks unchanged global settings, other rules, difficulty and player mode, then
  restores and verifies the original rules. It does not prepare the map scene.
  `scene` prepares water, glass, ice and snow patches at X/Z 16–31, Y 105, and opens
  the HUD for screenshots. `open` opens the world map; `state` reports its cache,
  column count and errors. These fixtures replace blocks only in the loaded scene
  chunk and leave the scene/map preview preferences available for inspection.

- `release-260 menus` checks Map/HUD routing, isolated drafts, preview rollback and
  sprint defaults. After `new-world`, `map` checks loaded-only sampling, native
  terrain edits, caves and GL restoration; `sprint` compares actual native travel,
  jump impulses, cancellation and stamina NBT. Prefix every phase with
  `release-260 `. Use `save`, restart and `saved` for waypoint/stamina persistence;
  `open` and `state` support physical map/HUD input and bounded-cache checks.
  `boats` verifies that using a held boat on empty or occupied boats preserves native
  interaction and the held item in Survival and Creative.
  `ui` checks pointer closure, context ownership, coordinate validation and border
  export; `effects` checks native dust, combat knockback and independent sprint FOV.
  `lifecycle` checks actual Nether travel and retained data while maps are disabled;
  `textures` switches native texture packs and verifies restored map colors.
  `perf` measures bounded sampling, radar and drawing during repeated traversal.
  `native` and `raw` select GUI mouse helpers for physical map gestures.

- After `new-world`, `release-251 boats` checks native item placement with the fix
  off/on, both steering and speed settings, source/flowing-water blocks, cardinal
  and diagonal bearings, first-tick interpolation, actual mounted forward movement,
  multiplayer authority, defaults and durable Apply. Restart the muted clone and run
  `release-251 saved` to verify the saved Off preference.

- After `new-world`, `water-253` compares actual player ticks and displacement
  with modern water response, including currents, bindings, modes and live changes.
- `swimming-300` checks official 1.21.1 water/land sprint equations against native
  ticks, all four water-setting/rule combinations, pitch/Jump/descend, one-block
  tunnels, surface starts and exits, forced crouch, revocation, save/reload,
  native player/armor model rendering, particles and unloaded-terrain checks.
  Focus the muted disposable client first. The fixture restores its scene blocks,
  player, keys, world rules and preferences; it never saves global settings.
- After `new-world`, `release-253` exercises native Creative boat/cart press and
  held-use paths, quick clicks, native item preservation, Survival use, ridden-boat
  frustum/occlusion rendering and cape alignment. Run `release-252` for cart and
  inventory regressions. Use only the muted disposable clone.
- After `new-world`, `release-252` checks Spectator/freecam selection and targeting,
  unchanged access rules, moving ridden-cart rendering across culling samples with
  either speed, native armor Shift-drags, cursor/NBT/count preservation, slot limits,
  full inventories, disabled gestures and cancellation.

- `release-250 setup` checks the fresh first-launch chooser and one-time save.
  `defaults` checks all three complete loads, 4x GUI scale, reset bases and delayed
  foreground tooltips, and exports their full setting comparison; `ui` checks nested F3
  selection, range dragging, presets, exit prompts, compact toolbar and pane visibility,
  launcher search/reset behavior, scrollable Defaults choices and responsive rule editors.
  `audio` checks skip labels. After `new-world`, `world` verifies existing rules
  survive default loads and captures the title reset modal with world depth enabled.
  Restart and run `saved` for durable preset/setup checks. Use a silent output.

- `release-242 ui` checks Interface grouping, responsive toolbar rows, preview-click
  selection, draft isolation and centered creation rules. After five seconds,
  `release-242 selection` checks persistent selection and deselection through empty
  preview space, another element, setting labels and controls. `release-242 audio` checks
  waiting-track stability through 80 settings edits, exclusions and playback.
  After `new-world` and `title`, `release-242 saved-rules` checks centered saved-world
  rules without metadata writes. Use a muted disposable client and silent output.

- `release-241 ui` checks Interface search placement, transient preview toggles,
  responsive layout, editor memory, linked F3 resets, Clear logo/Undo and entity tags.
  `gameplay` checks pause across all dimension policies, native dimension travel,
  paused auditions and the initial photo zoom. `drag-setup` reports native mouse
  coordinates; perform real drags, then `drag-check` and `drag-save`. Restart and run
  `saved`, load the world and run `live` to check both persisted columns.
  `hotbar-setup`, hold F8 until `NATIVE HOTBAR PREPARED`, release, then `hotbar-result`
  checks first-release-tick publication. Run `release-171 hotbar` for rollback,
  cancellation and stalled-disk coverage. `forest`, `tag-project` and `tag-hide`
  prepare the native forest/cow capture and record its native entity-tag projection.

- `release-240 hud` checks search editing/navigation, responsive previews, draft isolation,
  individual resets, title grid sliders, click sounds and temporary F3 reorder/Undo/gaps.
  `release-240 menus` checks title versions, logo clicks while the settings writer is
  stalled, Interface rows, native world rename and metadata preservation. Create a
  disposable world first, then return with `title`. Run `save`, restart and `saved`
  through `release-240` for F3 ordering/visibility/size persistence.
- `release-240 forest` locates untouched generated Forest terrain with 12-chunk
  rendering, noon and clear weather. Capture the settled native window at 2560x1440
  without overlays or image edits for the HUD asset.

- `release-230 refinements` checks native title clicks through every preset/style, reverse cycling and retained retro data; inline custom version text; a continuous panorama clock; and pixel-identical native dirt headers/footers.
- `hud-responsive-230 layout`, `ghosts` and `drafts` cover responsive splits, the background switch, delayed tooltips, disabled-cluster outlines and dragging, individual resets with Undo, and nested color isolation with automatic/manual Apply and Save/Discard. Use an isolated display and client of at least 3440×1920 for the large captures.
- `hud-responsive-230 forest` prepares an anonymous forest-biome scene for a clean native-renderer background capture. Use a muted disposable instance at 2560×1440; keep the HUD hidden and first-person view. Capture only the scene, never menus or fixture output.
- `release-230 menus` checks native/raw pointer preservation through menu returns in windowed/fullscreen modes, native music-button and status-link dispatch, complete HUD selector coverage, shared group collapse/expand, all four reset scopes through the Undo button, audited HUD previews and modal input. Run on the isolated display after `set native.music 1`, retaining Master volume zero and the muted null output.
- `release-230 check` exercises HUD dragging and every editor tab, grayscale dropdown pixels, paint/erase strokes, filtered instant brush selection, swatches, inline rotations, individual appearance resets, divider resizing, preset save/load/removal, undo, draft warnings, Apply/Discard and main-menu panorama backgrounds. It captures narrow and wide screens under `reports/editors-230`. Run `save`, restart, then `saved` for editor persistence.
- `light-performance-230` compares batched light numbers against the previous native font renderer at all four rotations, checks pixel differences and records median/p95 draw timings for 2,048 labels. Run `overlay-setup`, `overlay-check` and `toggle-saves` for native light sampling, GL restoration and deferred writes under a stalled disk. Use a muted disposable world.

- `release-220`: flight units/order/defaults, retired switches, settings/library searches, in-group divider geometry at narrow/wide sizes, reported command origins, mode-aware camera collisions and solid/translucent head draws. Run after `new-world`.
- `release-211`: daytime and nighttime bed respawn, native sleeping and bed occupancy, HUD order, merged panorama settings, live preview, immediate selection and manual Back/Escape. Run after `new-world`. Then use `title` and `release-211-editor` for the native Select world > Edit route, dirty-exit confirmation, durable saves, preserved world name/player data and future-format recovery UI.
- `title-alignment`: captures every title style at narrow, wide and odd GUI widths, measures the rendered lettering against the screen center and verifies retro customization is preserved. Requires a muted disposable client at least 1280×840 pixels.
- `release-210`: world-rule sliders/defaults, retired globals, HUD group visibility, Creative/Survival/Spectator `/fly`, native non-flight gravity/jumping/walking, permission revocation, saved native flight data, sleep thresholds, immediate panorama selection, official texture uploads, all title styles and narrow/wide picker screenshots. Run after `new-world`.
- `release-202`: camera/leaf reset defaults and actual saved-world Creative badges,
  including old cheats, Spectator-only and unsupported metadata without changing saves.
  `freecam-motion setup|start|stop` records bounded frame timing, camera movement and
  rendered origins for physical ascent/descent checks; reports stay in the clone.
- `release-201 check`: patch defaults, retired controls, chest choices, percent editing,
  creation geometry, native player/mob trampling with every footwear class and server
  ownership, and front-view/freecam HUD combinations. `keys` and `state` support
  physical F4 and F3+F4 checks. `export-icons` captures the bundled grayscale
  mode icons with the native renderer; this is an offline asset-generation command. Run after `new-world` in the muted clone.

- `world-rules`, `rule-behavior`, `creation-rules` and `quick-transfer`: rule storage,
  permissions, native gameplay, searchable creation drafts and item/NBT interactions.
  Run after `new-world`. `rules-restart prepare`, restart the clone, then
  `rules-restart verify` checks all rules, difficulty, modes, dimensions, presets
  and crafting inputs with native item data and full counts.
- `compatibility-defaults`: crafting-input persistence and legacy reads, live
  door/sign stack limits, and vanilla-server overrides without changing preferences.
- `python3 validation-mod/tools/quick_transfer.py GAME_DIR --display :98` checks
  real Shift-double-click gestures with native/raw input, both release orders,
  cancellation and matching-item conservation. Use the isolated muted Xvfb clone.

- `water-terrain`: first place the disposable camera near X/Z 32/32 and let its render
  grid settle, so the fixture section at 32/80/32 exists. Inspect GPU color endpoints, 1000 crossings without queued builds or
  uploads, slider preview/Cancel, shader uniforms, night/roofs and native terrain edits,
  including torch-lit deep water at dawn and roof changes below native light's reach.

- `release-176 camera`, `flight`: rendered-camera water fog/FOV, third-person distance,
  free look, stereo/freecam, separate darkness preview/Cancel and actual auto-flight
  displacement with manual camera input isolated. `save`, restart, then `saved` checks
  independent persistence. `scene-above` and `scene-water` prepare visual comparisons.
  `scene-zoom`, hold F6, then `zoom-check` verifies real zoom input. `scene-walk`,
  unfocus the test window, then `focus-check` verifies inventory flight displacement.

- `release-175 oxygen`, `lighting`, `flight`: oxygen refills, native Survival drowning,
  bubble suppression, day/night and roof lighting, unchanged simulation light, render-thread
  isolation, live preview/Cancel, and frozen-flight animation continuity. Run after `new-world`.
  Use `save`, restart, then `saved` for underwater-darkness persistence.

- `release-171 hotbar`: blocked journal writes, commit ordering, native NBT, bounded
  rapid input, selection preservation, inventory edits, menus, focus, world/player
  changes and submission/commit timings. `failure` injects a full journal and verifies
  failure shutdown; restart afterward. `camera` checks floor/slab head coordinates,
  spectator terrain clipping and free look. `fire` checks creative fire priority on
  every face, held mining and mode permissions. Run after `new-world`.
  `spectator-scene` and `freecam-floor` prepare actual renderer captures.
  Include `freecam-handoff` to check close-range player-body rendering.

- `interface-170 check`: shared F3/HUD eye/feet/head-base policy, ghost visibility,
  non-cheat full bright, search chevrons and cluster labels, native/custom text selection,
  and independent UI cursor preview/rollback. Run after `new-world`.
  `ghost-freecam`, `ghost-spectator` and their `-look` variants prepare visual head checks.
  `text`/`state` support real mouse/clipboard checks with native and raw input.
  `keys`/`key-state` bind F20 to the temporary click-mining override for physical input checks.
  Use `save`, restart, then `saved` to verify persisted preferences and cleared temporary state.
- `mining-170`: actual torch/shovel mining, most-worn tool selection, breakage and exclusions;
  vein time percentage/minimum, obsidian-speed composition, per-block wear, tool breakage,
  limits, cancellation, torch integration, fire spread, and temporary click-mining lifecycle.
  Run in a focused disposable client after `new-world`.

- `release-162`: creative preview reach in survival, creative, spectator and freecam,
  independent block/entity limits, interpolation and occlusion; slab settings placement;
  F3/custom HUD camera coordinates, facing, biome, chunk, light and slime-chunk data;
  unloaded terrain and immediate restoration on exit. Run after `new-world`.

- `freecam-preview check`: detached chest, double-chest, furnace, dispenser and
  minecart targeting, obstruction, reach, unloaded chunks, native NBT and HUD
  entry/exit restoration. Run after `new-world`. `setup` binds C to freecam and
  P to preview, then enters freecam facing a test chest. Use `state`, `hud-hidden`,
  `normal`, `off` and `exit` for physical F1, preview-key, focus, menu and world-exit checks.
  `python3 validation-mod/tools/freecam_preview.py GAME --display :N` runs those
  physical checks on a muted Xvfb clone and captures the actual rendered HUD/preview.
  Requires ImageMagick. Inspect the menu/focus captures for unwanted preview panels.

- `release-152 check`: forward/backward auto-walk, cancellation, free look,
  freecam, inventory setting transactions and narrow/wide GUI bounds, including
  creative tabs and destroy slots. Run after `new-world`. `setup`, `state`,
  `camera-on`, `camera-off`, `cursor`, `look-off`, `look-on`, `invert`, `chord`, `plain` and `menu`
  support physical key/mouse checks. Use `save`, restart, then `saved` for persistence.
  Run the inventory mouse checks with both `raw` and `native` helpers; `raw-delta`
  injects a device delta to check gameplay and stale input after GUI closure.
  Check that only presses outside the GUI start looking, captured drags continue
  across the GUI with a hidden cursor, and release restores the cursor position.
  Check focus/screen changes and feature toggles while held; these cancel until a
  new press. `creative` and `survival` switch the disposable player for GUI checks.
- `audio-previous setup`, `start`, `active`, `second`, `state`, `gap`, `again`,
  `paused`, `preview`, `gap-preview`, `finish`: actual Previous controls during
  playback and natural gaps, history, previews and queue preservation. Supply
  two short silent OGG files named `song_1.ogg` and `song_2.ogg` under
  `power-beta-data/validation/audio-previous-152`. Wait for a blank track with a
  positive delay before gap checks. Use a muted null sink before enabling test playback.
- `release-151 check`: TNT ignition modes, collision equivalence and live toggles,
  custom collision boxes, chunk movement/removal and resumable merging with changing
  native NBT. Run after `new-world`. `release-151 fast` and `release-151 slow`
  compare dense-item ticks, explosion work and bounded merging up to 8,192 items.
  `release-151 text` checks the loaded F3, status and chat colors through actual
  glyph pixels; run immediately after launch. `release-151 light` checks full-bright
  occlusion samples and unchanged simulation light. Use `release-151 save`, restart,
  then `release-151 saved` to verify the two new settings persist.
- `release-151 sphere setup` builds a ground-level `//sphere tnt 5` scene. Wait for
  WorldEdit to finish, then run `release-151 sphere hidden` or `visible`. Append
  `-unmerged`, `-slow`, `-unlimited` or `-unprotected` to compare each setting's off
  state. Wait for `SPHERE DONE` after 600 ticks before changing the scene; the report
  includes item/TNT counts and entity tick/render median, p95 and maximum timings.

- `freecam-distance`: dropped-item and block-entity render distance follows the
  detached camera, including player movement mode, exit and disabling the feature.
  Run after `new-world`. `worldedit-navigation` also checks pillar sides, top faces
  and a corner crossing that the old quarter-block ray missed.
- `audio-exclusions`: Library retains playlist nonmembers without exposing global
  inclusion controls; explicit queue requests remain independent, and playlist
  membership changes stay in the isolated draft.

- `world-settings-check`: difficulty transactions, scope notes, permission-gated rows/tabs,
  command exemptions, input priority and Peaceful behavior. Run after `new-world`.
  `world-settings-create` creates four disposable saves through the real creation UI,
  checking the initial Creative/Survival mode against the rules preset, resize, save/reload
  and isolation from the previous world's mode or later rule edits.
  `world-settings-reload` checks those saves across switching, dimensions and restarts.
- `cleanup`: current config, world-cycle persistence, simulation and scheduled
  updates, sleep combinations, sign editing, spectator exits, item validation and
  inventory screenshots. Run after `new-world`.
- `sign-editing`: Escape and Done save/close new and reopened standing/wall signs,
  retaining all four lines and resetting key repeat. Run after `new-world`, with
  sign text improvements enabled and again after restarting with them disabled.
- `obsidian-mining`: slider endpoints, Cancel/Apply, tool and block exclusions,
  multiplayer guard, airborne penalty, real mining ticks, drops and durability.
  Run after `new-world`. For restart coverage, use `set tweaks.obsidianBreakingSpeed 61`,
  restart, and inspect `dump` before resetting to 0.
- `water-landings`: shallow source/flowing/falling water, actual gravity, bucket
  clutches, hitbox edges, fast passes, mobs, dry/lava damage, multiplayer authority
  and Cancel/Apply. Run after `new-world`, then restart and run `water-landings saved`.
- `bucket-stacks`: stack limits, native pickup/clicking/storage, fluid use, cow/squid
  milking, overflow drops, creative reuse, existing stacks while disabled and
  Cancel/Apply. Run after `new-world`; restart, run `new-world` to reload the save,
  then `bucket-stacks saved` to check settings and inventory/storage persistence.
- `freecam-handoff`: compare the actual rendered world-view matrices before and
  after the hotkey while walking, with bobbing, interpolation, sneaking, third
  person, vertical views and anaglyph eyes. Check first-frame timing, continued
  auto-walk, normal exit, first-frame player visibility and stale-pose rejection.
  Run after `new-world`.
- `death-checks`: real death causes and drops, coordinates, inventory/equipment
  snapshots, NBT/damage/full counts, queries, cheat permissions in all modes, ownership,
  full-inventory cancellation, repeated recovery and multiplayer exclusions.
  Run after `new-world`; restart and run `death-checks saved` after `new-world`.
  Run `death-checks rollback` last for partial-write rollback and failure shutdown.
  Restart, load the same save and run `death-checks retry` to recover through the inventory GUI once.
  `death-checks inventory` checks original slots, armor, overflow, occupied slots,
  native NBT, locked viewer inputs, individual/bulk claims, live permission changes,
  decimal IDs, chronological logs and narrow/wide screenshots. Restart and run
  `death-checks inventory-saved` after `new-world` for slot and partial-claim persistence.
- `keep-inventory`: cheat gating, Apply/Cancel, world NBT and dimension copies,
  real deaths/drops, inventory/cursor/crafting preservation, kept log and locked GUI,
  native NBT/full counts and death-record independence. Run after `new-world`.
  Use `keep-inventory save`, quit while dead, restart and run `new-world`, then
  `keep-inventory reload` for a complete dead-player restart and respawn check.
- `help-audit`: index and completion coverage, aliases, optional features, world
  rules, multiplayer/operator access and safe help for every available command.
- `toggle-messages`: all eleven defaults, live providers, HUD independence,
  duplicate suppression, menu silence and Cancel/Apply. Run after `new-world`.
  Use `toggle-messages save`, restart, then `toggle-messages reload` to verify
  persistence and restore every message switch to off.
- `toggle-performance`: compare toggle and HUD timings with the HUD enabled and disabled.
  `toggle-saves` checks immediate state while the disk writer is blocked, linked values,
  held keys and menu Cancel/Apply. Run after `new-world`. `toggle-saves setup` binds
  K to fast placement and J to edge protection; `setup-chord` adds Ctrl to K and F7
  for both release-order checks. `toggle-saves state` reports live state.
  `toggle-saves save` queues settings and closes the client without an explicit flush.
  Restart, run `new-world`, then `toggle-saves reload` to check and restore those settings.
- `worldedit-hand`: held variants, command snapshots, masks, inventory preservation,
  undo/redo, invalid hands and cheats. Run after `new-world`.
- `worldedit-navigation`: repeated jumps across chunk boundaries up to 255 blocks,
  real world rendering, safe cancellation, chunk comparator contracts and culling
  reads without chunk generation or canceled unloads. Run after `new-world`.
- `death-crafting`: four crafting-input snapshots, normal drops, native data,
  original-slot GUI recovery, locked views, conflicts, overflow and narrow/wide UI.
  Restart, run `new-world`, then `death-crafting saved` for partial-claim persistence.
  Run `death-crafting rollback` last for a failed recipe callback, then restart and
  run `new-world`, `death-crafting retry` for protected GUI recovery exactly once.
- `creative-vehicles`: one-hit deletion of boats and every minecart type, loaded
  inventories, repeat attacks, survival drops and spectator/multiplayer guards.
- `release-110`: history/caret/completion, spawning rules and Apply/Cancel, NBT and
  dimension copies, summon exemption, WorldEdit states/undo/redo, calculator and F3 setting.
  `release-110-pick` checks redstone in creative and survival. `release-110-flight`,
  `release-110-freecam` and `release-110-state` support physical movement and clipboard
  checks. Test both sprint-key release orders, focus loss and menus.
- `release-111`: cursor/color defaults, preview, Cancel/Apply and world override groups.
  Restart and run `release-111-saved` for persistence. `release-111-debug-on`, then
  `release-111-debug` checks facing, music and platform rows for overlaps.
  Include `release-110-spectator` in physical sprint checks for every axis.
- `portal-inventory`: default, Cancel/Apply, warm-up, screen exclusions, item counts,
  damage/NBT, and survival/creative/spectator travel with source-world cleanup.
  Run after `new-world`. Restart, load the same save with `new-world`, and run
  `portal-inventory saved` for preference and carried-item persistence.
- `crafting-grid`: crafting-table transfers, 2×2 exclusion, NBT/damage, partial/full
  grids and Cancel/Apply. `crafting-grid rollback` injects one partial-transfer failure
  and checks restoration/shutdown. Restart and run `crafting-grid saved` for persistence.
- `freecam-walk`: both activation orders, independent camera controls, opposing keys,
  player movement mode, exit and menus. `freecam-walk physical`, `state` and `focus`
  support physical input and focus-loss checks. Run these fixtures after `new-world`.
- `low-fire`: default, Cancel/Apply and pixel comparison through the actual fire renderer.
  `damage-camera`: burning, fire contact, other hits while burning, lava, global toggle,
  unchanged health/timers and death tilt. Restart and run each with `saved` for persistence.
- `auto-mine`: settings, lifecycle cancellation and live HUD state. `auto-mine setup`
  assigns M and prepares a stone wall for physical input. Use `state`, `mined`, `off`,
  `menu` and `focus` to check actual held attacks, tool wear and cancellation. Test both
  chord release orders and held keys across focus changes in the disposable window.
- `release-300-chat-break [all|chat|break]`: native wrapped/scrolled history selection,
  Ctrl+C and independent chat input; rapid Creative presses, held-repeat delays and
  unsupported, Survival and multiplayer cooldowns. Focus the disposable client first.
  The break fixture needs three empty blocks above and beside the player.
  `physical-setup` saves state and places three stones along the native view ray.
  Send two real left-button press/release pairs less than 200 ms apart, then run
  `physical-state` to check native dispatch and one break per press. Always finish
  with `physical-cleanup` to restore blocks, player state, mode, inventory and rules.
  `chat-physical-setup` selects a native history line and saves chat/clipboard state.
  Send a real left or right Ctrl+C press/release sequence, run `chat-physical-state`,
  then `chat-physical-cleanup`. Setup also prints GUI coordinates for a real selection drag.
- `command-completion`: arrow selection, immediate Tab completion and subsequent
  typing for WorldEdit and singleplayer commands.
- `chat-wrap`: all chat colors, repeated wraps, color changes, resets, plain text
  and the WorldEdit cheats warning. Run after `new-world`.
- `freecam-culling`: entity/block entity visibility, repeated toggles, player movement,
  setting disable, preserved culling preferences and world exit. Run after `new-world`.
- `creative-borders`: compare catalog row pixels and the destroy-slot junction
  at narrow and wide GUI sizes; screenshots go under `reports/creative-borders`.
- `creative-drops`: click outside the diamond tab at narrow and wide GUI sizes;
  check whole-stack and single-item drops, damage/NBT, hotbar pickup, UI borders,
  view/category tabs, destroy-slot borders and closure without duplication.
- `creative-paint`: middle-button previews and release in catalog, inventory,
  armor, chest, crafting table, furnace and dispenser; stack limits, damage/NBT,
  incompatible/output slots, cancellation and ordinary clicks. Run after `new-world`.
  Restart, load the same save and run `creative-paint saved`. Run `rollback` last
  to check partial-write recovery and shutdown until restart. `setup`,
  `physical-check` and `focus-check` support real middle-button and focus-loss checks.
- `redstone-visuals`: default, preview, Cancel/Apply, world-scope labels and all
  sixteen power sprites with default and Faithful textures, including four-pixel
  wire widths and shaded edges. Inspect the screenshots
  under `reports/redstone`. Run these four fixtures after `new-world`.
  For restart coverage, use `set visual.redstonePowerLevels true`, restart, inspect
  `dump`, then reset it to false.
- `redstone-sounds`: optional stone placement sound, survival/creative placement,
  failed placements, volume category and Cancel/Apply. Run after `new-world`.
  For restart coverage, set `audio.redstonePlacementSound` to true, restart and
  inspect `dump`, then restore false.
- `audit`, `roundtrip`, `screens`: schema, save/restore and multi-resolution checks.
- `settings-snapshot NAME`: capture all sixteen tabs, their complete row order,
  catalog and PNGs under `power-beta-data/reports/settings-review/NAME`. Use a
  disposable client window at least 1280 x 840 pixels. Captures include every
  scroll position at 640 x 420 GUI size and the first view at 320 x 240.
  Capture `before` in a world before updating the clone, then `settings-review`
  checks retained IDs, defaults, ranges, row coverage, binding groups and links.
- `new-world`, then `indicators-hud` and `indicators-creative`: live HUD states,
  inclusion/Cancel, eight catalog rows, hotbar transfers and recipe tooltips.
  `indicators-menu` checks title controls and layout. `indicators-mix`, `indicators-world`
  or `indicators-custom` starts a track; wait for playback, then `indicators-exit` and
  `indicators-playing` or `indicators-stopped`. `indicators-exit-paused` and
  `indicators-paused` check pause retention. All action names use the prefix.
- `movement-keys`, then `new-world`, `movement-setup`, `movement-checks`: key mapping,
  container reach and item conservation. `movement-inventory`, `movement-chest` and
  `movement-state` support physical-input checks in the disposable client.
- `audio-maintenance`: saved-playlist isolation, folder browsing, draft confirmation,
  duplicate imports, collapsed library groups and FFmpeg detection. This fixture
  expects FFmpeg on PATH; the unit suite covers an unavailable executable.
- `audio-presets-setup`, `audio-presets-ui`, `audio-presets-finish`: playlist editing.
  Playback steps in `AudioPresetChecks` need separate ticks between commands.
  Scrubber/editor coverage needs `audio-presets-setup`, `audio-presets-play`, wait
  for decoding, then `audio-presets-duration`, `audio-presets-editor` and
  `audio-presets-finish`. Keep playback on the verified silent sink; Finish restores
  the native music volume captured by Setup.
- `audio-groups-setup`, `audio-groups-ui`, `audio-groups-menu`,
  `audio-groups-finish`: group gains, layout and pause controls.
- `new-world`: create an isolated test world; `options PAGE`, `pause`, `title`
  open screens for inspection. `quit` closes the test client normally.

See the dispatch in `Validation.java` for focused inventory, commands, navigation
and input fixtures. Some older checks assume a particular setup; inspect their
preconditions before running them. Physical input tests require focused game
input and both modifier release orders.

- `gallery setup`, then `gallery worldedit`, `chat`, `sign`, `redstone`, `preview`,
  `carry` or `view` stages anonymous feature screenshots in a new disposable world.
  Prefix each action with `gallery `. The setup replaces nearby terrain.

For isometric capture, bind Isometric screenshot in Options, test chunk distances
2 and 8, and capture again after lighting and chunks finish updating. At scale 4,
expect 640 × 832 and 2176 × 1600 PNGs. Check negative coordinates, repeated
captures, and normal gameplay rendering after capture.

## Release 1.5 checks

- `release-150` checks settings, item merging and native item data, explosion
  protection, TNT breaking, normal/fast leaf decay across modes, catalog
  transfer, entity visibility, full bright and `/spawn`.
- `interaction-150` checks actual catalog Shift-clicks, stack settings, native
  item data and 4,096-item merging with conservation and save checks.
- `release-150 spawn-dimension` checks returning from the Nether.
- `release-150 save` and `release-150 saved` check settings across a restart.
- `tnt-performance` measures native detonation and fuse work with limits off/on.
  `tnt-performance save`, restart, then `tnt-performance reload` checks pending
  TNT recovery. `save-disabled`, then enabling `gameplay.limitTnt` at the title
  screen before reopening, tests main-menu recovery. Dispatch the reload check immediately after opening the world.
- `render-150 setup` binds J to full bright and K to entity visibility for physical
  input tests. `chord` adds Ctrl; `on`, `off`, `hidden`, `visible`, `spectator`,
  `creative`, `disable`, `menu` and `close` exercise state transitions.
- `audio-150 setup`, `preview`, `next`, `check`, `finish` checks preview restoration
  and song-label destinations. `menus` covers title/pause controls; `stress` and
  `alive` check rapid decoder cancellation. Run phases promptly on a silent output.
- `gallery-150` prepares separate scenes and captures real renderer screenshots.
  Wait for chunks to render before `gallery-150 capture NAME`.

- `gallery-web SCENE` prepares anonymous website scenes in separate locations.
  Menu actions include `menu General`, `search`, `modes`, `death`, `chat` and
  `sign-editor`. Use `gallery-150 capture NAME` after the rendered view settles.
- `gallery-detail ACTION` prepares detailed website views: `placement` and
  `placement-check`, `fence`, `slabs`, `conflicts`, `conflicts-filter`,
  `chat-select`, `chat-cursor`, `pause-music`, `music-seek`, `music-queue`,
  `items`, `items-merge`, `items-hidden`, `items-visible`, `buckets`,
  `textures-on`, `textures-off`, and related settings views. Hold G for the
  diagonal placement preview. `iso-scene` followed by `iso ANGLE` captures
  native isometric renders at successive angles for an orbit animation.
  Use a muted disposable clone and wait for rendering before each capture.
  These fixtures change worlds and settings; use only in a muted disposable clone.

- `gallery-motion section PAGE|GROUP;GROUP` opens a related-settings view for a
  feature. `scroll` records native scrolling or setting tooltips for short groups.
  `page N` exposes the remaining settings pages for modal screenshots. `pan` moves
  the player view; `freecam` flies the detached camera out from the castle. `stop`
  ends the current motion. `creative N` and `creative survival` open catalog
  categories and the survival inventory. `music-all` and `music-presets` open the
  corresponding native library views.
- `gallery-action` stages gameplay recordings for the five `placement MODE`
  previews, `roof` and `roof-row N`, `boat`, `minecart`, inventory transfers and
  equipment swaps, leaf decay, gold tools, water landings and explosion-protected
  items. Use physical input to demonstrate placement, mining and vehicle controls.
  For the mode picker, hold its modifier while recording. Water landings start
  on a diving ledge; walk off it with edge protection disabled. Prefer recordings
  that show the actual operation, such as carrying and placing a chest or pasting
  a copied selection.
  Texture captures must wait for the atlas reload to finish before recording.
  Keep a static poster for every animated gallery view and inspect recordings
  before publishing them. Never ship the fixture JAR.

- `gallery-scene ACTION` stages focused native website demonstrations, including
  the hotbar selector, slab completion, tunnel mining, sleeping, modern stacking,
  spectator speed, leaf decay and vehicle acceleration. Inspect both gameplay
  state and framing before publishing. Keep full captures before cropping previews.
  Camera fixtures include a small positioning margin above native collision surfaces;
  decimal eye-height rounding must never put a standing player inside the floor.
- Main menu recordings scroll immediately for four seconds. Capture each complete
  tab in the `settings-layout.json` order; do not animate settings-only modal extras.

- `release-160 check` checks tab collapse, cluster drafts and Cancel, HUD offsets,
  F3 daylight time and dropped-item lava protection. Run on fresh defaults.
  `release-160 save`, `release-160 exit`, `new-world`, `release-160 inactive`,
  then `release-160 stop` exercise world and game exit. Restart and run
  `new-world` followed by `release-160 saved` to verify persistence and resets.
  Flexible placement and Complete slabs retain their saved enablement on both exits.
  `placement-lifecycle check` covers all four preference combinations, unchanged
  unrelated values, held-mode cancellation, removed slab binding and menu Cancel/Apply.
  `placement-lifecycle exit N` and `placement-lifecycle stop N` queue preferences
  immediately before world exit or shutdown. After loading another world or restarting,
  run `placement-lifecycle saved N`. Use N=0..3, bit 1 for flexible placement and
  bit 2 for slab completion. These commands also verify other temporary tweaks clear.
  `release-160 hud-scene` displays independently styled clusters; `release-160 debug`
  toggles F3. `release-160 placement-water` and `release-160 placement-lava`
  place fluid in front of a target block; hold G to inspect the grid and preview.
  Use a muted capture output for every fixture. Physically test right-drag cursor
  restoration with both `release-152 native` and `release-152 raw`, and test
  auto-walk focus loss with each pause and cancel preference.
  Include complete press/move/release gestures within one tick, and held movement
  across focus loss and return. `release-160 background-key` checks queued movement
  while unfocused with auto-walk active. `release-160 hud-key`, `hud-chord` and
  `hud-mouse` bind the HUD toggle to H, Ctrl+H and middle mouse; `hud-state` records
  visibility, cluster settings and text. Test both chord release orders, key repeat,
  menus, focus loss, F1 and F3. `hud-toggle-check` verifies queued saves and Cancel.

- On an isolated Xvfb display with a muted validation clone and a world open, run
  `python3 validation-mod/tools/input_regressions.py /path/to/clone/.minecraft --display :95`.
  It checks 420 consecutive fast drags in native/raw modes, 60 gestures with motion
  immediately after release, both OS and game cursor positions, camera deltas,
  and actual auto-walk displacement through inventory focus loss. It changes
  disposable settings and terrain. The script refuses the desktop display and
  the normal Prism instance directory.
- Also test KDE/Xwayland using `tools/wayland_drags.py` and `tools/wayland_input.c`.
  Generate `fake-input.h` and `fake-input.c` with `wayland-scanner` from Plasma's
  `fake-input.xml`, then compile the helper with `wayland-client` and `libm`.
  Start a separate KWin with a private D-Bus session, config/data directories and
  runtime directory under `/tmp`, a virtual output, and Xwayland. Set
  `KWIN_WAYLAND_NO_PERMISSION_CHECKS=1` only for that disposable compositor to
  expose its test input protocol. Never set it in the user's session.
  Launch the muted clone there and open a disposable world, then pass its game
  directory, `--runtime-dir`, `--socket` and `--input-helper` to the script.
  It injects compositor input and checks another pointer movement after release;
  XTest inside Xwayland and cached LWJGL coordinates alone can miss failed warps.
- `skin NAME` looks up a public skin profile and assigns it to the disposable
  player. Wait for the download, then `skin check` verifies decoded pixels and
  the uploaded GPU texture. `skin default` checks that a bundled fallback does
  not start an HTTP download. No authentication tokens are needed.

`photo-controls open|state|layout|resize|closed` exposes photo-mode state for physical input
checks. Run `tools/photo_controls.py GAME_DIR --display :95` on a muted disposable
Xvfb clone to test native/raw panning, rotation, sliders, zoom, focus, screenshots,
exits, held free-look perspective changes and the inventory model during looking.
`menu-scrub` needs an initialized sound engine, such as after `set native.music 1`;
keep the clone routed to the muted null sink, then restore `set native.music 0`.
`menu-scrub`, `music-collapse`, `filter-navigation`, `cactus-items` and `cape-checks`
exercise the corresponding runtime controls. Load a skin with `skin NAME` and verify
`skin check` before `cape-checks`; it captures actual renderer angles without changing
saved movement data. `release-160 save|saved` includes cactus-protection persistence.

For 1.7.1 frame checks, run `release-171 spectator-scene`, wait for normal frames, then `release-171 perspective-held`. Use `normal-scene` then `normal-perspective` to check Beta still forces first person for an ordinary player inside terrain. `release-171 head-probe` captures one native head render, and `release-171 head-result` verifies changed skin pixels and writes `ghost-pass.png` in the disposable game directory.

`release-172` checks native outline draws in survival, creative and spectator, the live
outline preference and Cancel, and removal of the camera/sign UI settings. Run
`sign-editing` for native sign layout, editing limits, save/reopen and packet roundtrips,
and `release-171 picker` for ranked fuzzy item searches and all picker draft checks.

`release-173 water`, `overlay`, `editors` and `tooltip` check native splash sounds,
underwater/fire/block overlay draws, full-bright restoration, unsaved nested drafts,
and final tooltip ordering over slots/cursor stacks in both creative inventory views.
Run in a muted disposable world with the test window focused.

`release-173 fog` checks native OpenGL fog color/distance underwater with full bright,
fog-density and photo-mode controls, toggle restoration, and unchanged lava/cloud fog.
Use `fog-scene`, `fog-bright`, `fog-native` and `fog-above` for a submerged/above-water
comparison with distant markers. These scene commands change the disposable world.

`release-174 fog` also checks the underwater density slider, live percentages, full-bright
overrides and Cancel. Run `fog-save`, restart, then `fog-saved` for persistence and rollback.
`world-settings-create` checks silent initial mode selection and normal later mode messages.
`release-174 keys default|shown|debug-remap|modifier-remap|cycle-remap|chord|disabled|no-cheats`
prepares physical debug-key checks; `keys-state` writes debug state and rendered-frame counts.
Run `python3 validation-mod/tools/debug_keys.py /path/to/clone/.minecraft --display :97`
for press/release, cycling, remaps, focus/menu/world cancellation and held movement.

- `release-221 check` checks acceleration sliders and Cancel, consistent Survival/Creative feet and eye Y through flight, falls and slab/full-block
  landings, actual native flight and detached displacement in every direction, lava sinking with native item data,
  water and multiplayer guards, and native head pixels/depth behind terrain.
  `release-221 save`, restart, then `release-221 saved` verifies acceleration persistence.
  Run in a focused, muted disposable world.

- `release-222 check` compares native and flattened axe mining across all leaf metadata
  and tool tiers, diamond-shovel timing, per-block wear and tool break cleanup, seeded
  fist-equivalent drops, mode/server exclusions, mining penalties and precise flight
  response entry through right-click editors. `save`, restart, then `saved` verify
  the leaf preference and fractional values in all six flight response settings.

- `release-300 refinement` checks native coarse-to-fine pixels after panning while fine data is pending, with no world sampling or map file work.

`release-310 suite` checks map sidecar scope, related navigation, color return, manual previews, resize fallback, F3 preview and template review. `release-310 notes-write` then a real restart and `release-310 notes-read` check persisted local messages. Disposable clones only.

`release-310 polish` checks sidebar motion/release ownership, footer widths, the unhighlighted Minimap launcher and automatic untouched template changes with draft preservation. For a real pointer test, run `release-310 polish-scroll-arm`, drag the thumb at the physical coordinates written to `reports/release-310/scroll.json`, then `release-310 polish-scroll-held` while holding. Release outside the sidebar and run `release-310 polish-scroll-release` to verify cleanup and map ownership.

`release-330 ui` checks search scope/routes, sidebar source returns, shared manual drafts,
conditional World Map appearance and zoom Undo. `release-330 inventories` checks native
player, chest, crafting, dispenser and furnace minimaps, panel wheel ownership and the
observed dimming/minimap/container draw order. Use only the muted disposable clone.

`input-400` prepares and observes real Save/Load hotbar and offhand bindings without
invoking their actions. With a muted disposable client and a world open, run
`python3 validation-mod/tools/modern_inventory.py --test-root /path/to/test-root --game /path/to/test-root/clone/.minecraft --pid JAVA_PID --window X_WINDOW_ID --display :95 --suite all`.
The driver verifies the Java process, game directory, isolated Xvfb display and
window before sending input. It covers both release orders, repeat suppression,
existing row/scroll priority, Creative hover swaps, text ownership and mouse
slot/header/outside guards. Every case restores its captured settings and inventory.

`debug-410` checks Debug controls, actions and JFR recording. `debug-410 setup` prepares native key testing; `debug-410 state` reports the current key/overlay state.

4.5.0 checks use a muted, focused disposable client. Capture near-final UI before acceptance:

- `dropdown-450 capture` captures the Options popup/default tooltip at small and normal sizes.
  `dropdown-450 screens` captures all changed selector families at both sizes.
  `dropdown-450` checks the complete live choice inventory and selected-base defaults,
  isolated F3 presets, wheel/drag scrolling and sidebar release ownership.
- `photo-450 open`, `stage`, `toggles`, `player`, `state`, `middle X Y` and `stage-modal` stage
  native photo tools and modal screenshots. `photo-450 check` checks lighting restoration,
  hotkey priority, modal drafts, native matrix picking, chunk-load exclusion and bounded surveys.
  `photo-450 close` restores staged bindings. `tools/photo_controls.py` covers native/raw
  pointer input; middle click now opens location actions instead of rotating the camera.
- `map-450 open|capture|check` checks renderer bounds, defaults and shared map checkboxes.
- `photo-paused-450` checks actual photo-context teleport across loaded chunk boundaries,
  both native position histories and chunk membership before any simulation tick.
  `light-450` verifies zero hidden-survey work across F1, F3, photo and covered menus.

Keep screenshots and generated inventories with the private review report; never ship them.

4.5.1 checks run after `new-world` in a focused, muted disposable client:

- `offhand-torch-451` checks ordinary/redstone torches through both native hands,
  spawner-top attachment, neighbor updates, support removal and unchanged tool data.
- `inventory-451` checks hotbar fallback, durable journals, full item data, storage
  priority, partial grid capacity, disabled/full grids and stale drag cancellation.
  `inventory-451 prepare shift`, real Shift-drag through the logged hotbar positions,
  `inventory-451 check`, then `inventory-451 stop` checks native mouse gestures.
- `crawling-420` includes clear overhead trapdoors and forced ladder crouching,
  comparing normal descent with actual Sneak holding and safe standing restoration.
- `sprint-stairs-451` compares flat and wood/stone stair pace in both axes at
  several sprint speeds, native walking, revoked permission, camera smoothing and walls.

- `release-470-music-ui capture` writes independent playlist/footer/preview/missing-source screenshots at 854x480 and 320x240. Run it before acceptance. `release-470-music-ui check`: in a focused, muted disposable singleplayer world, checks actual Music row double-click playback through the saved playlist path, unsaved draft preservation, the shared Play/Preview preference, optional speaker icon placement and one-per-session missing-source warnings at 854x480 and 320x240. Captures footer and warning views in `power-beta-data/reports/release-470/music-ui`.

`smart-slabs-470` checks native Smart placements, material variants, held raycast continuation and stroke direction changes. `extra-sounds-470` runs real 10/15-block sprint jumps into one-deep water, ladder ascent/descent and native ladder actions. Both restore the disposable world and preferences. Run with sound/music muted and verified silent output. `extra-sound-decoders-432` now covers all 126 bundled/current extra-effect resource entries.

- `release-470-music-audio start`, `opening`, `ending-arm`, `ending`, `preview-arm`,
  `preview`, `pause`, `paused`, `off`, `off-check`, `stop` checks real native streaming
  gain for opening/ending fades, previews, immediate pause and zero-fade bypass.
  Allow roughly one second between stages on the verified silent output.

`modern-bow-470 native` checks native bow use and release in both hands, undercharge,
full draw, durability, Creative, cancellation, stale durable plans, 25 flight
positions/velocities, water, solid containment and entity damage. Run in a focused,
muted disposable singleplayer client. It restores native items, settings and owned
terrain/entities. See `docs/modern-bow.md` for the pinned 26.3 reference and manual
first/third-person pull-frame checks.

`modern-bow-470 capture` saves actual ordinary-frame full-draw images for main/offhand
in first/third person, with armor and a clear-air daylight camera. `status` reports
progress; `stop` restores the fixture early. Capture automatically restores its
state after four framesets. Images are in `power-beta-data/reports/modern-bow-470`.

`creative-bow-471` checks Creative firing in both hands with Modern bow handling
on/off, no ammunition, and single/oversized tagged arrows in the opposite hand or
storage. It verifies unchanged complete item bytes and identity, native instant
fire/flight, saved pickup prevention, Survival ammo/durability, remote authority
and main-hand Creative use with offhand disabled. Use a focused, muted disposable
singleplayer clone. It restores native items, settings and owned terrain/entities.

`creative-sword-471` checks all five sword materials against stone, instant-break
tall grass and TNT through actual native attack presses, held mining and final
block callbacks. It verifies native swings, retained tagged sword data, pending
mining cancellation, offhand swords with empty/tool main hands, entity attacks
and Survival mining/wear. Use a focused, muted disposable singleplayer clone;
items, settings, animation state and owned terrain/entities are restored.

`title-splash-471 capture|run` runs from the focused, muted disposable title screen
with no loaded world. Both commands first capture all five title styles with
splash text on/off at 854x480 and 320x240, plus the setting row. Native title
rendering uses a neutral background to isolate splash pixels. `run` then checks
pixel changes, hidden-text equivalence, preserved custom/date splash strings,
all Defaults bases and manual draft Cancel/Apply persistence. It retains custom
title design data and restores preferences. Reports are under
`power-beta-data/reports/release-471/title-splash`.
First load a disposable world, then run `title` to unload it. This initializes
StationAPI's item models for the fixture's Settings-row captures.

`numeric-sliders-471 capture|run` captures song fade and MP3 batch sliders at
854x480 and 320x240. `run` checks actual pointer drags in tens, range endpoints,
right-click precise entry, Cancel, fractional rejection and fade values above
5000ms. Use a focused, muted disposable client with a display of at least
1708x960. Options drafts and preferences are restored. Reports are under
`power-beta-data/reports/release-471/numeric-sliders`.

`audio-transport-471 capture|run` requires a focused, muted disposable world on its verified
silent Pulse sink. It enables music only inside the fixture and counts native UI
click requests for Audio/title/pause transports, row playback, double-clicks,
sample/preview buttons and preview context actions. Real stream checks cover
playing/paused audition removal, background-source restoration, preserved paused
backgrounds, history/queue ownership and blue-preview/gold-background screenshots.
Add songs checks red X pixels with/without hover, active context Add/Remove,
isolated draft Cancel and read-only Beta. Runs at 854x480 and 320x240 and restores
preferences. Captures are in `power-beta-data/reports/release-471/audio-transport`.
Run `capture` before `run`: its separate path prepares and captures Audio controls,
blue preview/gold background rows and included-song red/context controls without
running acceptance assertions. The bare command remains a `run` alias.

`music-folders-471 capture|run` scans two missing sources with the same basename and checks
both warning dialogs, one notice per path, gray names/red status, relink icon hit
bounds/tooltip and the retained context action. At 854x480 and 320x240 it captures
old-path chooser context, enforces a single replacement selection and verifies
ordinary Add folder still permits multiple selections. Creating a source between
frames must not trigger filesystem polling. Use a focused, muted disposable world
on a display of at least1708x960. Reports are under
`power-beta-data/reports/release-471/music-folders`; settings and scratch folders
are restored. Multi-root cached playback/relink preservation also has unit coverage.
Run `capture` first for independent missing-folder, heading, tooltip and relink
picker views before acceptance. The bare command remains a `run` alias.

`camera-jitter-470 raw` checks the actual loaded raw mouse helper under contention
and preserves its native polling lifecycle. `stage`, `orbit`, `stop`, `restore`
record native Survival strafing around a loaded log pillar and actual GL target
angles, with bobbing disabled for the baseline. `record`/`stop` can also observe
ordinary movement. Use a focused, muted disposable client; restore the staged
scene before other fixtures. Reports go under `release-470/camera-jitter`.

`smoothness-470 observe LABEL [SECONDS]` profiles ordinary native frames and any
manual block actions for 2..30 seconds, after two seconds of warmup.
`smoothness-470 edits LABEL [SECONDS] [BLOCK_ID]` alternates real native Creative
placement/breaking on owned air cells once per tick, then restores native inventory,
mode, camera and terrain. Allowed IDs are cobblestone4, planks5, glass20, slab44 and
torch50. Run only in the focused, muted disposable client on its verified silent
output. `status` reports progress and `stop` ends sampling with restoration.
Reports in `power-beta-data/reports/smoothness-470` include render/present/frame
interval p50/p95/p99 and >8.33/16.67/33.33ms counts, native place/break costs, block
notifications, complete terrain meshes, VBO upload/compaction/growth, allocations
and per-frame edit/build correlation. Sampling uses primitive bounded buffers and
never waits on GPU queries or writes reports during a frame sample.

Compare idle against cobblestone edits, then torch lighting updates, glass and
slabs on the same loaded terrain and window/render-distance/frame-cap settings.
Repeat each pair in ABBA order. Repeat near water with darkness100, darkness0 and
0→100, then with held lighting off/on. `water-off-check` checks that0→100 stops
optional water mesh/column work and re-enabling prepares endpoints again. Use the
existing `performance-420 travel/turn` observers for loaded travel versus new-chunk
traversal; motion/input timing belongs to the camera smoothness fixtures. Report
worst-frame work and interval tails separately from average FPS.

`music-admission-470` tests queue admission with real asynchronous native streams.
Run `start`, wait for the folder scan, `arm`, wait for old music playback, then
`missing`. After six seconds, `failed` confirms that the deleted scanned WAV kept
its queued rows and repeated Next attempts did not reopen it. Run `reload`, wait for
the scan, `retry`, wait for playback, `played`, wait for playback, then `duplicate`.
Wait six seconds before `paused`, then wait for resumed playback before `resumed`.
After another playback yield, run `edited`, wait for the audition, then `previewed`
and `stop`. The fixture checks old-source rejection even for identical duplicate
requests, startup grace while muted, queue edits during replacement, and cancellation
by manual playback, Previous, Quiet and previews. It restores the queue and settings
and removes its silent WAV. Use only the disposable client on its verified silent
output. Results are saved in `power-beta-data/reports/release-470/music-admission.json`.

`terrain-dirty-470 start LABEL [SECONDS]` records 10..30 seconds of native section
marks, clean-to-dirty transitions, dirty mesh entries and no-op entries. Start it
before travel to retain the initial work, then repeat at rest. It records bounded
section/coordinate counts, up to 24 distinct sampled marking stacks, grid and queue
occupancy, daylight subtraction, and water/held-light pass counters. The diagnostic
does not change the scene or settings. `status` reports live progress; `stop` ends
early with an invalid result. Accept only an `END` result with `valid: true` and
positive native frame/tick counts. A stopped game leaves `status: running` and
`valid: false`; zero counters alone prove nothing. These counters and stack samples
explain work sources, and are not frame benchmarks.

`sprint-stairs-451` also verifies step-assist OFF/ON and sneaking collisions. Its
warmed native move samples report thread-allocated bytes per move in
`release-470/step-assist-allocation.json`. Compare the same fixture against both
artifacts; JFR allocation sample weights alone do not establish a byte reduction.

`presentation-470 native|legacy|status` compares production pacing against the
legacy swap location without changing saved preferences. Native (the default,
also accepted as `production` or `late`) is labeled `production-late-swap-only`:
a main-thread scope around the native run-loop `Display.update()` calls defers
only their internal buffer swap. The complete original update keeps its resize
bookkeeping, event/input polling and AFTER hooks at the native location. The swap
runs after the existing Post-render limiter. Uncapped rendering bypasses deferral
and is labeled `production-native-uncapped-bypass`. Other Display calls and threads
stay native. `legacy` bypasses the production scope only in this validation mod.

`presentation-470 check` verifies one actual swap per active, visible frame with one
native update, no scope leaks and no uncapped deferrals. `reset-stats` starts a fresh
acceptance window; `status` reports counters. Exercise chat typing, inventory drags,
focus changes, window resize and F7. `fullscreen` invokes the real native fullscreen
method (key bindings may differ); run it twice to return. `outside-update` executes
an explicit unscoped native Display.update and counts its swap separately.
`vsync-on` / `vsync-off` request a swap interval; reports record the requested interval
and actual swap-call durations, without claiming physical monitor synchronization.
`off` / `stop`, interruptions/errors, lifecycle reset and shutdown restore production
pacing and the fullscreen/interval states saved by these validation commands.
Completed profiles retain the selected pacing mode for pairing.

Smoothness reports label `presentationMode` and record actual
`Display.swapBuffers` entry/return timestamps, render-end timestamps and cumulative
native tick/render sequences in `swapSamples`. `presentIntervalsMs` measures actual
swap entry intervals. `work` adds whole client ticks, full renders, event polling,
frame-limiter waits and actual swap durations. Percentiles include p1/p5/p50/p95/p99
and standard deviation. These are software swap calls, not measured monitor scanout.
Compare legacy/native/legacy/native at identical caps, terrain and scripted actions,
then check uncapped and VSync separately. Repeat screenshots and native GUI/input
fixtures. The older performance-420 update-site metric retains its historical
meaning; use the new actual-swap samples.

`vehicle-sounds-473` checks modern attack cues through native Creative removal and Survival damage for boats and all three native minecart types. It covers charged and rapid hits, final hits, repeated dead targets, rejected damage, tool swaps, sword sweeps at exact modern displacement thresholds, sprint cue order, disabled sounds, Spectator and remote ownership. Run muted on a verified silent output. The fixture restores settings, player data and its spawned vehicles/drops. `extra-sound-decoders-432` includes all 126 extra-effect resource entries, including all 21 new vehicle attack variants.

After `extra-sound-decoders-432`, run `python3 tools/verify_extra_sound_pcm.py /path/to/power-beta-validation-pcm --output /tmp/extra-sound-comparison.json` for the independent FFmpeg comparison, including official-byte hashes and authoritative Ogg granule checks.

`frames-480 run LABEL ACTION SECONDS [SLOW_MS] [STEP]` profiles whole frames between real swaps, minus the limiter's wait, and samples the main thread only while a frame runs long. Actions: `idle`, `turn`, `travel`, `edit`, `light`, `blocks`, `explode`, `sounds`, `reload` (also logs how long every section takes to rebuild) and `screens inventory|CLASS...`. Reports go to `power-beta-data/reports/frames-480`. `setup mode|window|screen|fly|gc|f3|rules|fancy|portal|look|cave|heights|autosave|quit`, `spawn NAME COUNT` and `clear` prepare a scene. Use the portal in Survival: other modes travel straight back.

`frames-480 pairs LABEL SECTIONS` meshes the nearest sections natively and with `MeshRegion` in the same tick, at three daylight levels, with and without a held torch, and compares every vertex byte and flag. Repeat it in oceans, caves, forests and the Nether, and with Fast graphics, smooth lighting off, full bright and old leaves. `frames-480 mesh LABEL SECTIONS ROUNDS` times the same work. `frames-480 gallery LABEL [SECTIONS]` meshes every native block in eight states with varied neighbours, plus everything loaded, and writes the raw vertices with textures named by sprite. Run it on two builds from one world copy to compare them, and twice on the older build first: unused normal bytes and flowing lava light vary between launches. `frames-480 ticks LABEL ROUNDS` compares which blocks receive random ticks with and without the empty-section shortcut, without running them.
