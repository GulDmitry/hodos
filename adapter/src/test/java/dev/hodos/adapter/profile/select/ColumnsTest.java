package dev.hodos.adapter.profile.select;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.profile.Column;
import java.util.List;
import org.junit.jupiter.api.Test;

class ColumnsTest {

  @Test
  void columnNamedByItsHeaderMatchesTheHeaderInLowerCase() {
    assertThat(
            Columns.index(List.of(new Column.Header("Definition")), List.of("term", "definition")))
        .contains(1);
  }
}
