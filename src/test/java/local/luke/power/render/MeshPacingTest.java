package local.luke.power.render;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MeshPacingTest {
  private static final long MS = 1_000_000, CAP_160 = 6_250_000;
  private final MeshPacing pacing = new MeshPacing();

  /** Runs one frame of rebuild steps and returns how many were made. */
  private int frame(long presented, long before, long step, long after, int queued) {
    pacing.presented(presented, presented + MS / 10);
    long now = presented + before;
    assertTrue(pacing.begin(now, CAP_160));
    int steps = 0;
    do { now += step; steps++; } while (pacing.another(now) && steps < queued);
    now += after;
    pacing.rendered(now);
    if (steps > 1) assertTrue(now <= presented + CAP_160, "extra rebuilds must leave time to present: " + (now - presented));
    return steps;
  }

  @Test void rebuildsFillSpareTimeWithoutPassingTheCap() {
    long at = 1_000 * MS;
    frame(at, MS, MS / 2, 2 * MS, 1);
    for (int i = 1; i < 20; i++) assertTrue(frame(at + i * CAP_160, MS, MS / 2, 2 * MS, 100) > 1);
  }
  @Test void anExpensiveFrameStillMakesOneStepOfProgress() {
    long at = 1_000 * MS;
    for (int i = 0; i < 5; i++) assertEquals(1, frame(at + i * CAP_160, 5 * MS, 2 * MS, 2 * MS, 100));
  }
  @Test void oneSlowStepIsForgottenGradually() {
    long at = 1_000 * MS;
    frame(at, MS, MS / 4, MS, 1);
    int usual = frame(at + CAP_160, MS, MS / 4, MS, 100);
    frame(at + 2 * CAP_160, MS, 5 * MS, MS, 100);
    assertTrue(frame(at + 3 * CAP_160, MS, MS / 4, MS, 100) < usual);
    for (int i = 4; i < 40; i++) frame(at + i * CAP_160, MS, MS / 4, MS, 100);
    assertEquals(usual, frame(at + 40 * CAP_160, MS, MS / 4, MS, 100));
  }
  @Test void aBlockedSwapCountsAsWaitingRatherThanRendering() {
    long at = 1_000 * MS;
    pacing.presented(at, at + 5 * MS);
    assertTrue(pacing.begin(at + 6 * MS, CAP_160));
    assertTrue(pacing.another(at + 6 * MS + MS / 4), "the interval starts when the display released the frame");
  }
  @Test void nothingRecentToPaceAgainstKeepsNativeTiming() {
    assertFalse(pacing.begin(MS, CAP_160));
    assertFalse(pacing.another(2 * MS));
    pacing.presented(MS, MS);
    assertFalse(pacing.begin(1_500 * MS, CAP_160));
  }
}
