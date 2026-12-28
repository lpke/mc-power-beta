package local.luke.power.building.mining;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class AutoMineToggleTest {
  private final AutoMineToggle state = new AutoMineToggle();

  private void press() { state.press(true, true); }

  @Test void eachFullTapTogglesOnceHoweverLongTheKeyIsHeld() {
    press(); assertTrue(state.active());
    press(); state.poll(true, true); assertTrue(state.active());
    state.release(); assertTrue(state.active());
    press(); assertFalse(state.active());
    state.release(); assertFalse(state.active());
  }
  @Test void pollingCannotActivateOrConsumeTheQueuedPress() {
    state.poll(true, true); assertFalse(state.active());
    press(); assertTrue(state.active());
  }
  @Test void cancellationNeedsAReleaseBeforeAnyRestart() {
    press(); state.poll(true, false); assertFalse(state.active());
    press(); assertFalse(state.active());
    state.release(); press(); assertTrue(state.active());
    state.stop(); press(); assertFalse(state.active());
    state.release(); press(); assertTrue(state.active());
    state.release(); state.press(false, true); assertFalse(state.active());
    press(); assertFalse(state.active());
  }
  @Test void aPressWithoutItsModifierNeverTogglesUntilReleased() {
    state.press(true, false); press(); assertFalse(state.active());
    state.release(); press(); assertTrue(state.active());
    state.press(true, false); press(); assertTrue(state.active());
    state.poll(false, true); press(); assertFalse(state.active());
  }
}
