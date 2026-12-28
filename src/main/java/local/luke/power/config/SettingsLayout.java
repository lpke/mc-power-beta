package local.luke.power.config;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Presentation order is independent of backend registration and reflection order. */
public final class SettingsLayout {
  private static final Map<String, List<String>> GROUPS = load();
  private static final List<String> PAGES = List.copyOf(GROUPS.keySet());

  private SettingsLayout() {}

  private static Map<String, List<String>> load() {
    try (var in = SettingsLayout.class.getResourceAsStream("/assets/powerbeta/settings-layout.json")) {
      if (in == null) throw new IOException("Missing settings layout");
      var data = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
      Map<String, List<String>> result = new LinkedHashMap<>();
      data.entrySet().forEach(e -> {
        List<String> groups = new ArrayList<>();
        e.getValue().getAsJsonArray().forEach(v -> groups.add(v.getAsString()));
        if (new HashSet<>(groups).size() != groups.size()) throw new IllegalStateException("Duplicate group: " + e.getKey());
        result.put(e.getKey(), List.copyOf(groups));
      });
      return Collections.unmodifiableMap(result);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  public static Set<String> initiallyCollapsed() {
    Set<String> result = new HashSet<>();
    GROUPS.forEach((page, groups) -> {
      for (String group : groups) {
        boolean closed = page.equals("Interface") && !Set.of("", "General", "Title screen").contains(group)
            || page.equals("Gameplay") || page.equals("Fixes")
            || page.equals("Video") && Set.of("Entity visibility", "Particles").contains(group)
            || page.equals("Map") && group.equals("Performance")
            || page.equals("Audio") && group.equals("Extra sounds")
            || page.equals("Advanced") && Set.of("Achievement recovery", "Miscellaneous").contains(group);
        if (closed) result.add(page + "/" + group);
      }
    });
    return result;
  }

  public static List<String> groups(String page) { return GROUPS.getOrDefault(page, List.of()); }

  public static List<Setting> ordered(List<Setting> settings) {
    return settings.stream().map(Placed::new).sorted(PLACEMENT).map(Placed::setting).toList();
  }
  private static final Comparator<Placed> PLACEMENT = Comparator.comparingInt(Placed::page)
      .thenComparingInt(Placed::group).thenComparingDouble(Placed::order);
  private record Placed(Setting setting, int page, int group, double order) {
    Placed(Setting setting) {
      this(setting, index(PAGES, setting.page), index(groups(setting.page), setting.group),
          Catalog.number(Catalog.metadata(setting.id), "order", Double.MAX_VALUE));
    }
  }

  private static int index(List<String> values, String value) {
    int index = values.indexOf(value);
    return index < 0 ? Integer.MAX_VALUE : index;
  }
}
