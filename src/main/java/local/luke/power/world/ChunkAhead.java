package local.luke.power.world;

import java.util.function.LongPredicate;
import local.luke.power.mixin.CullingChunkCacheAccessor;
import net.minecraft.class_515;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

/**
 * Loads the next ring of chunks a little at a time. The native world tick asks for every chunk within nine of the
 * player, so crossing a chunk border would otherwise load or generate a whole row in one frame.
 */
public final class ChunkAhead {
  /** One chunk beyond the native nine-chunk square. */
  static final int RING = 10;
  /** Loading that nothing needs yet may use this much of each tick on average. */
  private static final long SPARE_NANOS = 1_000_000, MAX_DEBT = 10 * SPARE_NANOS;
  /** Faster than any movement, so the position was set rather than travelled. */
  private static final double TELEPORT = 6;
  private final Ring ring = new Ring();
  private double lastX = Double.NaN, lastZ;
  private long spare;

  /** Runs after the native tick has loaded its own square. */
  public void tick(World world) {
    if (world.isRemote || world.field_200.isEmpty() || !(world.method_259() instanceof CullingChunkCacheAccessor cache)) return;
    var player = (PlayerEntity)world.field_200.get(0);
    double speedX = player.x - lastX, speedZ = player.z - lastZ;
    lastX = player.x; lastZ = player.z;
    if (!(Math.abs(speedX) + Math.abs(speedZ) < TELEPORT)) speedX = speedZ = 0;
    var loaded = cache.power$loadedChunks();
    ring.plan(player.x, player.z, speedX, speedZ, key -> loaded.containsKey(class_515.method_1854((int)(key >> 32), (int)key)));
    spare = Math.min(SPARE_NANOS, spare + SPARE_NANOS);
    while (ring.due() || spare > 0) {
      if (!ring.next()) return;
      long started = System.nanoTime();
      world.method_214(ring.x, ring.z);
      // A generated chunk can cost several ticks of spare time, so later ticks repay it.
      spare = Math.max(-MAX_DEBT, spare - (System.nanoTime() - started));
    }
  }

  /** Which missing chunk the player's movement needs next, and whether waiting any longer would make it late. */
  static final class Ring {
    int x, z;
    private int centerX, centerZ;
    private boolean known, complete;
    /** Chunks that should have been loaded by now. Whole ones are due, and the fraction carries to the next tick. */
    private double owed;
    private double ticksWest, ticksEast, ticksNorth, ticksSouth;
    private LongPredicate loaded;

    void plan(double playerX, double playerZ, double speedX, double speedZ, LongPredicate loaded) {
      int chunkX = (int)Math.floor(playerX / 16), chunkZ = (int)Math.floor(playerZ / 16);
      if (!known || chunkX != centerX || chunkZ != centerZ) { centerX = chunkX; centerZ = chunkZ; known = true; complete = false; }
      if (complete) return;
      this.loaded = loaded;
      ticksWest = ticks(playerX - chunkX * 16.0, -speedX); ticksEast = ticks(chunkX * 16.0 + 16 - playerX, speedX);
      ticksNorth = ticks(playerZ - chunkZ * 16.0, -speedZ); ticksSouth = ticks(chunkZ * 16.0 + 16 - playerZ, speedZ);
      for (int along = -RING; along <= RING; along++) {
        owed += share(-RING, along) + share(RING, along);
        if (along != -RING && along != RING) owed += share(along, -RING) + share(along, RING);
      }
    }
    boolean due() { return owed >= 1; }

    /** The missing chunk needed soonest, nearest the player's row first. False once the ring is loaded. */
    boolean next() {
      if (complete) return false;
      double best = Double.POSITIVE_INFINITY; int bestOffset = Integer.MAX_VALUE; boolean found = false;
      for (int along = -RING; along <= RING; along++) for (int side = 0; side < 4; side++) {
        int dx = side == 0 ? -RING : side == 1 ? RING : along, dz = side == 2 ? -RING : side == 3 ? RING : along;
        double ticks = ticks(dx, dz); int offset = Math.abs(along);
        if (found && (ticks > best || ticks == best && offset >= bestOffset) || loaded(dx, dz)) continue;
        best = ticks; bestOffset = offset; x = centerX + dx; z = centerZ + dz; found = true;
      }
      complete = !found;
      owed = found ? Math.max(0, owed - 1) : 0;
      return found;
    }

    private double share(int dx, int dz) {
      double ticks = ticks(dx, dz);
      return ticks == Double.POSITIVE_INFINITY || loaded(dx, dz) ? 0 : 1 / Math.max(1, ticks);
    }
    private boolean loaded(int dx, int dz) { return loaded.test((long)(centerX + dx) << 32 | centerZ + dz & 0xffffffffL); }
    /** Ticks until the native square reaches this chunk. A corner needs both borders crossed. */
    private double ticks(int dx, int dz) {
      double alongX = dx == -RING ? ticksWest : dx == RING ? ticksEast : 0;
      double alongZ = dz == -RING ? ticksNorth : dz == RING ? ticksSouth : 0;
      return Math.max(alongX, alongZ);
    }
    private static double ticks(double distance, double speed) { return speed > 1e-3 ? distance / speed : Double.POSITIVE_INFINITY; }
  }
}
