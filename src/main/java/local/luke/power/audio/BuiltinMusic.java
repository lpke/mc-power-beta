package local.luke.power.audio;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Pinned game asset metadata; filenames remain stable setting and queue identifiers. */
public final class BuiltinMusic {
  private BuiltinMusic() {}
  public record Track(String file, String title, String era, String usage, String sha1, int size) {
    public String id() { return "music:" + file; }
    public boolean creative() { return usage.equals("Creative"); }
    public boolean background() { return usage.equals("Overworld") || creative(); }
    public String group() { return era + (usage.equals("Overworld") ? "" : " / " + usage); }

  }
  /** The twelve original Beta 1.7.3 world tracks, in native filename order. */
  public static final List<String> VANILLA = List.of(
      "music:calm1.ogg", "music:calm2.ogg", "music:calm3.ogg",
      "music:hal1.ogg", "music:hal2.ogg", "music:hal3.ogg", "music:hal4.ogg",
      "music:nuance1.ogg", "music:nuance2.ogg",
      "music:piano1.ogg", "music:piano2.ogg", "music:piano3.ogg");
  public static final List<Track> TRACKS = load();
  private static final Map<String, Track> BY_STEM = new HashMap<>();
  static { for (Track track : TRACKS) BY_STEM.put(stem(track.file), track); }
  /** Manifest order is chronological; shared survival/creative tracks appear only once. */
  public static final List<String> GROUPS = groups();
  private static List<String> groups() {
    List<String> eras = List.of("Alpha", "Beta", "Update Aquatic", "Nether Update", "Caves & Cliffs",
        "The Wild Update", "Trails & Tales", "Tricky Trials", "Chase the Skies", "Chaos Cubed");
    List<String> uses = List.of("Overworld", "Creative", "Menu", "Records", "Credits", "Album extras", "Nether", "End");
    return TRACKS.stream().sorted(Comparator.comparingInt((Track t) -> eras.indexOf(t.era()))
        .thenComparingInt(t -> uses.indexOf(t.usage()))).map(Track::group).distinct().toList();
  }
  private static List<Track> load() {
    try (var in = BuiltinMusic.class.getResourceAsStream("/assets/powerbeta/music/manifest.json")) {
      if (in == null) throw new IOException("Missing soundtrack manifest");
      JsonArray values = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8))
          .getAsJsonObject().getAsJsonArray("tracks");
      List<Track> tracks = new ArrayList<>();
      Set<String> names = new HashSet<>();
      for (JsonElement value : values) {
        JsonObject t = value.getAsJsonObject();
        Track track = new Track(t.get("file").getAsString(), t.get("title").getAsString(),
            t.get("era").getAsString(), t.get("usage").getAsString(),
            t.get("sha1").getAsString(), t.get("size").getAsInt());
        if (!track.file.matches("[a-z0-9_]+\\.ogg") || !names.add(track.file))
          throw new IOException("Invalid soundtrack manifest");
        tracks.add(track);
      }
      return List.copyOf(tracks);
    } catch (IOException | RuntimeException e) { throw new ExceptionInInitializerError(e); }
  }

  public static Track find(String id) { return BY_STEM.get(stem(filename(id))); }
  /** The track filename without its library prefix. */
  public static String filename(String id) { return id.startsWith("music:") ? id.substring("music:".length()) : id; }
  /** The filename without a non-empty extension. */
  private static String stem(String filename) {
    int dot = filename.lastIndexOf('.');
    return dot < 0 || dot == filename.length() - 1 ? filename : filename.substring(0, dot);
  }

  public static String label(String filename) {
    Track track = find(filename);
    return track == null || stem(filename).replace('_', ' ').equalsIgnoreCase(track.title)
        ? filename : filename + " (" + track.title + ")";
  }
}
