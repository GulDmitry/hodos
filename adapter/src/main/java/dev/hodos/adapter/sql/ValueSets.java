package dev.hodos.adapter.sql;

import dev.hodos.core.layer.FieldFact;
import dev.hodos.core.layer.TypeFamily;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.statement.create.table.ColumnDefinition;
import net.sf.jsqlparser.statement.create.type.CreateType;
import net.sf.jsqlparser.statement.create.type.EnumTypeDefinition;

final class ValueSets {

  private static final String ENUM = "ENUM";
  private static final Pattern CHECK_IN =
      Pattern.compile("\\(\\s*[\"`]?(\\w+)[\"`]?\\s+IN\\s*\\(([^)]*)\\)", Pattern.CASE_INSENSITIVE);

  private final Map<String, List<String>> types = new HashMap<>();

  void declare(CreateType type) {
    if (type.getDefinition() instanceof EnumTypeDefinition labels) {
      types.put(
          type.getName().toLowerCase(Locale.ROOT),
          labels.getLabels().stream().map(StringValue::getValue).toList());
    }
  }

  FieldFact typed(FieldFact fact, ColumnDefinition column) {
    List<String> values = of(column, fact.column());
    return new FieldFact(
        fact.layer(),
        fact.table(),
        fact.column(),
        SqlTypes.family(column)
            .or(() -> values.isEmpty() ? Optional.empty() : Optional.of(TypeFamily.TEXT)),
        fact.nullable(),
        fact.span(),
        values);
  }

  private List<String> of(ColumnDefinition column, String name) {
    if (column.getColDataType() == null) {
      return List.of();
    }
    String word = column.getColDataType().getDataType().trim().split("[\\s(]", 2)[0];
    List<String> arguments =
        Optional.ofNullable(column.getColDataType().getArgumentsStringList()).orElse(List.of());
    if (ENUM.equalsIgnoreCase(word)) {
      return arguments.stream().map(ValueSets::unquoted).toList();
    }
    return Optional.ofNullable(types.get(word.toLowerCase(Locale.ROOT)))
        .orElseGet(() -> checked(column, name));
  }

  private static List<String> checked(ColumnDefinition column, String name) {
    String specs = String.join(" ", Optional.ofNullable(column.getColumnSpecs()).orElse(List.of()));
    return CHECK_IN
        .matcher(specs)
        .results()
        .filter(check -> check.group(1).equalsIgnoreCase(name))
        .findFirst()
        .map(check -> Arrays.stream(check.group(2).split(",")).map(ValueSets::unquoted).toList())
        .orElseGet(List::of);
  }

  private static String unquoted(String value) {
    return value.trim().replaceAll("^'|'$", "");
  }
}
