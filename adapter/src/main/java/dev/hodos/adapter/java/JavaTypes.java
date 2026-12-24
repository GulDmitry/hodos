package dev.hodos.adapter.java;

import com.github.javaparser.ast.type.Type;
import dev.hodos.core.layer.TypeFamily;
import java.util.Arrays;
import java.util.Optional;

enum JavaTypes {
  TEXT(TypeFamily.TEXT, "String char Character"),
  INTEGER(TypeFamily.INTEGER, "int Integer long Long short Short byte Byte BigInteger"),
  DECIMAL(TypeFamily.DECIMAL, "BigDecimal double Double float Float"),
  BOOLEAN(TypeFamily.BOOLEAN, "boolean Boolean"),
  TEMPORAL(
      TypeFamily.TEMPORAL,
      "LocalDate LocalDateTime LocalTime Instant OffsetDateTime OffsetTime ZonedDateTime Date"
          + " Timestamp Calendar"),
  BINARY(TypeFamily.BINARY, "byte[] Byte[]"),
  UUID(TypeFamily.UUID, "UUID");

  private final TypeFamily family;
  private final String names;

  JavaTypes(TypeFamily family, String names) {
    this.family = family;
    this.names = " " + names + " ";
  }

  static Optional<TypeFamily> family(Type type) {
    String name = type.asString().replaceAll("<.*", "");
    String simple = name.substring(name.lastIndexOf('.') + 1);
    return Arrays.stream(values())
        .filter(each -> each.names.contains(" " + simple + " "))
        .map(each -> each.family)
        .findFirst();
  }
}
