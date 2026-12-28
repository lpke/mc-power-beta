package local.luke.power.validation;

import static local.luke.power.validation.Validation.*;
import com.google.gson.GsonBuilder;
import java.lang.management.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;
import org.lwjgl.opengl.*;

/**
 * Whole-frame work profiler. A frame runs from one real buffer swap to the next, minus the frame limiter's wait.
 * A side thread samples the main thread's stack while a frame is running and keeps only samples from slow frames.
 */
public final class Frames480Checks {
  private static final int LIMIT = 200_000;
  private static volatile Task task;
  private Frames480Checks() {}

  /** run LABEL idle|turn|travel|edit|light|ui SECONDS [SLOW_MS] [STEP] */
  public static void run(Minecraft mc, String command) throws Exception {
    String[] args = command.trim().split("\\s+");
    if (args[0].equals("stop")) { finish("stopped"); return; }
    if (args[0].equals("setup")) { setup(mc, args); return; }
    if (args[0].equals("spawn")) { spawn(mc, args[1], Integer.parseInt(args[2])); return; }
    if (args[0].equals("mesh")) { Mesh480Checks.run(mc, args); return; }
    if (args[0].equals("pairs")) { Mesh480Checks.pairs(mc, args); return; }
    if (args[0].equals("gallery")) { Mesh480Checks.gallery(mc, args); return; }
    if (args[0].equals("ticks")) { Ticks480Checks.run(mc, args); return; }
    if (args[0].equals("clear")) { clear(mc); return; }
    check(args[0].equals("run") && args.length >= 4 && task == null, "frames-480 run LABEL ACTION SECONDS [SLOW_MS] [STEP]");
    check(args[1].matches("[a-zA-Z0-9_.-]{1,80}"), "invalid label");
    check(mc.world != null && !mc.world.isRemote && mc.player != null, "open a disposable singleplayer world");
    Task next = new Task(mc, args[1], args[2], Integer.parseInt(args[3]), args.length > 4 ? Double.parseDouble(args[4]) : 4,
        args.length > 5 && !args[2].equals("screens") ? Double.parseDouble(args[5]) : args[2].equals("turn") ? 4 : .5);
    if (args[2].equals("screens")) next.screens = Arrays.copyOfRange(args, 5, args.length);
    task = next;
    Thread sampler = new Thread(() -> sample(next), "Frame stack sampler"); sampler.setDaemon(true); sampler.setPriority(Thread.MAX_PRIORITY); sampler.start();
    log("FRAMES480 START " + next.label);
  }

  private static void setup(Minecraft mc, String[] args) throws Exception {
    switch (args[1]) {
      case "mode" -> CreativeVehicleChecks.mode(mc, args[2]);
      case "window" -> { Display.setDisplayMode(new DisplayMode(Integer.parseInt(args[2]), Integer.parseInt(args[3]))); }
      case "screen" -> mc.setScreen(args[2].equals("none") ? null : screen(mc, args[2]));
      case "fly" -> { Class<?> mode = Class.forName("local.luke.power.creative.api.ModePlayer"); mode.getMethod("power_flying", boolean.class).invoke(mc.player, true); }
      case "fancy" -> { mc.options.fancyGraphics = args[2].equals("on"); mc.worldRenderer.method_1537(); }
      case "portal" -> mc.method_2139();
      case "quit" -> mc.scheduleStop();
      case "look" -> { mc.player.prevYaw = mc.player.yaw = Float.parseFloat(args[2]); mc.player.prevPitch = mc.player.pitch = Float.parseFloat(args[3]); }
      case "cave" -> cave(mc);
      case "autosave" -> {
        int ticks = (int)UiChecks.field(mc.world, "field_212");
        log("FRAMES480 AUTOSAVE dimension=" + mc.player.dimensionId + " ticks=" + ticks);
      }
      case "heights" -> {
        int x = (int)Math.floor(mc.player.x), z = (int)Math.floor(mc.player.z), surface = top(mc.world, x, z), floor = surface;
        while (floor > 1 && mc.world.method_1779(x, floor - 1, z) == net.minecraft.block.Material.WATER) floor--;
        log("FRAMES480 HEIGHTS " + surface + " floor=" + floor);
      }
      case "gc" -> System.gc();
      case "f3" -> mc.options.debugHud = args[2].equals("on");
      case "rules" -> AccessRules.of(mc.world.method_262()).allAllowed(true);
      default -> throw new IllegalArgumentException("mode|window|time|screen|gc");
    }
  }

  private static final List<net.minecraft.entity.Entity> spawned = new ArrayList<>();
  private static void spawn(Minecraft mc, String name, int count) throws Exception {
    Random random = new Random(480);
    for (int i = 0; i < count; i++) {
      net.minecraft.entity.Entity entity = net.minecraft.class_206.method_732(name, mc.world);
      check(entity != null, "unknown entity " + name);
      double angle = random.nextDouble() * Math.PI * 2, distance = 4 + random.nextDouble() * 20;
      int x = (int)Math.floor(mc.player.x + Math.cos(angle) * distance), z = (int)Math.floor(mc.player.z + Math.sin(angle) * distance);
      entity.method_1341(x + .5, top(mc.world, x, z) + .1, z + .5, random.nextFloat() * 360, 0);
      if (mc.world.method_210(entity)) spawned.add(entity);
    }
    log("FRAMES480 SPAWNED " + spawned.size());
  }
  /** Moves into the roomiest dark cave nearby, so that both builds are captured from the same spot. */
  private static void cave(Minecraft mc) throws Exception {
    int centerX = (int)Math.floor(mc.player.x), centerZ = (int)Math.floor(mc.player.z), best = 0, x = 0, y = 0, z = 0;
    for (int dx = -60; dx <= 60; dx += 3) for (int dz = -60; dz <= 60; dz += 3) for (int cy = 14; cy <= 44; cy += 3) {
      int air = 0;
      for (int ax = -4; ax <= 4; ax++) for (int az = -4; az <= 4; az++) for (int ay = -2; ay <= 3; ay++)
        if (mc.world.getBlockId(centerX + dx + ax, cy + ay, centerZ + dz + az) == 0) air++;
      if (air > best && mc.world.getBlockId(centerX + dx, cy, centerZ + dz) == 0) { best = air; x = centerX + dx; y = cy; z = centerZ + dz; }
    }
    log("FRAMES480 CAVE " + x + " " + y + " " + z + " air=" + best);
  }
  private static int top(World world, int x, int z) { int y = 126; while (y > 1 && world.getBlockId(x, y - 1, z) == 0) y--; return y; }
  private static void clear(Minecraft mc) { for (var entity : spawned) entity.markDead(); spawned.clear(); }

  public static void syncing(boolean waiting) {
    Task t = task; if (t == null || Thread.currentThread() != t.thread) return;
    long now = System.nanoTime();
    if (waiting) { t.waitStart = now; t.waiting = true; }
    else if (t.waitStart != 0) { t.waited += now - t.waitStart; t.waitStart = 0; t.waiting = false; }
  }
  public static void swapping() {
    Task t = task; if (t == null || Thread.currentThread() != t.thread) return;
    t.swapStart = System.nanoTime();
  }
  public static void swapped() {
    Task t = task; if (t == null || Thread.currentThread() != t.thread || t.swapStart == 0) return;
    long now = System.nanoTime();
    if (now >= t.from && t.frameStart != 0) {
      if (t.allocated < 0) { t.allocated = allocated(); t.collections = collections(); t.collectionMs = collectionMs(); }
      double interval = (now - t.frameStart) / 1e6, swap = (now - t.swapStart) / 1e6, busy = interval - swap - t.waited / 1e6;
      if (t.frames < LIMIT) { t.busy[t.frames] = busy; t.interval[t.frames] = interval; t.swap[t.frames] = swap; t.ticked[t.frames] = t.ticks; t.tickTime[t.frames] = t.tickMs; t.frames++; }
      if (busy >= t.slow && t.spikes.size() < 4000) {
        List<StackTraceElement[]> stacks; synchronized (t.samples) { stacks = new ArrayList<>(t.samples); }
        t.spikes.add(new Spike((now - t.from) / 1e9, busy, interval, t.ticks, t.tickMs, stacks));
      }
    }
    synchronized (t.samples) { t.samples.clear(); t.frameId++; }
    t.frameStart = now; t.waited = 0; t.ticks = 0; t.tickMs = 0; t.swapStart = 0;
  }
  public static long tickStart() { Task t = task; return t == null ? 0 : System.nanoTime(); }
  public static void ticked(long started) { Task t = task; if (t != null && started != 0) { t.ticks++; t.tickMs += (System.nanoTime() - started) / 1e6; } }

  private static void sample(Task t) {
    long wait = (long)(Math.min(1.5, t.slow * .25) * 1e6);
    while (task == t) {
      LockSupport.parkNanos(200_000);
      long start = t.frameStart;
      if (start == 0 || t.waiting || System.nanoTime() - start - t.waited < wait && t.slow > 0 || System.nanoTime() < t.from) continue;
      int id = t.frameId; StackTraceElement[] stack = t.thread.getStackTrace();
      synchronized (t.samples) { if (t.frameId == id && t.samples.size() < 2000) t.samples.add(stack); }
    }
  }

  public static void tick(Minecraft mc) {
    Task t = task; if (t == null) return;
    try {
      if (mc.world != t.world) { finish("world-changed"); return; }
      if (System.nanoTime() >= t.until) { finish("complete"); return; }
      t.count++;
      switch (t.action) {
        case "turn" -> mc.player.yaw = t.yaw + (float)(t.count * t.step);
        case "travel" -> {
          double heading = Math.toRadians(t.yaw);
          mc.player.method_1340(t.x - Math.sin(heading) * t.count * t.step, t.y, t.z + Math.cos(heading) * t.count * t.step);
          mc.player.velocityX = mc.player.velocityY = mc.player.velocityZ = 0;
        }
        case "edit", "light" -> {
          int id = t.action.equals("edit") ? 4 : 50, x = (int)Math.floor(t.x) + 2, z = (int)Math.floor(t.z) + 2, y = top(mc.world, x, z);
          if (t.edited) { mc.world.method_229(t.ex, t.ey, t.ez, 0); t.edited = false; }
          else { t.ex = x; t.ey = y; t.ez = z; mc.world.method_229(x, y, z, id); t.edited = true; }
        }
        case "screens" -> {
          // Open for half a second, close for half a second, so both transitions are sampled.
          int phase = (int)(t.count % 20);
          if (phase == 5) mc.setScreen(screen(mc, t.screens[(int)(t.count / 20) % t.screens.length]));
          else if (phase == 15) mc.setScreen(null);
        }
        case "reload" -> {
          // Rebuild every section, then report how long the queue takes to empty.
          var queue = rebuildQueue(mc);
          if (t.count == 80) { mc.worldRenderer.method_1537(); t.reloaded = System.nanoTime(); }
          else if (t.reloaded != 0 && queue.isEmpty()) { log("FRAMES480 SETTLED " + t.label + " ms=" + (System.nanoTime() - t.reloaded) / 1_000_000); t.reloaded = 0; }
        }
        case "explode" -> {
          // One creeper-sized blast a second along a line away from the player.
          if (t.count % 20 == 5) { int x = (int)Math.floor(t.x) + 6 + (int)(t.count / 20) * 5, z = (int)Math.floor(t.z) + 6; mc.world.method_187(null, x, top(mc.world, x, z), z, 3); }
        }
        case "sounds" -> {
          // A different native sound every five ticks and a new song every four seconds.
          var names = new ArrayList<>(local.luke.power.audio.AudioController.sounds(mc));
          if (t.count % 5 == 0) mc.world.method_150(t.x, t.y, t.z, names.get((int)(t.count / 5 * 7 % names.size())), .5F, 1);
          if (t.count % 80 == 10) local.luke.power.audio.AudioController.next();
        }
        case "blocks" -> {
          // Break and replace a small wall each second: particles, light, neighbours and meshes together.
          int phase = (int)(t.count % 20);
          if (phase < 9) { int x = (int)Math.floor(t.x) + 2 + phase % 3, z = (int)Math.floor(t.z) + 2, y = top(mc.world, x, z); mc.world.method_229(x, y, z, 4); t.placed.add(new int[]{x, y, z}); }
          else if (!t.placed.isEmpty()) { int[] at = t.placed.remove(t.placed.size() - 1); mc.field_2808.method_322(at[0], at[1], at[2], 4, 0); mc.world.method_229(at[0], at[1], at[2], 0); }
        }
        default -> {}
      }
    } catch (Exception error) { throw new IllegalStateException(error); }
  }

  private static List<?> rebuildQueue(Minecraft mc) throws ReflectiveOperationException {
    var field = net.minecraft.client.render.WorldRenderer.class.getDeclaredField("field_1807"); field.setAccessible(true);
    return (List<?>)field.get(mc.worldRenderer);
  }

  private static net.minecraft.client.gui.screen.Screen screen(Minecraft mc, String name) throws Exception {
    if (name.equals("inventory")) return new net.minecraft.class_585(mc.player);
    if (name.equals("hud")) return new local.luke.power.ui.HudEditorScreen((local.luke.power.ui.PowerOptionsScreen)mc.currentScreen, local.luke.power.ui.HudEditorSettings.ENTRY);
    var type = Class.forName(name);
    for (var constructor : type.getConstructors()) {
      var types = constructor.getParameterTypes(); var values = new Object[types.length]; boolean okay = true;
      for (int i = 0; i < types.length; i++) {
        if (types[i] == Minecraft.class) values[i] = mc;
        else if (types[i].isInstance(mc.player)) values[i] = mc.player;
        else if (types[i] == net.minecraft.client.option.GameOptions.class) values[i] = mc.options;
        else if (net.minecraft.client.gui.screen.Screen.class.isAssignableFrom(types[i])) values[i] = null;
        else okay = false;
      }
      if (okay) return (net.minecraft.client.gui.screen.Screen)constructor.newInstance(values);
    }
    throw new IllegalArgumentException("no usable constructor for " + name);
  }
  private static void finish(String status) throws Exception {
    Task t = task; if (t == null) return; task = null;
    long bytes = t.allocated < 0 ? 0 : allocated() - t.allocated;
    if (t.mc.world == t.world) {
      if (t.action.equals("screens")) t.mc.setScreen(null);
      for (int[] at : t.placed) t.world.method_229(at[0], at[1], at[2], 0);
      if (t.edited) t.world.method_229(t.ex, t.ey, t.ez, 0);
      if (t.action.equals("travel") && !t.label.endsWith("-stay")) { t.mc.player.method_1340(t.x, t.y, t.z); t.mc.player.prevX = t.x; t.mc.player.prevY = t.y; t.mc.player.prevZ = t.z; }
      if (t.action.equals("turn")) t.mc.player.prevYaw = t.mc.player.yaw = t.yaw;
    }
    var out = new LinkedHashMap<String, Object>();
    out.put("label", t.label); out.put("action", t.action); out.put("status", status); out.put("renderer", GL11.glGetString(GL11.GL_RENDERER));
    out.put("window", List.of(t.mc.displayWidth, t.mc.displayHeight)); out.put("frames", t.frames);
    double seconds = (System.nanoTime() - t.from) / 1e9; out.put("seconds", seconds);
    out.put("allocatedKBPerFrame", bytes / 1024. / Math.max(1, t.frames)); out.put("allocatedMBPerSecond", bytes / 1048576. / seconds);
    out.put("collections", collections() - t.collections); out.put("collectionMs", collectionMs() - t.collectionMs);
    out.put("busyMs", stats(t.busy, t.frames)); out.put("intervalMs", stats(t.interval, t.frames)); out.put("swapMs", stats(t.swap, t.frames));
    double[] ticks = new double[t.frames], renders = new double[t.frames]; int count = 0, plain = 0;
    for (int i = 0; i < t.frames; i++) if (t.ticked[i] > 0) ticks[count++] = t.tickTime[i] / t.ticked[i]; else renders[plain++] = t.busy[i];
    out.put("tickMs", stats(ticks, count)); out.put("renderOnlyMs", stats(renders, plain));
    Map<String, double[]> total = new HashMap<>(), leaves = new HashMap<>();
    List<Map<String, Object>> rows = new ArrayList<>(); long samples = 0;
    for (Spike spike : t.spikes) {
      double each = spike.stacks.isEmpty() ? 0 : spike.busy / spike.stacks.size(); samples += spike.stacks.size();
      Map<String, double[]> own = new HashMap<>();
      for (var stack : spike.stacks) {
        Set<String> seen = new HashSet<>(); boolean first = true;
        for (var frame : stack) {
          String name = frame.getClassName() + "." + frame.getMethodName();
          if (first) { leaves.computeIfAbsent(name, k -> new double[1])[0] += each; first = false; }
          if (seen.add(name)) { total.computeIfAbsent(name, k -> new double[1])[0] += each; own.computeIfAbsent(name, k -> new double[1])[0] += each; }
        }
      }
      var row = new LinkedHashMap<String, Object>(); row.put("at", spike.at); row.put("busyMs", spike.busy); row.put("intervalMs", spike.interval);
      row.put("ticks", spike.ticks); row.put("tickMs", spike.tickMs); row.put("samples", spike.stacks.size()); row.put("top", top(own, 60)); rows.add(row);
    }
    rows.sort(Comparator.comparingDouble(row -> -(double)row.get("busyMs")));
    out.put("spikes", t.spikes.size()); out.put("samples", samples); out.put("inclusiveMs", top(total, 260)); out.put("leafMs", top(leaves, 90));
    out.put("worst", rows.subList(0, Math.min(30, rows.size())));
    Path file = Path.of("power-beta-data/reports/frames-480", t.label + "-" + System.currentTimeMillis() + ".json");
    Files.createDirectories(file.getParent()); Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(out) + "\n");
    log("FRAMES480 " + status.toUpperCase(Locale.ROOT) + " report=" + file);
  }

  private static Map<String, Double> top(Map<String, double[]> values, int limit) {
    var result = new LinkedHashMap<String, Double>();
    values.entrySet().stream().sorted((a, b) -> Double.compare(b.getValue()[0], a.getValue()[0])).limit(limit)
        .forEach(entry -> result.put(entry.getKey(), Math.round(entry.getValue()[0] * 1000) / 1000d));
    return result;
  }
  private static Map<String, Object> stats(double[] values, int count) {
    double[] sorted = Arrays.copyOf(values, count); Arrays.sort(sorted); var out = new LinkedHashMap<String, Object>();
    double sum = 0; for (double value : sorted) sum += value;
    out.put("count", count); out.put("mean", count == 0 ? 0 : sum / count);
    for (double p : new double[]{50, 90, 95, 99, 99.9}) out.put("p" + p, count == 0 ? 0 : sorted[Math.min(count - 1, (int)Math.ceil(count * p / 100) - 1)]);
    out.put("max", count == 0 ? 0 : sorted[count - 1]);
    for (double limit : new double[]{4, 6.25, 8.333, 16.667, 33.333, 50}) { int over = 0; for (double value : sorted) if (value > limit) over++; out.put("over" + limit, over); }
    return out;
  }
  private static long allocated() { return ((com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean()).getThreadAllocatedBytes(Thread.currentThread().getId()); }
  private static long collections() { return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(GarbageCollectorMXBean::getCollectionCount).sum(); }
  private static long collectionMs() { return ManagementFactory.getGarbageCollectorMXBeans().stream().mapToLong(GarbageCollectorMXBean::getCollectionTime).sum(); }

  private record Spike(double at, double busy, double interval, int ticks, double tickMs, List<StackTraceElement[]> stacks) {}
  private static final class Task {
    final Minecraft mc; final World world; final String label, action; final double slow, step;
    final Thread thread = Thread.currentThread(); final long from = System.nanoTime() + 1_500_000_000L, until;
    final double x, y, z; final float yaw;
    final double[] busy = new double[LIMIT], interval = new double[LIMIT], swap = new double[LIMIT], tickTime = new double[LIMIT]; final int[] ticked = new int[LIMIT];
    final List<StackTraceElement[]> samples = new ArrayList<>(); final List<Spike> spikes = new ArrayList<>();
    volatile long frameStart, waited; volatile boolean waiting; volatile int frameId;
    long waitStart, swapStart, allocated = -1, collections, collectionMs; int frames, ticks, count, ex, ey, ez; double tickMs; boolean edited;
    long reloaded; String[] screens = {}; final List<int[]> placed = new ArrayList<>();
    Task(Minecraft mc, String label, String action, int seconds, double slow, double step) {
      this.mc = mc; world = mc.world; this.label = label; this.action = action; this.slow = slow; this.step = step;
      until = from + seconds * 1_000_000_000L; x = mc.player.x; y = mc.player.y; z = mc.player.z; yaw = mc.player.yaw;
    }
  }
}
