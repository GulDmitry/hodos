package dev.hodos.adapter.sql;

import dev.hodos.core.layer.TypeFamily;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import net.sf.jsqlparser.statement.create.table.ColumnDefinition;

enum SqlTypes {
  TEXT(
      TypeFamily.TEXT,
      "CHAR CHARACTER VARCHAR VARCHAR2 NCHAR NVARCHAR NVARCHAR2 TEXT TINYTEXT MEDIUMTEXT LONGTEXT"
          + " CLOB NCLOB CITEXT ENUM"),
  INTEGER(
      TypeFamily.INTEGER,
      "INT INTEGER INT2 INT4 INT8 SMALLINT TINYINT MEDIUMINT BIGINT SERIAL SMALLSERIAL BIGSERIAL"),
  DECIMAL(TypeFamily.DECIMAL, "DECIMAL NUMERIC NUMBER REAL FLOAT FLOAT4 FLOAT8 DOUBLE MONEY"),
  BOOLEAN(TypeFamily.BOOLEAN, "BOOLEAN BOOL"),
  TEMPORAL(TypeFamily.TEMPORAL, "DATE TIME TIMESTAMP TIMESTAMPTZ DATETIME DATETIME2"),
  BINARY(TypeFamily.BINARY, "BINARY VARBINARY BLOB TINYBLOB MEDIUMBLOB LONGBLOB BYTEA"),
  UUID(TypeFamily.UUID, "UUID UNIQUEIDENTIFIER");

  private final TypeFamily family;
  private final String names;

  SqlTypes(TypeFamily family, String names) {
    this.family = family;
    this.names = " " + names + " ";
  }

  static Optional<TypeFamily> family(ColumnDefinition column) {
    if (column.getColDataType() == null) {
      return Optional.empty();
    }
    String word =
        column.getColDataType().getDataType().trim().split("[\\s(]", 2)[0].toUpperCase(Locale.ROOT);
    return Arrays.stream(values())
        .filter(type -> type.names.contains(" " + word + " "))
        .map(type -> type.family)
        .findFirst();
  }
}
