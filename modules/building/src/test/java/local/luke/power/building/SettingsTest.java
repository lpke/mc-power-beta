package local.luke.power.building;

import static org.junit.jupiter.api.Assertions.*;

import local.luke.power.fastplace.*;
import local.luke.power.building.config.*;
import com.google.gson.*;
import org.junit.jupiter.api.*;

class SettingsTest {
  private static final Gson JSON = new Gson();

  /** Changes every saved switch and number, so a field missing from a copy cannot match by default. */
  private static JsonObject changed(JsonObject saved) {
    var changed = new JsonObject();
    saved.entrySet().forEach(entry -> {
      var value = entry.getValue();
      if (value.isJsonObject()) value = changed(value.getAsJsonObject());
      else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) value = new JsonPrimitive(!value.getAsBoolean());
      else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) value = new JsonPrimitive(value.getAsInt() + 1);
      changed.add(entry.getKey(), value);
    });
    return changed;
  }
  @Test void copiesAndSavesKeepEverySwitchAndNumber() {
    var changed = changed(JSON.toJsonTree(new Settings()).getAsJsonObject());
    assertEquals(changed, JSON.toJsonTree(JSON.fromJson(changed, Settings.class).copy()));
  }
  @Test void missingPreferencesKeepLookingAroundOnAndMessagesOff() {
    var settings = JSON.fromJson("{}", Settings.class);
    assertTrue(settings.inventoryMouseLook);
    assertFalse(settings.sneak.announceToggle || settings.placement.announceToggle || settings.placement.announceRestrictionToggle);
    assertFalse(settings.autoWalkAnnounceToggle || settings.freeLookAnnounceToggle);
  }
  @Test void retiredSlabMessagesPreserveFeaturePreference() {
    var gson = new com.google.gson.Gson();
    for (boolean enabled : new boolean[]{false, true}) {
      var settings = gson.fromJson("{\"enabled\":" + enabled + ",\"announceToggle\":true}",
          local.luke.power.slabplacement.config.Settings.class);
      assertEquals(enabled, settings.copy().enabled);
      assertFalse(gson.toJsonTree(settings.copy()).getAsJsonObject().has("announceToggle"));
    }
  }

  @Test
  void slabModesMatchTheStartingActionAndLayer() {
    assertTrue(SlabPolicy.allows(SlabMode.CONTINUOUS, false, true, 64, 64));
    assertTrue(SlabPolicy.allows(SlabMode.CONTINUOUS, true, false, 64, 65));
    assertTrue(SlabPolicy.allows(SlabMode.DOUBLE, false, false, 64, 65));
    assertFalse(SlabPolicy.allows(SlabMode.MATCH_FIRST, false, true, 64, 64));
    assertFalse(SlabPolicy.allows(SlabMode.MATCH_FIRST, true, false, 64, 64));
    assertTrue(SlabPolicy.allows(SlabMode.MATCH_FIRST, true, true, 64, 64));
    assertFalse(SlabPolicy.allows(SlabMode.MATCH_FIRST, false, false, 64, 65));
  }
}
