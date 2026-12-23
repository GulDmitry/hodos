package dev.hodos.adapter.markdown;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** The anchor a code host gives each heading of one page, a repeated heading numbered from 1. */
final class HeadingSlugs {

  private static final Pattern DROPPED = Pattern.compile("[^\\p{L}\\p{M}\\p{N} _-]");

  private final Map<String, Integer> seen = new HashMap<>();

  String next(String heading) {
    String slug =
        DROPPED.matcher(heading.toLowerCase(Locale.ROOT)).replaceAll("").replace(' ', '-');
    String anchor = slug;
    while (seen.containsKey(anchor)) {
      anchor = slug + "-" + seen.merge(slug, 1, Integer::sum);
    }
    seen.put(anchor, 0);
    return anchor;
  }
}
