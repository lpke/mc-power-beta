package local.luke.power.render;

/**
 * Fits terrain rebuilds between presentations at a capped frame rate. Beta measures its rebuild deadline from the
 * end of the previous world render and only checks it after overrunning, so streaming terrain pushed every frame
 * past the cap. This one reserves time for the rest of the frame and for the next rebuild step.
 */
public final class MeshPacing {
  /** Swaps longer than this were blocked by the display or driver, which is not rendering work. */
  private static final long BLOCKED_SWAP = 1_000_000, MARGIN = 150_000;
  public static final MeshPacing FRAME = new MeshPacing();
  private long presented, stepStarted, meshed, deadline;
  private long remainder, step;

  /** The limiter released this frame at {@code started} and the swap returned at {@code ended}. */
  public void presented(long started, long ended) { presented = ended - started > BLOCKED_SWAP ? ended : started; }

  /** Starts a frame's rebuilds. Returns false when nothing has been presented recently enough to pace against. */
  public boolean begin(long now, long interval) {
    stepStarted = now; meshed = 0; deadline = 0;
    if (presented == 0 || now - presented > 1_000_000_000L) return false;
    deadline = presented + interval - MARGIN;
    return true;
  }

  /** Records one finished rebuild step and decides whether another one fits. */
  public boolean another(long now) {
    step = decay(step, now - stepStarted);
    stepStarted = meshed = now;
    return deadline != 0 && now + step + remainder < deadline;
  }

  /** The frame has drawn everything that follows its terrain rebuilds. */
  public void rendered(long now) {
    if (meshed != 0) remainder = decay(remainder, now - meshed);
    meshed = 0;
  }

  /** Follows increases at once and forgets a single slow sample gradually. */
  private static long decay(long estimate, long sample) { return Math.max(sample, estimate - (estimate - sample) / 8); }
}
