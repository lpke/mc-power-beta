package local.luke.power.validation;

import static local.luke.power.validation.Validation.*;
import java.lang.reflect.*;
import java.util.*;
import local.luke.power.world.NativeSections;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

/** Compares which blocks receive random ticks with and without the empty-section shortcut, without running them. */
public final class Ticks480Checks {
  /** Set while the control arm runs: every position is visited natively. */
  public static boolean bypass;
  /** Receives each random tick instead of the block while a comparison runs. */
  public static List<Long> captured;
  private Ticks480Checks() {}

  static void run(Minecraft mc, String[] args) throws Exception {
    int rounds = Integer.parseInt(args[2]); World world = mc.world;
    Method tick = World.class.getDeclaredMethod("method_248"); tick.setAccessible(true);
    Field sequence = World.class.getDeclaredField("field_203"), random = World.class.getDeclaredField("field_214"), caves = World.class.getDeclaredField("field_195");
    for (Field f : new Field[]{sequence, random, caves}) f.setAccessible(true);
    int savedSequence = sequence.getInt(world), savedCaves = caves.getInt(world), ticks = 0, differ = 0; var original = (Random)random.get(world);
    long[] nanos = new long[2];
    try {
      for (int round = 0; round < rounds; round++) {
        Object[] arms = new Object[2];
        for (int arm = 0; arm < 2; arm++) {
          var hits = new ArrayList<Long>(); captured = hits; bypass = arm == 0;
          // Precipitation and cave sounds are the same in both arms; a long cave delay keeps them silent.
          sequence.setInt(world, savedSequence + round * 7919); caves.setInt(world, 6000);
          var source = new Random(480 + round); Field owner = random; owner.set(world, source);
          long start = System.nanoTime(); tick.invoke(world); nanos[arm] += System.nanoTime() - start;
          arms[arm] = List.of(hits, sequence.getInt(world), source.nextLong()); ticks += hits.size();
        }
        if (!arms[0].equals(arms[1])) differ++;
      }
    } finally { captured = null; bypass = false; random.set(world, original); sequence.setInt(world, savedSequence); caves.setInt(world, savedCaves); }
    int sections = 0, inert = 0, wrong = 0;
    for (int cx = -9; cx <= 9; cx++) for (int cz = -9; cz <= 9; cz++) {
      var chunk = world.method_214((int)Math.floor(mc.player.x / 16) + cx, (int)Math.floor(mc.player.z / 16) + cz);
      if (!NativeSections.standard(chunk)) continue;
      int top = NativeSections.top(chunk);
      for (int section = 0; section < 8; section++) {
        boolean ticking = false, filled = false;
        for (int i = 0; i < 4096; i++) { int id = chunk.method_859(i & 15, section * 16 + (i >> 8), i >> 4 & 15); ticking |= Block.field_1938[id]; filled |= id != 0; }
        sections++; if (NativeSections.inert(chunk, section * 16 << 18)) { inert++; if (ticking) wrong++; }
        if (filled && section * 16 > top) wrong++;
      }
    }
    log("TICKS480 " + (differ == 0 && wrong == 0 && ticks > 0 ? "EQUAL " : "DIFFERENT ") + args[1] + " rounds=" + rounds + " ticks=" + ticks / 2 + " differ=" + differ
        + " sections=" + sections + " inert=" + inert + " wrong=" + wrong + String.format(Locale.ROOT, " nativeMs=%.3f fastMs=%.3f", nanos[0] / 1e6 / rounds, nanos[1] / 1e6 / rounds));
  }
}
