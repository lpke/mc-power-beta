package local.luke.power.recipes;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecipeBookSettingsTest {
  @Test void visibilityIsSharedWhileCraftabilityFiltersRemainIndependent() {
    var settings=new RecipeBookSettings();
    settings.state(true,true,true);
    assertTrue(settings.craftingOpen);assertTrue(settings.furnaceOpen);
    settings.state(false,false,false);
    assertFalse(settings.craftingOpen);assertFalse(settings.furnaceOpen);
    assertTrue(settings.furnaceFilter);assertFalse(settings.craftingFilter);
  }
}
