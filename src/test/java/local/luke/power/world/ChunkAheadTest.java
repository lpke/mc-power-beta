package local.luke.power.world;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;
import java.util.function.LongPredicate;
import org.junit.jupiter.api.Test;

class ChunkAheadTest {
  private static final int NATIVE = 9;
  private final Set<Long> chunks = new HashSet<>();
  private final LongPredicate loaded = chunks::contains;
  private final ChunkAhead.Ring ring = new ChunkAhead.Ring();

  private static long key(int x, int z) { return (long)x << 32 | z & 0xffffffffL; }
  /** The native tick's own square. Returns how many chunks it had to load itself. */
  private int nativeSquare(double x, double z) {
    int missing = 0, centerX = (int)Math.floor(x / 16), centerZ = (int)Math.floor(z / 16);
    for (int dx = -NATIVE; dx <= NATIVE; dx++) for (int dz = -NATIVE; dz <= NATIVE; dz++) if (chunks.add(key(centerX + dx, centerZ + dz))) missing++;
    return missing;
  }

  /** Travels with only the loading that movement requires. Returns the most chunks loaded in any span of ticks. */
  private int travel(double x, double z, double speedX, double speedZ, int ticks, int span) {
    nativeSquare(x, z);
    int most = 0; var counts = new int[ticks];
    for (int tick = 0; tick < ticks; tick++) {
      x += speedX; z += speedZ;
      assertEquals(0, nativeSquare(x, z), "the native tick must never find a chunk missing at tick " + tick);
      ring.plan(x, z, speedX, speedZ, loaded);
      while (ring.due() && ring.next()) { assertTrue(chunks.add(key(ring.x, ring.z)), "loaded twice"); counts[tick]++; }
      int recent = 0; for (int i = Math.max(0, tick - span + 1); i <= tick; i++) recent += counts[i];
      most = Math.max(most, recent);
    }
    return most;
  }

  @Test void straightTravelSpreadsEveryRowAcrossTheChunkBeforeIt() {
    // Ten blocks a second is half a block a tick, or 32 ticks for a row of nineteen.
    assertTrue(travel(8, 8, .5, 0, 640, 1) <= 2);
  }
  @Test void walkingLeavesTicksFreeBetweenChunks() {
    // Walking crosses a chunk every 74 ticks, and a row holds 21 with both corners.
    assertTrue(travel(0, 8, .2159, 0, 1200, 3) <= 2);
  }
  @Test void westAndNorthFromNegativeCoordinatesAreJustAsEarly() { assertTrue(travel(-8, -200, -.5, -.1, 640, 1) <= 3); }
  @Test void diagonalTravelAlsoPreparesTheCornerChunks() { assertTrue(travel(3, 11, .4, .37, 900, 1) <= 6); }

  @Test void standingStillNeedsNothingButFillsTheRingNearestRowsFirst() {
    nativeSquare(0, 0);
    ring.plan(0, 0, 0, 0, loaded);
    assertFalse(ring.due());
    int added = 0;
    while (ring.next()) {
      if (added < 4) assertTrue(ring.x == 0 || ring.z == 0, "straight ahead comes before the corners");
      assertEquals(ChunkAhead.RING, Math.max(Math.abs(ring.x), Math.abs(ring.z)));
      assertTrue(chunks.add(key(ring.x, ring.z)));
      added++;
    }
    assertEquals(8 * ChunkAhead.RING, added);
    assertFalse(ring.next());
    ring.plan(1, 1, 5, 5, key -> fail("a finished ring is not scanned again"));
    assertFalse(ring.due());
  }

  @Test void movementPicksTheBorderItReachesFirst() {
    nativeSquare(8, 8);
    ring.plan(15, 8, .5, .1, loaded);
    assertTrue(ring.next()); assertEquals(ChunkAhead.RING, ring.x);
    ring.plan(8, 1, .1, -.5, loaded);
    assertTrue(ring.next()); assertEquals(-ChunkAhead.RING, ring.z);
  }
}
