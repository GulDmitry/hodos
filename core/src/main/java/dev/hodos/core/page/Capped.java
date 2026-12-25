package dev.hodos.core.page;

public final class Capped {

  private static final String NEXT = "\ncontinuation: ";

  private final int cap;

  public Capped(int cap) {
    this.cap = cap;
  }

  public String part(String answer, Continuation asked) {
    int offset = asked.offset();
    String rest = answer.substring(Math.min(offset, answer.length()));
    if (Tokens.of(rest) <= cap) {
      return rest;
    }
    int room = Math.max(1, Tokens.chars(cap) - line(asked.at(answer.length()).id()).length());
    int limit = offset + room;
    int border = answer.lastIndexOf('\n', limit - 1) + 1;
    int cut = border > offset ? border : limit;
    int end = Character.isHighSurrogate(answer.charAt(cut - 1)) ? cut - 1 : cut;
    return answer.substring(offset, end) + line(asked.at(end).id());
  }

  public static boolean cut(String part) {
    int next = part.lastIndexOf(NEXT);
    return next >= 0 && part.endsWith("\n") && next == part.lastIndexOf('\n', part.length() - 2);
  }

  private static String line(String id) {
    return NEXT + id + "\n";
  }
}
