package dev.hodos.adapter.treesitter;

import dev.hodos.core.layer.TypeFamily;
import java.util.Arrays;
import java.util.Optional;

enum JavaType {
  STRING("String", TypeFamily.TEXT),
  CHAR("char", TypeFamily.TEXT),
  CHARACTER("Character", TypeFamily.TEXT),
  INT("int", TypeFamily.INTEGER),
  INTEGER("Integer", TypeFamily.INTEGER),
  LONG_PRIMITIVE("long", TypeFamily.INTEGER),
  LONG("Long", TypeFamily.INTEGER),
  SHORT_PRIMITIVE("short", TypeFamily.INTEGER),
  SHORT("Short", TypeFamily.INTEGER),
  BIG_INTEGER("BigInteger", TypeFamily.INTEGER),
  DOUBLE_PRIMITIVE("double", TypeFamily.DECIMAL),
  DOUBLE("Double", TypeFamily.DECIMAL),
  FLOAT_PRIMITIVE("float", TypeFamily.DECIMAL),
  FLOAT("Float", TypeFamily.DECIMAL),
  BIG_DECIMAL("BigDecimal", TypeFamily.DECIMAL),
  BOOLEAN_PRIMITIVE("boolean", TypeFamily.BOOLEAN),
  BOOLEAN("Boolean", TypeFamily.BOOLEAN),
  LOCAL_DATE("LocalDate", TypeFamily.TEMPORAL),
  LOCAL_DATE_TIME("LocalDateTime", TypeFamily.TEMPORAL),
  INSTANT("Instant", TypeFamily.TEMPORAL),
  DATE("Date", TypeFamily.TEMPORAL),
  ZONED_DATE_TIME("ZonedDateTime", TypeFamily.TEMPORAL),
  OFFSET_DATE_TIME("OffsetDateTime", TypeFamily.TEMPORAL),
  BYTES("byte[]", TypeFamily.BINARY),
  UUID("UUID", TypeFamily.UUID);

  private final String written;
  private final TypeFamily family;

  JavaType(String written, TypeFamily family) {
    this.written = written;
    this.family = family;
  }

  static Optional<TypeFamily> family(String type) {
    return Arrays.stream(values())
        .filter(each -> each.written.equals(type))
        .map(each -> each.family)
        .findFirst();
  }
}
