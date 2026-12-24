package dev.hodos.core.config;

import java.util.List;

public record CopyLayers(List<String> catalogs, List<String> routes, List<String> locales) {

  public CopyLayers {
    catalogs = List.copyOf(catalogs);
    routes = List.copyOf(routes);
    locales = List.copyOf(locales);
  }
}
