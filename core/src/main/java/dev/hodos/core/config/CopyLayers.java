package dev.hodos.core.config;

import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

public record CopyLayers(
    List<String> catalogs,
    List<String> routes,
    List<String> locales,
    SortedMap<String, String> concepts) {

  public CopyLayers {
    catalogs = List.copyOf(catalogs);
    routes = List.copyOf(routes);
    locales = List.copyOf(locales);
    concepts = Collections.unmodifiableSortedMap(new TreeMap<>(concepts));
  }
}
