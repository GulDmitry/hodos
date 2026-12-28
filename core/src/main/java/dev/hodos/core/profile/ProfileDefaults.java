package dev.hodos.core.profile;

import dev.hodos.core.config.Exemption;
import dev.hodos.core.config.Wording;
import java.util.List;

public record ProfileDefaults(List<String> roots, List<Exemption> exempt, Wording wording) {

  public ProfileDefaults {
    roots = List.copyOf(roots);
    exempt = List.copyOf(exempt);
  }
}
