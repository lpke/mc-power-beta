package local.luke.power.autowalk;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class WalkToggleTest {
  private static final int HOLD_MILLIS = 350;
  private final WalkToggle walk = new WalkToggle();

  private void press(int millis, boolean backwards) { walk.press(true, true, millis * 1_000_000L, backwards); }
  private void press(int millis) { press(millis, false); }
  private void poll(int millis, boolean down) { walk.poll(down, true, true, millis * 1_000_000L, HOLD_MILLIS); }
  private void openMenu(int millis) { walk.poll(true, false, true, millis * 1_000_000L, HOLD_MILLIS); }

  @Test void shortTapTogglesButLongHoldStopsOnRelease() {
    press(0); assertTrue(walk.isActive());
    poll(100, false); assertTrue(walk.isActive());
    press(200); assertFalse(walk.isActive());
    poll(600, true); assertTrue(walk.isActive());
    poll(650, false); assertFalse(walk.isActive());
    poll(700, true); assertFalse(walk.isActive());
  }
  @Test void releaseEndsALongHoldEvenWithoutPollsInBetween() {
    press(0); poll(500, false); assertFalse(walk.isActive());
  }
  @Test void repeatedPressesOfAHeldKeyToggleOnce() {
    walk.press(true, false, 0, false);
    for (int i = 1; i <= 100; i++) walk.press(true, false, i, false);
    assertTrue(walk.isActive());
    walk.poll(false, true, false, 101, HOLD_MILLIS); assertTrue(walk.isActive());
    walk.press(true, false, 102, false); assertFalse(walk.isActive());
  }
  @Test void pollingCannotActivateOrConsumeAQueuedPress() {
    poll(0, true); assertFalse(walk.isActive());
    press(10, true); assertEquals(-1, walk.input());
    poll(400, true); assertEquals(-1, walk.input());
    poll(500, false); assertFalse(walk.isActive());
  }
  @Test void menusAndStopsNeedAFreshPressToRestart() {
    press(0); openMenu(100); assertFalse(walk.isActive());
    press(200); assertFalse(walk.isActive());
    poll(300, false); press(400); assertTrue(walk.isActive());
    walk.stop(); press(500); poll(1200, true); assertFalse(walk.isActive());
    poll(1300, false); walk.press(false, true, 1_400_000_000L, false);
    press(2000); assertFalse(walk.isActive());
    poll(2100, false); press(2200, true); assertEquals(-1, walk.input());
  }
  @Test void focusLossKeepsDirectionAndIgnoresReleasedKeys() {
    press(0, true); walk.unfocused();
    poll(1000, true); assertEquals(-1, walk.input());
    poll(2000, false); assertEquals(-1, walk.input());
    press(3000); assertFalse(walk.isActive());
  }
  @Test void directionLatchesUntilStoppedAndAddsToManualMovement() {
    press(0, true);
    assertEquals(-1, walk.movementInput(-1, false, true, false));
    poll(10, false);
    assertEquals(-1, walk.movementInput(0, false, false, false));
    assertEquals(-0.3F, walk.movementInput(0, false, false, true));
    assertEquals(0, walk.movementInput(1, true, false, false));
    walk.stop(); poll(20, false); assertEquals(0, walk.input());
    press(30); assertEquals(1, walk.input());
    assertEquals(1, walk.movementInput(0, false, false, false));
    assertEquals(1, walk.movementInput(1, true, false, false));
    assertEquals(0.3F, walk.movementInput(0, false, false, true));
    assertEquals(0.3F, walk.movementInput(0.3F, true, false, true));
    assertEquals(0, walk.movementInput(-1, false, true, false));
    assertEquals(0, walk.movementInput(-0.3F, false, true, true));
  }
}
