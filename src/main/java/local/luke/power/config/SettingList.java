package local.luke.power.config;

import java.util.*;

/** Settings in registration order, with direct lookup by their stable IDs. Callers outside this package only read. */
public final class SettingList extends AbstractList<Setting> implements RandomAccess {
  private final List<Setting> values = new ArrayList<>();
  private final NavigableMap<String, Setting> byId = new TreeMap<>();

  public SettingList() {}
  public SettingList(Collection<Setting> settings) { settings.forEach(this::append); }

  /** The setting with this ID, or null. */
  public Setting find(String id) { return id == null ? null : byId.get(id); }
  public static Setting find(Collection<Setting> settings, String id) {
    if (settings instanceof SettingList list) return list.find(id);
    for (Setting setting : settings) if (setting.id.equals(id)) return setting;
    return null;
  }
  public boolean hasPrefix(String prefix) {
    String next = byId.ceilingKey(prefix);
    return next != null && next.startsWith(prefix);
  }
  public boolean on(String id) {
    Setting setting = find(id);
    return setting != null && setting.value.getAsBoolean();
  }
  public int number(String id, int fallback) {
    Setting setting = find(id);
    return setting == null ? fallback : setting.value.getAsInt();
  }

  void append(Setting setting) {
    if (byId.putIfAbsent(setting.id, setting) != null) throw new IllegalArgumentException("Duplicate setting " + setting.id);
    values.add(setting);
  }
  void removeBackend(String backend) {
    values.removeIf(setting -> setting.backend.equals(backend) && byId.remove(setting.id) != null);
  }

  public Setting get(int index) { return values.get(index); }
  public int size() { return values.size(); }
  public Iterator<Setting> iterator() { return Collections.unmodifiableList(values).iterator(); }
  public Spliterator<Setting> spliterator() { return values.spliterator(); }
}
