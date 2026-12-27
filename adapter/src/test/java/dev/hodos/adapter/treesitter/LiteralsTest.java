package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class LiteralsTest {

  @Test
  void constantNameThatStartsAndEndsWithOneLetterIsNoQuotedText() {
    assertThat(Literals.text("NAME_N", Map.of("NAME_N", "orders"))).contains("orders");
  }
}
