package dev.hodos.adapter.profile.text;

import com.google.re2j.Matcher;
import com.google.re2j.Pattern;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class Groups {

  private Groups() {}

  public static Optional<Map<String, String>> of(Optional<String> pattern, String text) {
    if (pattern.isEmpty()) {
      return Optional.of(Map.of());
    }
    Pattern compiled = Pattern.compile(pattern.get());
    Matcher matcher = compiled.matcher(text);
    if (!matcher.find()) {
      return Optional.empty();
    }
    Map<String, String> groups = new HashMap<>();
    for (String group : compiled.namedGroups().keySet()) {
      String value = matcher.group(group);
      if (value != null) {
        groups.put(group, value);
      }
    }
    return Optional.of(groups);
  }
}
