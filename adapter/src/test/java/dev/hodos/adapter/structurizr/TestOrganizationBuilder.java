package dev.hodos.adapter.structurizr;

import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.org.Mount;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

final class TestOrganizationBuilder {

  private final Path root;
  private Optional<String> model = Optional.empty();
  private List<Mount> mounted = List.of();

  TestOrganizationBuilder(Path root) {
    this.root = root;
  }

  TestOrganizationBuilder model(String file) {
    model = Optional.of(file);
    return this;
  }

  TestOrganizationBuilder mounting(String module) {
    mounted =
        List.of(new Mount("api", "api", Optional.of(module), Optional.empty(), Optional.empty()));
    return this;
  }

  OrganizationLayer build() {
    return OrganizationLayer.of(
        root, new OrgSettings(model, List.of(), List.of(), Optional.empty(), List.of()), mounted);
  }
}
