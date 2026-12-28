package dev.hodos.check;

/** Whether a code point of a text is one its reader cannot see, judged by its neighbours. */
final class Invisible {

  private static final int NON_JOINER = 0x200C;
  private static final int JOINER = 0x200D;
  private static final int BYTE_ORDER_MARK = 0xFEFF;
  private final int[][] always = {
    {0x00AD, 0x00AD},
    {0x061C, 0x061C},
    {0x115F, 0x1160},
    {0x180E, 0x180E},
    {0x200B, 0x200B},
    {0x200E, 0x200F},
    {0x202A, 0x202E},
    {0x2060, 0x2064},
    {0x2066, 0x2069},
    {0x3164, 0x3164},
    {0xE0000, 0xE007F}
  };

  boolean at(int[] points, int index) {
    int point = points[index];
    for (int[] range : always) {
      if (point >= range[0] && point <= range[1]) {
        return true;
      }
    }
    return switch (point) {
      case BYTE_ORDER_MARK -> index > 0;
      case JOINER -> !emojiJoined(points, index) && !lettersJoined(points, index);
      case NON_JOINER -> !lettersJoined(points, index);
      default -> variationSelector(point) && stray(points, index);
    };
  }

  private static boolean emojiJoined(int[] points, int index) {
    int before = before(points, index);
    return before >= 0
        && index + 1 < points.length
        && Character.isEmoji(points[before])
        && Character.isEmoji(points[index + 1]);
  }

  private static boolean lettersJoined(int[] points, int index) {
    if (index == 0 || index + 1 >= points.length) {
      return false;
    }
    int left = points[index - 1];
    int right = points[index + 1];
    Character.UnicodeScript script = Character.UnicodeScript.of(left);
    return Character.isLetter(left)
        && Character.isLetter(right)
        && script == Character.UnicodeScript.of(right)
        && script != Character.UnicodeScript.LATIN;
  }

  private static int before(int[] points, int index) {
    int at = index - 1;
    while (at >= 0 && variationSelector(points[at])) {
      at--;
    }
    return at;
  }

  private static boolean stray(int[] points, int index) {
    return index == 0
        || Character.isWhitespace(points[index - 1])
        || variationSelector(points[index - 1]);
  }

  private static boolean variationSelector(int point) {
    return (point >= 0xFE00 && point <= 0xFE0F) || (point >= 0xE0100 && point <= 0xE01EF);
  }
}
