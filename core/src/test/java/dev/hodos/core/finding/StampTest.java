package dev.hodos.core.finding;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StampTest {

  @Test
  void stampsOfOneLinkAtTwoFingerprintsAreTheSameLinkAndOtherLinksAreNot() {
    Stamp reviewed = new Stamp("a", "realizes", "b", "f1");

    assertThat(reviewed.sameLink(new Stamp("a", "realizes", "b", "f2"))).isTrue();
    assertThat(reviewed.sameLink(new Stamp("x", "realizes", "b", "f1"))).isFalse();
    assertThat(reviewed.sameLink(new Stamp("a", "governs", "b", "f1"))).isFalse();
    assertThat(reviewed.sameLink(new Stamp("a", "realizes", "y", "f1"))).isFalse();
  }

  @Test
  void linkIsWrittenWithItsTwoEndsQuotedAroundItsKind() {
    assertThat(new Stamp("a", "realizes", "b", "f1").link()).isEqualTo("`a` realizes `b`");
  }

  @Test
  void stampsAreOrderedByFromThenKindThenToThenFingerprint() {
    Stamp base = new Stamp("b", "k", "c", "f");

    assertThat(base.compareTo(new Stamp("a", "z", "z", "z"))).isPositive();
    assertThat(base.compareTo(new Stamp("b", "j", "z", "z"))).isPositive();
    assertThat(base.compareTo(new Stamp("b", "k", "b", "z"))).isPositive();
    assertThat(base.compareTo(new Stamp("b", "k", "c", "e"))).isPositive();
    assertThat(base.compareTo(new Stamp("b", "k", "c", "f"))).isZero();
  }
}
