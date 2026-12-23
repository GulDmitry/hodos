package dev.hodos.adapter.profile.select;

import dev.hodos.core.profile.Column;
import java.util.List;
import java.util.Optional;

final class Columns {

  private Columns() {}

  static Optional<Integer> index(List<Column> columns, List<String> headers) {
    return columns.stream()
        .map(column ->
            switch (column) {
              case Column.Header header ->
                  Optional.of(headers.indexOf(header.text())).filter(at -> at >= 0);
              case Column.Position position ->
                  Optional.of(position.number() - 1).filter(at -> at < headers.size());
              case null -> Optional.<Integer>empty();
            })
        .flatMap(Optional::stream)
        .findFirst();
  }
}
