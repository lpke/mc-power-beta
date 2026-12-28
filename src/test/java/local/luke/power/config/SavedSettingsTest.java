package local.luke.power.config;

import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.*;
import java.util.*;
import local.luke.power.audio.AudioSettings;
import local.luke.power.death.DeathSettings;
import local.luke.power.gameplay.GameplaySettings;
import local.luke.power.heldlight.HeldLightSettings;
import local.luke.power.hud.InfoHudSettings;
import local.luke.power.inventory.tools.InventoryToolsSettings;
import local.luke.power.light.LightSettings;
import local.luke.power.map.MapSettings;
import local.luke.power.mining.VeinSettings;
import local.luke.power.offhand.OffhandSettings;
import local.luke.power.recipes.RecipeBookSettings;
import local.luke.power.sprint.SprintSettings;
import local.luke.power.status.StatusSettings;
import local.luke.power.subtitles.SubtitleSettings;
import local.luke.power.ui.MenuPreferences;
import local.luke.power.video.VideoSettings;
import local.luke.power.visual.VisualSettings;
import local.luke.power.world.WorldToolsSettings;
import org.junit.jupiter.api.Test;

/** Saved documents only hold what the player's version knew about, so every type must fill the rest itself. */
class SavedSettingsTest {
  private static final Gson JSON = new Gson();
  private static final List<Class<?>> TYPES = List.of(AudioSettings.class, DeathSettings.class, GameplaySettings.class,
      HeldLightSettings.class, InfoHudSettings.class, InventoryToolsSettings.class, LightSettings.class, MapSettings.class,
      VeinSettings.class, OffhandSettings.class, RecipeBookSettings.class, SprintSettings.class, StatusSettings.class,
      SubtitleSettings.class, MenuPreferences.Values.class, VideoSettings.class, VisualSettings.class, WorldToolsSettings.class);

  private static JsonObject missing(Class<?> type) { return JSON.toJsonTree(JSON.fromJson("{}", type)).getAsJsonObject(); }
  private static JsonElement changed(JsonElement value) {
    if (!value.isJsonPrimitive()) return value;
    var primitive = value.getAsJsonPrimitive();
    if (primitive.isBoolean()) return new JsonPrimitive(!primitive.getAsBoolean());
    return primitive.isNumber() ? JsonParser.parseString(primitive.getAsBigDecimal().add(java.math.BigDecimal.ONE).toString()) : value;
  }

  @Test void missingValuesUseFreshDefaultsAndEveryChangeSurvivesASave() throws Exception {
    for (var type : TYPES) {
      var constructor = type.getDeclaredConstructor(); constructor.setAccessible(true);
      var saved = missing(type);
      assertEquals(JSON.toJsonTree(constructor.newInstance()), saved, type.getName());
      for (String key : saved.keySet()) saved.add(key, changed(saved.get(key)));
      assertEquals(saved.toString(), JSON.toJson(JSON.fromJson(saved, type)), type.getName());
    }
  }

  @Test void olderDocumentsKeepTheBehaviourTheyHadBeforeASettingExisted() {
    var expected = Map.<Class<?>, String>of(
        AudioSettings.class, """
            {"waitBetweenTracks":true,"delayQueuedTracks":false,"seedPlantingSounds":false,"hoeTillingSounds":false,
            "bucketSounds":false,"lavaBucketSounds":false,"boneMealSounds":false,"lavaPopSounds":false,"lavaAmbientSounds":false,
            "playerFireExtinguish":false,"ladderSounds":false,"vehicleAttackSounds":false,"waterSplashSounds":false,"swimmingSounds":false}""",
        VisualSettings.class, """
            {"limitCapeRotation":true,"narrowUnderwaterFov":true,"spectatorFullBright":false,
            "underwaterFogDensity":100,"underwaterDarkness":100,"underwaterDarknessOutside":100}""",
        MapSettings.class, "{\"zoomWhileExpanded\":true}",
        RecipeBookSettings.class, "{\"buttonStyle\":0}",
        SubtitleSettings.class, "{\"enabled\":false}");
    expected.forEach((type, json) -> {
      var saved = missing(type);
      JsonParser.parseString(json).getAsJsonObject().entrySet()
          .forEach(entry -> assertEquals(entry.getValue(), saved.get(entry.getKey()), entry.getKey()));
    });
  }
}
