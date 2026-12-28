package local.luke.power.validation;

import static local.luke.power.validation.UiChecks.field;
import static local.luke.power.validation.Validation.*;
import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32;
import local.luke.power.render.*;
import net.minecraft.class_66;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

/** Rebuilds real loaded sections in a private GPU pool: timing plus a checksum of every vertex, to compare two builds. */
public final class Mesh480Checks {
  private Mesh480Checks() {}

  /** LABEL SECTIONS ROUNDS [raw] */
  static void run(Minecraft mc, String[] args) throws Exception {
    int limit = Integer.parseInt(args[2]), rounds = Integer.parseInt(args[3]);
    class_66[] live = (class_66[])field(mc.worldRenderer, "field_1809");
    var selected = Arrays.stream(live).filter(Objects::nonNull)
        .filter(m -> mc.world.method_155(m.field_231 - 1, m.field_232 - 1, m.field_233 - 1, m.field_231 + 16, m.field_232 + 16, m.field_233 + 16))
        .filter(m -> filled(mc, m)).sorted(Comparator.<class_66>comparingInt(m -> m.field_232).thenComparingInt(m -> m.field_231).thenComparingInt(m -> m.field_233))
        .toList();
    int step = Math.max(1, selected.size() / limit); var sources = new ArrayList<class_66>();
    for (int i = 0; i < selected.size() && sources.size() < limit; i += step) sources.add(selected.get(i));
    int lists = GL11.glGenLists(sources.size() * 3); var pool = new MeshBenchmarkBuffers(); var meshes = new ArrayList<class_66>();
    var rows = new ArrayList<Map<String, Object>>(); double[] best = new double[sources.size()]; Arrays.fill(best, 1e9); double[] totals = new double[rounds];
    try {
      for (int i = 0; i < sources.size(); i++) {
        var source = sources.get(i);
        meshes.add(new class_66(mc.world, new ArrayList<>(), source.field_231, source.field_232, source.field_233, 16, lists + i * 3)); pool.attach(meshes.get(i));
      }
      WaterTerrain.prepare(mc);
      for (int round = 0; round < rounds; round++) for (int i = 0; i < meshes.size(); i++) {
        var section = meshes.get(i); section.field_249 = true; WaterLighting.clear(); RenderControls.beginRender(false); long start = System.nanoTime();
        try { section.method_296(); } finally { RenderControls.endRender(); }
        double ms = (System.nanoTime() - start) / 1e6; best[i] = Math.min(best[i], ms); totals[round] += ms;
      }
      CRC32 all = new CRC32(); long vertices = 0;
      for (int i = 0; i < meshes.size(); i++) {
        var section = meshes.get(i); CRC32 crc = new CRC32(); int count = 0;
        for (int pass = 0; pass < 2; pass++) if (!section.field_244[pass]) {
          var data = named(WaterTerrainChecks.read(section, pass)); count += data.capacity() / 32; crc.update(data.duplicate());
          if (args.length > 4) { // Raw vertices, for finding which field differs.
            Path raw = Path.of("power-beta-data/reports/frames-480", args[1], section.field_231 + "_" + section.field_232 + "_" + section.field_233 + "_" + pass + ".bin");
            Files.createDirectories(raw.getParent()); Files.write(raw, data.array());
          }
          all.update(data);
        }
        vertices += count; var row = new LinkedHashMap<String, Object>();
        row.put("at", List.of(section.field_231, section.field_232, section.field_233)); row.put("vertices", count); row.put("crc", Long.toHexString(crc.getValue()));
        row.put("empty", section.field_244.clone()); row.put("daylight", section.field_223); row.put("water", ((WaterTerrainSection)section).power$waterColumn());
        row.put("blockEntities", section.field_224.size()); row.put("bestMs", best[i]); rows.add(row);
      }
      var out = new LinkedHashMap<String, Object>(); out.put("label", args[1]); out.put("sections", rows.size()); out.put("vertices", vertices);
      out.put("crc", Long.toHexString(all.getValue())); out.put("roundMs", totals); out.put("bestTotalMs", Arrays.stream(best).sum());
      out.put("time", mc.world.getTime()); out.put("skyDarkness", mc.world.field_202); out.put("rows", rows);
      Path file = Path.of("power-beta-data/reports/frames-480", "mesh-" + args[1] + ".json"); Files.createDirectories(file.getParent());
      Files.writeString(file, new GsonBuilder().create().toJson(out));
      log(String.format(Locale.ROOT, "MESH480 COMPLETE %s sections=%d vertices=%d crc=%s mean=%.3fms/section last=%.1fms", args[1], rows.size(), vertices,
          Long.toHexString(all.getValue()), Arrays.stream(best).sum() / rows.size(), totals[rounds - 1]));
    } finally {
      WaterLighting.clear(); for (var section : meshes) section.method_302();
      GL11.glDeleteLists(lists, sources.size() * 3); pool.close();
    }
  }
  /** Set while the control arm builds: native render regions and uncached terrain reads. */
  public static boolean bypass;

  /** LABEL SECTIONS: builds every section both ways in one tick, by day, dusk and night, with and without a held torch. */
  static void pairs(Minecraft mc, String[] args) throws Exception {
    int limit = Integer.parseInt(args[2]);
    class_66[] live = (class_66[])field(mc.worldRenderer, "field_1809");
    var sources = Arrays.stream(live).filter(Objects::nonNull)
        .filter(m -> mc.world.method_155(m.field_231 - 1, m.field_232 - 1, m.field_233 - 1, m.field_231 + 16, m.field_232 + 16, m.field_233 + 16))
        .sorted(Comparator.comparingDouble((class_66 m) -> Math.pow(m.field_231 + 8 - mc.player.x, 2) + Math.pow(m.field_232 + 8 - mc.player.y, 2) + Math.pow(m.field_233 + 8 - mc.player.z, 2)))
        .limit(limit).toList();
    int lists = GL11.glGenLists(3), darkness = mc.world.field_202; var pool = new MeshBenchmarkBuffers();
    var hand = mc.player.inventory.main[mc.player.inventory.selectedSlot];
    var admitted = HeldLighting.class.getDeclaredField("admitted"); admitted.setAccessible(true);
    long mismatches = WaterTerrain.mismatches(); var results = new ArrayList<String>(); int bad = 0;
    try {
      for (boolean held : new boolean[]{false, true}) {
        mc.player.inventory.main[mc.player.inventory.selectedSlot] = held ? new net.minecraft.item.ItemStack(50, 1, 0) : null;
        HeldLighting.reset(); if (held) HeldLighting.beginCapture(mc, 1); else HeldLighting.frame(mc, 1);
        try {
          for (int sky : new int[]{0, 5, 11}) {
            mc.world.field_202 = sky; WaterTerrain.prepare(mc); long vertices = 0; int differ = 0, daylight = 0, flags = 0; CRC32 crc = new CRC32();
            for (var source : sources) {
              List<Object>[] arms = new List[2]; List<java.nio.ByteBuffer>[] bytes = new List[2];
              for (int arm = 0; arm < 2; arm++) {
                var section = new class_66(mc.world, new ArrayList<>(), source.field_231, source.field_232, source.field_233, 16, lists); pool.attach(section);
                bypass = arm == 0; admitted.setInt(null, 0); section.field_249 = true; RenderControls.beginRender(false);
                try { section.method_296(); } finally { RenderControls.endRender(); bypass = false; }
                bytes[arm] = new ArrayList<>();
                for (int pass = 0; pass < 2; pass++) if (!section.field_244[pass]) {
                  var data = WaterTerrainChecks.read(section, pass); bytes[arm].add(data); if (arm == 1) { crc.update(data.duplicate()); vertices += data.capacity() / 32; }
                }
                var extra = (WaterTerrainSection)section;
                arms[arm] = List.of(section.field_244[0], section.field_244[1], extra.power$waterColumn(), extra.power$heldLightReady(), extra.power$heldLightRejected(), section.field_224.size(), section.field_223);
                section.method_302();
              }
              if (!bytes[0].equals(bytes[1])) { differ++; if (differ < 4) log("PAIRS480 BYTES " + List.of(source.field_231, source.field_232, source.field_233)); }
              if (!arms[0].subList(0, 6).equals(arms[1].subList(0, 6))) { flags++; if (flags < 4) log("PAIRS480 FLAGS " + arms[0] + " " + arms[1]); }
              if (!arms[0].get(6).equals(arms[1].get(6))) daylight++;
            }
            bad += differ + flags; results.add("held=" + held + " sky=" + sky + " vertices=" + vertices + " crc=" + Long.toHexString(crc.getValue()) + " bytes=" + differ + " flags=" + flags + " daylight=" + daylight);
          }
        } finally { if (held) HeldLighting.endCapture(); }
      }
    } finally {
      bypass = false; mc.world.field_202 = darkness; mc.player.inventory.main[mc.player.inventory.selectedSlot] = hand; HeldLighting.reset(); WaterLighting.clear();
      GL11.glDeleteLists(lists, 3); pool.close();
    }
    log("PAIRS480 " + (bad == 0 ? "EQUAL " : "DIFFERENT ") + args[1] + " sections=" + sources.size() + census(mc, sources) + " passMismatches=" + (WaterTerrain.mismatches() - mismatches) + " " + String.join(" | ", results));
  }
  private record Named(int name, float minU, float minV) {}
  private static Map<Long, Named> sprites;
  private static int atlasWidth, atlasHeight;
  private static Object get(Object target, String method, Object... values) throws Exception {
    for (var type = target instanceof Class<?> c ? c : target.getClass(); type != null; type = type.getSuperclass()) for (var m : type.getDeclaredMethods())
      if (m.getName().equals(method) && m.getParameterCount() == values.length && !m.isBridge()) { m.setAccessible(true); return m.invoke(target, values); }
    throw new NoSuchMethodException(method);
  }
  /** Names each quad's texture and its place inside it, because every launch packs the atlas in a different order. */
  private static java.nio.ByteBuffer named(java.nio.ByteBuffer mesh) throws Exception {
    if (sprites == null) {
      sprites = new HashMap<>(); String api = "net.modificationstation.stationapi.api.client.";
      var atlas = get(get(Class.forName(api + "StationRenderAPI"), "getBakedModelManager"), "getAtlas", Class.forName(api + "texture.atlas.Atlases").getField("GAME_ATLAS_TEXTURE").get(null));
      atlasWidth = (int)get(atlas, "getWidth"); atlasHeight = (int)get(atlas, "getHeight");
      for (var entry : ((Map<?, ?>)field(atlas, "sprites")).entrySet()) {
        Object sprite = entry.getValue(); float minU = (float)get(sprite, "getMinU"), minV = (float)get(sprite, "getMinV");
        int endU = Math.round((float)get(sprite, "getMaxU") * atlasWidth), endV = Math.round((float)get(sprite, "getMaxV") * atlasHeight);
        for (int v = Math.round(minV * atlasHeight); v < endV; v++) for (int u = Math.round(minU * atlasWidth); u < endU; u++)
            sprites.put((long)v << 32 | u, new Named(entry.getKey().toString().hashCode(), minU, minV));
      }
    }
    var out = java.nio.ByteBuffer.allocate(mesh.capacity()).order(java.nio.ByteOrder.nativeOrder()); out.put(mesh.duplicate()); out.flip();
    for (int quad = 0; quad + 128 <= out.limit(); quad += 128) {
      float u = 0, v = 0; for (int i = 0; i < 4; i++) { u += out.getFloat(quad + i * 32 + 12) / 4; v += out.getFloat(quad + i * 32 + 16) / 4; }
      var sprite = sprites.get((long)(int)(v * atlasHeight) << 32 | (int)(u * atlasWidth));
      if (sprite == null) continue;
      for (int i = 0; i < 4; i++) {
        int at = quad + i * 32 + 12;
        int inU = Math.round((out.getFloat(at) - sprite.minU) * atlasWidth * 16), inV = Math.round((out.getFloat(at + 4) - sprite.minV) * atlasHeight * 16);
        out.putInt(at, sprite.name).putInt(at + 4, inU << 16 | inV & 0xffff);
      }
    }
    return out;
  }
  /** LABEL: every native block in eight metadata states, beside itself and beside stone. Compare the report between builds. */
  static void gallery(Minecraft mc, String[] args) throws Exception {
    int x = (int)Math.floor(mc.player.x) & ~15, z = (int)Math.floor(mc.player.z) & ~15, y = 100, cell = 0;
    for (int bx = -1; bx <= 32; bx++) for (int bz = -1; bz <= 32; bz++) for (int by = 98; by < 112; by++) check(mc.world.getBlockId(x + bx, by, z + bz) == 0, "needs open sky");
    try {
      for (int id = 1; id <= 96; id++) for (int meta = 0; meta < 8; meta++, cell++) {
        int bx = x + cell % 16 * 2, bz = z + cell / 16 % 16 * 2, by = y + cell / 256 * 3;
        if (net.minecraft.block.Block.BLOCKS[id] == null || id == 36 || meta > 5 && (id == 29 || id == 33 || id == 34)) continue; // Moving pistons need a block entity, and pistons face six ways.
        mc.world.method_154(bx, by - 1, bz, 1, 0); mc.world.method_154(bx, by, bz, id, meta); mc.world.method_154(bx + 1, by, bz, id, meta);
        if (cell % 3 == 0) mc.world.method_154(bx, by, bz + 1, 1, 0);
      }
      run(mc, new String[]{"mesh", args[1], "100000", "1", "raw"}); if (args.length > 2) pairs(mc, new String[]{"pairs", args[1], args[2]});
    } finally {
      for (int bx = 0; bx <= 32; bx++) for (int bz = 0; bz <= 32; bz++) for (int by = 98; by < 112; by++) mc.world.method_154(x + bx, by, z + bz, 0, 0);
    }
  }
  /** What the compared sections contain, so varied terrain is really covered. */
  private static String census(Minecraft mc, List<class_66> sources) {
    var counts = new TreeMap<Integer, Integer>();
    for (var m : sources) for (int i = 0; i < 4096; i++) counts.merge(mc.world.getBlockId(m.field_231 + (i & 15), m.field_232 + (i >> 8), m.field_233 + (i >> 4 & 15)), 1, Integer::sum);
    int water = counts.getOrDefault(8, 0) + counts.getOrDefault(9, 0), lava = counts.getOrDefault(10, 0) + counts.getOrDefault(11, 0);
    return " blockTypes=" + counts.size() + " water=" + water + " lava=" + lava + " leaves=" + counts.getOrDefault(18, 0) + " glowstone=" + counts.getOrDefault(89, 0);
  }
  private static boolean filled(Minecraft mc, class_66 m) {
    for (int y = 0; y < 16; y += 3) for (int z = 0; z < 16; z += 3) for (int x = 0; x < 16; x += 3)
      if (mc.world.getBlockId(m.field_231 + x, m.field_232 + y, m.field_233 + z) != 0) return true;
    return false;
  }
}
