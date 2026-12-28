package dev.hodos.adapter.i18n;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Properties;
import java.util.SortedMap;
import java.util.TreeMap;

final class PropertiesKeys {

  private PropertiesKeys() {}

  static SortedMap<String, Integer> lines(String file, String text) {
    var properties = new Properties();
    try {
      properties.load(new StringReader(text));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
    List<String> lines = text.lines().map(String::strip).toList();
    SortedMap<String, Integer> keys = new TreeMap<>();
    properties.stringPropertyNames().forEach(key -> keys.put(key, line(lines, key)));
    return keys;
  }

  private static int line(List<String> lines, String key) {
    for (int index = 0; index < lines.size(); index++) {
      String line = lines.get(index);
      if (line.startsWith(key)
          && (line.length() == key.length() || "=: \t".indexOf(line.charAt(key.length())) >= 0)) {
        return index + 1;
      }
    }
    return 1;
  }
}
