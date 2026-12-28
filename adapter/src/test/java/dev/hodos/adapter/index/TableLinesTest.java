package dev.hodos.adapter.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TableLinesTest {

  @Test
  void whenOneKeyAndOneValueHoldEscapedCharactersThenTheLineReadsBackAsTheRow() {
    TableLines.Row row = new TableLines.Row("\\a\tb\nc\rd", "\\");

    assertThat(TableLines.row(TableLines.line(row))).isEqualTo(row);
  }
}
