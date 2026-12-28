package local.luke.power.visual;

import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

class VisualSettingsTest {
  @Test void waterPercentagesAcceptOnlyZeroToOneHundred() {
    var gson = new Gson();
    for (String percentage : new String[]{"underwaterFogDensity", "underwaterDarkness", "underwaterDarknessOutside"}) {
      for (int valid : new int[]{0, 1, 50, 100})
        assertDoesNotThrow(gson.fromJson("{\"" + percentage + "\":" + valid + "}", VisualSettings.class)::validate, percentage);
      for (int invalid : new int[]{-1, 101, Integer.MIN_VALUE, Integer.MAX_VALUE})
        assertThrows(IllegalArgumentException.class,
            gson.fromJson("{\"" + percentage + "\":" + invalid + "}", VisualSettings.class)::validate, percentage);
    }
  }
  @Test void previewReachDefaultsAndSavedDistancesRemainIndependent() {
    var gson = new Gson();
    var settings = gson.fromJson("{}", VisualSettings.class);
    assertEquals(5, settings.containerBlockReach);
    assertEquals(5, settings.containerEntityReach);
    settings.containerBlockReach = 3.5; settings.containerEntityReach = 8;
    settings.validate();
    var restored = gson.fromJson(gson.toJson(settings), VisualSettings.class);
    assertEquals(3.5, restored.containerBlockReach); assertEquals(8, restored.containerEntityReach);
    for (double invalid : new double[]{Double.NaN, Double.POSITIVE_INFINITY, 2.9, 10.1}) {
      restored.containerBlockReach = invalid;
      assertThrows(IllegalArgumentException.class, restored::validate);
      restored.containerBlockReach = 5; restored.containerEntityReach = invalid;
      assertThrows(IllegalArgumentException.class, restored::validate);
      restored.containerEntityReach = 5;
    }
  }

}
