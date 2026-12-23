package dev.hodos.adapter.profile.hook;

import dev.hodos.core.profile.ProfileException;
import java.util.List;
import java.util.ServiceLoader;
import java.util.stream.Collectors;

public final class InstalledHooks {

  private final List<Hook> installed =
      ServiceLoader.load(Hook.class).stream().map(ServiceLoader.Provider::get).toList();

  public List<Hook> named(String source, List<String> names) {
    return names.stream().map(name -> named(source, name)).toList();
  }

  private Hook named(String source, String name) {
    return installed.stream()
        .filter(hook -> hook.name().equals(name))
        .findFirst()
        .orElseThrow(() ->
            new ProfileException(
                source
                    + ": hook `"
                    + name
                    + "` is not installed; installed: "
                    + installed.stream()
                        .map(Hook::name)
                        .sorted()
                        .collect(Collectors.joining(", "))));
  }
}
