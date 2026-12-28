package local.luke.power.world;

import net.minecraft.class_43;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.world.HeightLimitView;
import net.modificationstation.stationapi.impl.world.chunk.ChunkSection;
import net.modificationstation.stationapi.impl.world.chunk.FlattenedChunk;

/** Answers whole 16-block sections of ordinary Beta chunks without reading each block. Custom storage never qualifies. */
public final class NativeSections {
  private static final int HEIGHT = 128;
  private NativeSections() {}

  public static boolean standard(World world) {
    var limits = (HeightLimitView)world;
    return limits.getBottomY() == 0 && limits.getHeight() == HEIGHT;
  }
  public static boolean standard(class_43 chunk) { return chunk.getClass() == FlattenedChunk.class; }

  /** The highest position that could hold a block. */
  public static int top(class_43 chunk) {
    if (!standard(chunk) || !standard(chunk.field_956)) return HEIGHT - 1;
    var sections = ((FlattenedChunk)chunk).sections;
    int index = sections.length - 1;
    while (index > 0 && (sections[index] == null || ordinary(sections[index]) && sections[index].isEmpty())) index--;
    return index * 16 + 15;
  }

  /** Beta's random tick position sequence. */
  public static int nextTick(int seed) { return seed * 3 + 1013904223; }

  /** Whether the section this random tick selects holds no block that can tick. */
  public static boolean inert(class_43 chunk, int seed) {
    ChunkSection section = ((FlattenedChunk)chunk).sections[(seed >> 2 >> 16 & HEIGHT - 1) >> 4];
    return section == null || ordinary(section) && !section.hasRandomBlockTicks();
  }

  private static boolean ordinary(ChunkSection section) { return section.getClass() == ChunkSection.class; }
}
