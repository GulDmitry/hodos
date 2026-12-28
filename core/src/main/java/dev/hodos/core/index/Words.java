package dev.hodos.core.index;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class Words {

  private static final Pattern BORDER = Pattern.compile("[^\\p{L}\\p{N}]+");

  private Words() {}

  public static List<String> of(String text) {
    return Arrays.stream(
            BORDER.split(Normalizer.normalize(text, Normalizer.Form.NFC).toLowerCase(Locale.ROOT)))
        .filter(word -> !word.isEmpty())
        .toList();
  }
}
