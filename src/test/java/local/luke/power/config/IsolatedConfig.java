package local.luke.power.config;

import java.lang.reflect.Field;
import java.util.*;
import local.luke.power.storage.PowerConfig;
import org.junit.jupiter.api.extension.*;

/** Lets a test configure its own settings file, then puts back the shared state it replaced. */
public final class IsolatedConfig implements BeforeEachCallback, AfterEachCallback {
  private final Map<Field, Object> saved = new LinkedHashMap<>();

  @Override public void beforeEach(ExtensionContext context) throws Exception {
    PowerConfig.flushPending();
    for (String name : List.of("file", "recoveryDefaults", "problem")) save(PowerConfig.class, name);
    for (String name : List.of("current", "setupComplete")) save(DefaultBases.class, name);
    saved.keySet().iterator().next().set(null, null);
  }

  @Override public void afterEach(ExtensionContext context) throws Exception {
    try { PowerConfig.flushPending(); }
    finally {
      for (var entry : saved.entrySet()) entry.getKey().set(null, entry.getValue());
      saved.clear();
    }
  }

  private void save(Class<?> type, String name) throws Exception {
    Field field = type.getDeclaredField(name); field.setAccessible(true);
    saved.put(field, field.get(null));
  }
}
