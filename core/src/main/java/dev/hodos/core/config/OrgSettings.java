package dev.hodos.core.config;

import dev.hodos.core.org.Context;
import dev.hodos.core.org.Mount;
import java.util.List;
import java.util.Optional;

/** The organization tree's keys; none by default, so a tree without them reads no mount. */
public record OrgSettings(
    Optional<String> model,
    List<Mount> mounts,
    List<Context> contexts,
    Optional<String> out,
    List<String> ignore) {

  public OrgSettings {
    mounts = List.copyOf(mounts);
    contexts = List.copyOf(contexts);
    ignore = List.copyOf(ignore);
  }

  public static OrgSettings none() {
    return new OrgSettings(Optional.empty(), List.of(), List.of(), Optional.empty(), List.of());
  }
}
