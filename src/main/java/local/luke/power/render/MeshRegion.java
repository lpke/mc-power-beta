package local.luke.power.render;

import java.util.Arrays;
import local.luke.power.mixin.PalettedContainerAccessor;
import local.luke.power.mixin.RenderBlockViewAccessor;
import net.minecraft.block.Block;
import net.minecraft.class_42;
import net.minecraft.class_43;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.block.BlockState;
import net.modificationstation.stationapi.api.client.StationRenderAPI;
import net.modificationstation.stationapi.api.client.model.block.BlockWithWorldRenderer;
import net.modificationstation.stationapi.api.world.HeightLimitView;
import net.modificationstation.stationapi.impl.block.BlockBrightness;
import net.modificationstation.stationapi.impl.world.chunk.ChunkSection;
import net.modificationstation.stationapi.impl.world.chunk.FlattenedChunk;

/**
 * The native render region with its answers looked up once. Block IDs come from palette storage in bulk, and each
 * cell's brightness is sampled by the native getter the first time a pass needs it. Anything unusual stays native.
 */
public final class MeshRegion extends class_42 {
  private static final int INNER = 16, OPAQUE = 15, UNKNOWN = -1;
  private static final int[] indices = new int[INNER * INNER * INNER];
  private final int x, y, z;
  private final int[] ids;
  private final float[] shades;
  private final boolean plainCubes;
  private boolean started;

  MeshRegion(TerrainBlockCache cells, World world, int x, int y, int z, int maxX, int maxY, int maxZ) {
    super(world, x, y, z, maxX, maxY, maxZ);
    this.x = x; this.y = y; this.z = z;
    ids = cells.ids; shades = cells.shades;
    cells.beginPass();
    var chunks = ((RenderBlockViewAccessor)(Object)this).power$chunks();
    boolean aligned = ((x + 1 | y + 1 | z + 1) & 15) == 0;
    ChunkSection center = aligned && storage(chunks[1][1], world, y + 1 >> 4) ? section(chunks[1][1], world, y + 1 >> 4) : null;
    plainCubes = center != null && !center.hasAny(MeshRegion::customRendered);
    // Later passes over the same section reuse the IDs unless an edit cleared them.
    if (aligned && ids[TerrainBlockCache.cell(1, 1, 1)] == UNKNOWN) fill(chunks, world);
  }

  /** Whether plain native storage answers for this section. Custom chunks and sections may be dynamic. */
  private static boolean storage(class_43 chunk, World world, int sectionY) {
    if (chunk == null || !inWorld(world, sectionY)) return true;
    if (chunk.getClass() != FlattenedChunk.class) return false;
    ChunkSection section = section(chunk, world, sectionY);
    return section == null || section.getClass() == ChunkSection.class;
  }

  private static ChunkSection section(class_43 chunk, World world, int sectionY) {
    return chunk == null || !inWorld(world, sectionY) ? null
        : ((FlattenedChunk)chunk).sections[((HeightLimitView)world).sectionCoordToIndex(sectionY)];
  }

  private static boolean inWorld(World world, int sectionY) {
    var limits = (HeightLimitView)world;
    return sectionY >= limits.getBottomSectionCoord() && sectionY < limits.getTopSectionCoord();
  }

  private void fill(class_43[][] chunks, World world) {
    int sectionY = y + 1 >> 4;
    if (!storage(chunks[1][1], world, sectionY)) return;
    ChunkSection center = section(chunks[1][1], world, sectionY);
    fillCenter(center);
    // An empty section draws nothing, so its neighbours are never read.
    if (center == null || center.isEmpty()) return;
    for (int dx = 0; dx < 3; dx++) for (int dz = 0; dz < 3; dz++) {
      class_43 chunk = chunks[dx][dz];
      for (int dy = 0; dy < 3; dy++)
        if ((dx != 1 || dy != 1 || dz != 1) && storage(chunk, world, sectionY + dy - 1))
          fillBorder(section(chunk, world, sectionY + dy - 1), dx, dy, dz);
    }
  }

  private void fillCenter(ChunkSection section) {
    if (section == null) {
      for (int dy = 1; dy <= INNER; dy++) for (int dz = 1; dz <= INNER; dz++) {
        int row = TerrainBlockCache.cell(1, dy, dz);
        Arrays.fill(ids, row, row + INNER, 0);
      }
      return;
    }
    var data = ((PalettedContainerAccessor)section.getBlockStateContainer()).power$data();
    data.storage().writePaletteIndices(indices);
    int last = UNKNOWN, id = 0, from = 0;
    for (int dy = 1; dy <= INNER; dy++) for (int dz = 1; dz <= INNER; dz++) {
      int row = TerrainBlockCache.cell(1, dy, dz);
      for (int dx = 0; dx < INNER; dx++) {
        int index = indices[from++];
        if (index != last) { last = index; id = ((BlockState)data.palette().get(index)).block.id; }
        ids[row + dx] = id;
      }
    }
  }

  private void fillBorder(ChunkSection section, int sideX, int sideY, int sideZ) {
    int minX = first(sideX), maxX = last(sideX), minZ = first(sideZ), maxZ = last(sideZ);
    for (int dy = first(sideY); dy <= last(sideY); dy++) for (int dz = minZ; dz <= maxZ; dz++) for (int dx = minX; dx <= maxX; dx++)
      ids[TerrainBlockCache.cell(dx, dy, dz)] = section == null ? 0
          : section.getBlockState(dx - 1 & 15, dy - 1 & 15, dz - 1 & 15).block.id;
  }
  private static int first(int side) { return side == 0 ? 0 : side == 1 ? 1 : INNER + 1; }
  private static int last(int side) { return side == 0 ? 0 : side == 1 ? INNER : INNER + 1; }

  private static boolean customRendered(BlockState state) {
    return state.block instanceof BlockWithWorldRenderer
        || !StationRenderAPI.getBakedModelManager().getBlockModels().getModel(state).isBuiltin();
  }

  @Override public int getBlockId(int x, int y, int z) {
    int cell = TerrainBlockCache.cell(x - this.x, y - this.y, z - this.z);
    if (cell >= 0) { int id = ids[cell]; if (id >= 0) return id; }
    return super.getBlockId(x, y, z);
  }

  @Override public float method_1784(int x, int y, int z, int emission) {
    int cell = emission == 0 ? TerrainBlockCache.cell(x - this.x, y - this.y, z - this.z) : UNKNOWN;
    if (cell < 0) return super.method_1784(x, y, z, emission);
    float shade = shades[cell];
    if (shade == shade) return shade;
    shade = super.method_1784(x, y, z, 0);
    if (!WaterTerrain.mutating()) shades[cell] = shade;
    return shade;
  }

  /**
   * The block to draw at this position, or air when all six neighbours hide an ordinary cube. The native renderer
   * would light such a cube before finding that no side is visible. The first one still goes through it, so that a
   * section with nothing left to show uploads an empty mesh and gives its old buffer space back.
   */
  public int drawnBlock(int x, int y, int z) {
    int id = getBlockId(x, y, z);
    if (!plainCubes || id <= 0 || Block.field_1941[id] < OPAQUE || !surrounded(TerrainBlockCache.cell(x - this.x, y - this.y, z - this.z))) return id;
    Block block = Block.BLOCKS[id];
    if (block.method_1621() != 0 || block.method_1619() != 0 || Block.field_1940[id]) return id;
    block.method_1616(this, x, y, z);
    boolean visible = block.method_1618(this, x, y - 1, z, 0) || block.method_1618(this, x, y + 1, z, 1)
        || block.method_1618(this, x, y, z - 1, 2) || block.method_1618(this, x, y, z + 1, 3)
        || block.method_1618(this, x - 1, y, z, 4) || block.method_1618(this, x + 1, y, z, 5);
    if (visible || !started) { started = true; return id; }
    // Falling blocks are drawn with whatever emission the last terrain block left behind.
    BlockBrightness.light = Block.field_1943[id];
    return 0;
  }

  /** Only inner cells are drawn, so every neighbour is inside the arrays. */
  private boolean surrounded(int cell) {
    return opaque(cell - 1) && opaque(cell + 1) && opaque(cell - TerrainBlockCache.ROW) && opaque(cell + TerrainBlockCache.ROW)
        && opaque(cell - TerrainBlockCache.LAYER) && opaque(cell + TerrainBlockCache.LAYER);
  }
  private boolean opaque(int cell) { int id = ids[cell]; return id > 0 && Block.field_1941[id] >= OPAQUE; }
}
