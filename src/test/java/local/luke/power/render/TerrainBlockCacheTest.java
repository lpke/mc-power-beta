package local.luke.power.render;

import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class TerrainBlockCacheTest {
  @Test void meshBorderIncludesEveryNativeNeighborWithoutCoordinateAliasing() {
    var cache = new TerrainBlockCache(); var world = new Object(); cache.begin(world, -16, 112, 32);
    int value = 0;
    for (int y = 111; y <= 128; y++) for (int z = 31; z <= 48; z++) for (int x = -17; x <= 0; x++) cache.put(world, x, y, z, value++);
    value = 0;
    for (int y = 111; y <= 128; y++) for (int z = 31; z <= 48; z++) for (int x = -17; x <= 0; x++) assertEquals(value++, cache.get(world, x, y, z));
    for (int[] p : new int[][]{{-18, 112, 32}, {1, 112, 32}, {-16, 110, 32}, {-16, 129, 32}, {-16, 112, 30}, {-16, 112, 49}})
      assertEquals(-1, cache.get(world, p[0], p[1], p[2]));
  }

  @Test void laterMeshesWorldsAndWorkersCannotReuseEarlierBlockIds() throws Exception {
    var cache = new TerrainBlockCache(); var world = new Object(); cache.begin(world, 0, 0, 0); cache.put(world, 0, 0, 0, 0);
    assertEquals(0, cache.get(world, 0, 0, 0)); assertEquals(-1, cache.get(new Object(), 0, 0, 0));
    var result = new AtomicInteger();
    var worker = new Thread(() -> { result.set(cache.get(world, 0, 0, 0)); cache.put(world, 0, 0, 0, 9); cache.end(); });
    worker.start(); worker.join(); assertEquals(-1, result.get()); assertEquals(0, cache.get(world, 0, 0, 0));
    cache.end(); assertEquals(-1, cache.get(world, 0, 0, 0));
    cache.begin(world, 0, 0, 0); assertEquals(-1, cache.get(world, 0, 0, 0));
  }

  @Test void nestedBuildsBypassTheOuterCacheAndLiveEditsInvalidateIt() {
    var cache = new TerrainBlockCache(); var world = new Object(); cache.begin(world, 0, 0, 0); cache.put(world, 1, 2, 3, 4);
    cache.begin(world, 16, 0, 0); assertEquals(-1, cache.get(world, 1, 2, 3)); cache.put(world, 1, 2, 3, 9);
    cache.end(); assertEquals(4, cache.get(world, 1, 2, 3));
    cache.invalidate(world, 18, 0, 0, 20, 16, 16); assertEquals(4, cache.get(world, 1, 2, 3));
    cache.invalidate(world, 1, 2, 3, 1, 2, 3); assertEquals(-1, cache.get(world, 1, 2, 3));
  }

  @Test void eachPassSamplesItsOwnBrightnessButKeepsTheSectionsBlocks() {
    var cache = new TerrainBlockCache(); var world = new Object(); cache.begin(world, 0, 0, 0);
    int cell = TerrainBlockCache.cell(1, 1, 1);
    cache.put(world, 0, 0, 0, 7); cache.shades[cell] = .5f;
    cache.beginPass();
    assertEquals(7, cache.get(world, 0, 0, 0)); assertTrue(Float.isNaN(cache.shades[cell]));
    cache.shades[cell] = .8f;
    cache.invalidate(world, 0, 0, 0, 0, 0, 0);
    assertTrue(Float.isNaN(cache.shades[cell]), "an edit during a mesh clears its lighting too");
  }

  @Test void onlyTheOutermostMeshOnItsOwnThreadOwnsTheArrays() throws Exception {
    var cache = new TerrainBlockCache(); var world = new Object();
    assertFalse(cache.owned(world));
    cache.begin(world, 0, 0, 0);
    assertTrue(cache.owned(world)); assertFalse(cache.owned(new Object()));
    var other = new AtomicInteger(); var worker = new Thread(() -> other.set(cache.owned(world) ? 1 : 0));
    worker.start(); worker.join(); assertEquals(0, other.get());
    cache.begin(world, 16, 0, 0); assertFalse(cache.owned(world));
    cache.end(); assertTrue(cache.owned(world));
    cache.end(); assertFalse(cache.owned(world));
  }

  @Test void everyBorderOffsetHasItsOwnCellAndOutsideHasNone() {
    var seen = new java.util.HashSet<Integer>();
    for (int y = -1; y <= TerrainBlockCache.SIDE; y++) for (int z = -1; z <= TerrainBlockCache.SIDE; z++) for (int x = -1; x <= TerrainBlockCache.SIDE; x++) {
      int cell = TerrainBlockCache.cell(x, y, z);
      boolean inside = Math.min(x, Math.min(y, z)) >= 0 && Math.max(x, Math.max(y, z)) < TerrainBlockCache.SIDE;
      if (inside) assertTrue(seen.add(cell)); else assertEquals(-1, cell);
    }
    assertEquals(18 * 18 * 18, seen.size());
  }
}
