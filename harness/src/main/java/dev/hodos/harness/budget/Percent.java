package dev.hodos.harness.budget;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

// A percentage printed as the installed script printed it: an integer as one, a fraction with its
// shortest digits, and in general form with six significant digits and no trailing zero.
record Percent(double value, boolean integral) implements Comparable<Percent> {

  private static final MathContext GENERAL = new MathContext(6, RoundingMode.HALF_EVEN);

  static Percent integer(long value) {
    return new Percent(value, true);
  }

  static Percent real(double value) {
    return new Percent(value, false);
  }

  Percent plus(Percent other) {
    return new Percent(value + other.value, integral && other.integral);
  }

  Percent minus(Percent other) {
    return new Percent(value - other.value, integral && other.integral);
  }

  String text() {
    return integral ? Long.toString((long) value) : Double.toString(value);
  }

  String general() {
    if (value == 0) {
      return "0";
    }
    return new BigDecimal(value).round(GENERAL).stripTrailingZeros().toPlainString();
  }

  @Override
  public int compareTo(Percent other) {
    return Double.compare(value, other.value);
  }
}
