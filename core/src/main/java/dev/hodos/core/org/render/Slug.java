package dev.hodos.core.org.render;

import java.util.Locale;

final class Slug {

  private Slug() {}

  static String of(String name) {
    String slug =
        name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    return slug.isEmpty() ? "general" : slug;
  }
}
