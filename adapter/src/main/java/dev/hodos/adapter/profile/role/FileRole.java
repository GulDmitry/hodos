package dev.hodos.adapter.profile.role;

import java.util.Collections;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

public record FileRole(String id, SortedMap<String, String> attributes) {

  public FileRole {
    attributes = Collections.unmodifiableSortedMap(new TreeMap<>(attributes));
  }

  FileRole(String id, Map<String, String> attributes) {
    this(id, new TreeMap<>(attributes));
  }
}
