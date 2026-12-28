package local.luke.power.config;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonPrimitive;
import java.util.List;
import org.junit.jupiter.api.Test;

class SettingListTest {
  private static Setting setting(String id, String backend, int value) {
    var number = new JsonPrimitive(value);
    return new Setting(id, backend, "Page", "", id, "", Setting.Kind.INTEGER, number, number, 0, 100, 1, List.of(), false);
  }
  private final SettingList list = new SettingList(List.of(setting("b.two", "b", 2), setting("a.one", "a", 1), setting("b.three", "b", 3)));

  @Test void orderIsRegistrationWhileLookupsAreByStableId() {
    assertEquals(List.of("b.two", "a.one", "b.three"), list.stream().map(s -> s.id).toList());
    assertSame(list.get(1), list.find("a.one"));
    assertNull(list.find("a")); assertNull(list.find("a.one "));
    assertEquals(3, list.number("b.three", 9)); assertEquals(9, list.number("missing", 9));
    assertSame(list.get(0), SettingList.find(List.copyOf(list), "b.two"));
    assertNull(SettingList.find(List.copyOf(list), "missing"));
  }
  @Test void prefixesMatchOnlyRealIds() {
    assertTrue(list.hasPrefix("a.")); assertTrue(list.hasPrefix("b.t")); assertTrue(list.hasPrefix("b.two"));
    assertFalse(list.hasPrefix("b.two.")); assertFalse(list.hasPrefix("aa")); assertFalse(list.hasPrefix("c"));
  }
  @Test void removingABackendAlsoReleasesItsIds() {
    list.removeBackend("b");
    assertEquals(1, list.size()); assertNull(list.find("b.two")); assertFalse(list.hasPrefix("b."));
    list.append(setting("b.two", "b", 7));
    assertEquals(7, list.number("b.two", 0));
  }
  @Test void duplicatesFailAndCallersCannotEditTheSharedList() {
    assertThrows(IllegalArgumentException.class, () -> list.append(setting("a.one", "z", 0)));
    assertEquals(3, list.size());
    assertThrows(UnsupportedOperationException.class, () -> list.remove(0));
    assertThrows(UnsupportedOperationException.class, () -> list.add(setting("new", "z", 0)));
    assertThrows(UnsupportedOperationException.class, () -> list.removeIf(s -> true));
    assertThrows(UnsupportedOperationException.class, () -> list.sort(java.util.Comparator.comparing(s -> s.id)));
    assertThrows(UnsupportedOperationException.class, () -> { var i = list.iterator(); i.next(); i.remove(); });
  }
}
