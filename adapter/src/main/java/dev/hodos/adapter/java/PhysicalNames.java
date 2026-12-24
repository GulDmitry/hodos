package dev.hodos.adapter.java;

import java.util.Locale;

final class PhysicalNames {

  private PhysicalNames() {}

  static String of(String logical) {
    if (quoted(logical)) {
      return logical.substring(1, logical.length() - 1);
    }
    String name = logical.replace('.', '_');
    StringBuilder physical = new StringBuilder();
    for (int at = 0; at < name.length(); at++) {
      if (at > 0 && at < name.length() - 1 && boundary(name, at)) {
        physical.append('_');
      }
      physical.append(name.charAt(at));
    }
    return physical.toString().toLowerCase(Locale.ROOT);
  }

  private static boolean quoted(String name) {
    return name.length() > 1
        && (name.charAt(0) == '"' || name.charAt(0) == '`')
        && name.charAt(name.length() - 1) == name.charAt(0);
  }

  private static boolean boundary(String name, int at) {
    return lowerOrDigit(name.charAt(at - 1))
        && Character.isUpperCase(name.charAt(at))
        && lowerOrDigit(name.charAt(at + 1));
  }

  private static boolean lowerOrDigit(char letter) {
    return Character.isLowerCase(letter) || Character.isDigit(letter);
  }
}
