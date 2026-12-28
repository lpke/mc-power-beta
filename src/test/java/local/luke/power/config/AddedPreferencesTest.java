package local.luke.power.config;

import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import local.luke.power.audio.AudioSettings;
import local.luke.power.gameplay.GameplaySettings;
import local.luke.power.sprint.SprintSettings;
import local.luke.power.storage.PowerConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/** Existing installs gain each newer preference once. Add a preference to the list matching its bases. */
@ExtendWith(IsolatedConfig.class)
class AddedPreferencesTest {
  private static final List<String> ON_EVERYWHERE = List.of("sprint.stopAtWalls", "gameplay.modernBowFov", "title.showSplashText");
  private static final List<String> ON_EXCEPT_BETA = List.of("gameplay.boatPlacementFacing", "gameplay.bucketBlockDrops");
  private static final List<String> ON_EXCEPT_POWER_BETA = List.of("gameplay.lowerCrouchCamera");
  private static final List<String> ON_IN_POWER_BETA = List.of(
      "gameplay.modernSnowPlacement", "gameplay.modernWaterMovement", "gameplay.modernCrawling", "gameplay.modernTrapdoorClimbing",
      "sprint.sprintLadders", "sprint.multidirectional", "maps.minimap",
      "audio.seedPlantingSounds", "audio.hoeTillingSounds", "audio.bucketSounds", "audio.boneMealSounds", "audio.lavaPopSounds",
      "audio.waterSplashSounds", "audio.swimmingSounds", "audio.underwaterEnterSounds", "audio.underwaterExitSounds",
      "audio.underwaterAdditions", "audio.lavaBucketSounds", "audio.lavaAmbientSounds", "audio.playerFireExtinguish",
      "audio.ladderSounds", "audio.vehicleAttackSounds",
      "interface.pauseMapButton", "interface.pauseWaypointsButton", "interface.debugAxes",
      "offhand.enabled", "recipeBook.enabled", "heldLight.enabled", "inventoryTools.sorting", "inventoryTools.depositMatching",
      "inventoryTools.creativeHotbars", "worldTools.backup", "worldTools.duplicate", "worldTools.recreate");
  private static final List<String> OFF_EVERYWHERE = List.of(
      "gameplay.modernBowHandling", "maps.photoWaypoints", "maps.renderedArea",
      "audio.underwaterAmbience", "audio.underwaterRareAdditions", "audio.underwaterUltraRareAdditions",
      "subtitles.enabled", "inventoryTools.restock", "inventoryTools.toolSwitch");

  @TempDir Path game;

  private static Map<String, Boolean> preferences(DefaultBases.Base base) {
    var values = new LinkedHashMap<String, Boolean>();
    ON_EVERYWHERE.forEach(id -> values.put(id, true));
    ON_EXCEPT_BETA.forEach(id -> values.put(id, base != DefaultBases.Base.BETA));
    ON_EXCEPT_POWER_BETA.forEach(id -> values.put(id, base != DefaultBases.Base.POWER_BETA));
    ON_IN_POWER_BETA.forEach(id -> values.put(id, base == DefaultBases.Base.POWER_BETA));
    OFF_EVERYWHERE.forEach(id -> values.put(id, false));
    return values;
  }
  private static JsonObject section(JsonObject document, String id) {
    return document.getAsJsonObject("settings").getAsJsonObject(id.substring(0, id.indexOf('.')));
  }
  private static String key(String id) { return id.substring(id.indexOf('.') + 1); }
  private static void set(JsonObject document, String id, boolean value) { section(document, id).addProperty(key(id), value); }
  private static void assertPreferences(Map<String, Boolean> expected) {
    var document = PowerConfig.document();
    expected.forEach((id, value) -> assertEquals(value, section(document, id).get(key(id)).getAsBoolean(), id));
  }
  private byte[] saved() throws Exception { return Files.readAllBytes(PowerConfig.path()); }
  private byte[] write(JsonObject document) throws Exception { PowerConfig.write(document); return saved(); }
  private void assertUpgradeChangesNothing() throws Exception {
    byte[] before = saved();
    ConfigDefaults.prepare(game);
    assertArrayEquals(before, saved());
  }
  private void assertVerifiedBackup(byte[] original, String upgrade) throws Exception {
    try (var backups = Files.list(game.resolve("power-beta-data/settings-backups"))) {
      assertTrue(backups.anyMatch(directory -> {
        try { return Files.exists(directory.resolve("complete.json")) && Arrays.equals(original, Files.readAllBytes(directory.resolve("file-0"))); }
        catch (Exception failure) { return false; }
      }), "no completed backup holds the settings from before " + upgrade);
    }
  }

  @Test void missingPreferencesTakeTheChosenBaseOnceAndKeepEverythingElse() throws Exception {
    ConfigDefaults.prepare(game);
    var fresh = PowerConfig.document();
    assertPreferences(preferences(DefaultBases.Base.POWER_BETA));
    for (var base : DefaultBases.Base.values()) {
      var expected = preferences(base);
      var document = PowerConfig.document();
      section(document, "defaults.base").addProperty("base", base.id);
      expected.keySet().forEach(id -> {
        section(document, id).remove(key(id));
        section(document, id).addProperty("unknownFutureData", "keep");
      });
      document.addProperty("unknownRootData", "keep");
      section(document, "gameplay.crouchCameraHeight").addProperty("crouchCameraHeight", base == DefaultBases.Base.REFINED);
      section(document, "maps.zoom").addProperty("zoom", 2.5);
      section(document, "native.fov").addProperty("fov", "0.431");
      var presets = new JsonObject(); presets.addProperty("format", 999); presets.addProperty("untouched", "opaque user data");
      document.getAsJsonObject("settings").add("savedCreativeHotbars", presets);
      byte[] original = write(document);

      ConfigDefaults.prepare(game);
      expected.forEach((id, value) -> set(document, id, value));
      assertEquals(document, PowerConfig.document(), base.id);
      assertVerifiedBackup(original, base.id);
      expected.forEach((id, value) -> {
        String setting = id.replace("title.", "logo.");
        // A preference a base turns on needs its own entry there. One it leaves off may rely on the general default.
        var general = Catalog.metadata(setting).get("default");
        var fallback = value ? new JsonPrimitive(false) : general == null ? section(fresh, id).get(key(id)) : general;
        assertEquals(value, DefaultBases.value(base, setting, fallback).getAsBoolean(), "reset target for " + id + " in " + base.id);
      });

      DefaultBases.use(base == DefaultBases.Base.BETA ? DefaultBases.Base.POWER_BETA : DefaultBases.Base.BETA, game);
      assertUpgradeChangesNothing();
      assertPreferences(expected);

      var opposite = PowerConfig.document();
      expected.forEach((id, value) -> set(opposite, id, !value));
      byte[] beforeDraft = saved();
      try (var uncommitted = FileTransaction.begin(game, List.of(PowerConfig.path()))) { PowerConfig.write(opposite); }
      assertUpgradeChangesNothing();
      assertArrayEquals(beforeDraft, saved(), "an uncommitted change must roll back");

      write(opposite);
      assertUpgradeChangesNothing();
      var gameplay = PowerConfig.read("gameplay", GameplaySettings.class);
      assertEquals(!expected.get("gameplay.modernWaterMovement"), gameplay.modernWaterMovement);
      assertEquals(!expected.get("gameplay.lowerCrouchCamera"), gameplay.lowerCrouchCamera);
      PowerConfig.read("audio", AudioSettings.class).validate();
    }
  }

  @Test void partlyUpgradedInstallsKeepChoicesAlreadyMadeEvenAfterAnInterruptedSave() throws Exception {
    ConfigDefaults.prepare(game);
    var added = preferences(DefaultBases.Base.POWER_BETA);
    for (int kept : new int[] {0, 1}) {
      var document = PowerConfig.document(); var expected = new LinkedHashMap<String, Boolean>(); int index = 0;
      for (var preference : added.entrySet()) {
        String id = preference.getKey(); boolean chosen = index++ % 2 == kept;
        if (chosen) set(document, id, !preference.getValue()); else section(document, id).remove(key(id));
        expected.put(id, chosen != preference.getValue());
      }
      // Buckets once had a single switch, so the lava one follows the choice already made.
      if (!section(document, "audio.lavaBucketSounds").has("lavaBucketSounds") && section(document, "audio.bucketSounds").has("bucketSounds"))
        expected.put("audio.lavaBucketSounds", expected.get("audio.bucketSounds"));
      byte[] before = write(document);
      FileTransaction.begin(game, List.of(PowerConfig.path())); // The process ends before commit or close.
      Files.writeString(PowerConfig.path(), "interrupted");
      FileTransaction.recover(game);
      assertArrayEquals(before, saved());
      ConfigDefaults.prepare(game);
      assertPreferences(expected);
    }
  }

  @Test void everySectionIsBackedUpBeforeItGainsPreferences() throws Exception {
    ConfigDefaults.prepare(game);
    var added = new LinkedHashMap<String, List<String>>();
    preferences(DefaultBases.Base.POWER_BETA).keySet()
        .forEach(id -> added.computeIfAbsent(id.substring(0, id.indexOf('.')), section -> new ArrayList<>()).add(id));
    for (var ids : added.values()) {
      var document = PowerConfig.document();
      ids.forEach(id -> section(document, id).remove(key(id)));
      byte[] original = write(document);
      ConfigDefaults.prepare(game);
      assertVerifiedBackup(original, ids.toString());
    }
  }

  @Test void splittingBucketSoundsCopiesTheOldChoiceOnce() throws Exception {
    ConfigDefaults.prepare(game);
    for (boolean enabled : new boolean[] {false, true}) {
      var document = PowerConfig.document();
      set(document, "audio.bucketSounds", enabled);
      section(document, "audio.lavaBucketSounds").remove("lavaBucketSounds");
      byte[] original = write(document);
      ConfigDefaults.prepare(game);
      set(document, "audio.lavaBucketSounds", enabled);
      assertEquals(document, PowerConfig.document());
      assertVerifiedBackup(original, "audio.lavaBucketSounds");
      assertUpgradeChangesNothing();
    }
  }

  @Test void settingsWithoutASavedValueKeepTheirOlderBehaviour() {
    var gameplay = new GameplaySettings();
    assertTrue(gameplay.bucketBlockDrops); assertTrue(gameplay.lowerCrouchCamera); assertFalse(gameplay.modernTrapdoorClimbing);
    assertFalse(new SprintSettings().multidirectional);
    assertFalse(Catalog.metadata("sprint.multidirectional").get("default").getAsBoolean());
    assertEquals("Modern crouching", Catalog.metadata("gameplay.crouchCameraHeight").get("label").getAsString());
  }
}
