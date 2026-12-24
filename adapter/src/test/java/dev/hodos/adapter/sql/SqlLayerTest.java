package dev.hodos.adapter.sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class SqlLayerTest {

  @Test
  void migrationsAppliedInVersionOrderGiveEachColumnItsTypeFamilyNullabilityAndLine() {
    SqlLayer layer =
        new SqlLayer(
            new TreeMap<>(
                Map.of(
                    "db/V10__notes.sql",
                    """
                    ALTER TABLE orders ALTER COLUMN note DROP NOT NULL;
                    ALTER TABLE orders RENAME COLUMN placed TO placed_at;
                    """,
                    "db/V2__notes.sql",
                    """
                    ALTER TABLE orders
                      ADD COLUMN note VARCHAR(200) NOT NULL;
                    ALTER TABLE orders DROP COLUMN legacy;
                    ALTER TABLE orders ALTER COLUMN total TYPE TEXT;
                    """,
                    "db/V1__orders.sql",
                    """
                    CREATE TABLE "Orders" (
                      id BIGINT,
                      total NUMERIC(10, 2),
                      legacy INT,
                      placed TIMESTAMP NOT NULL,
                      CONSTRAINT pk PRIMARY KEY (id)
                    );
                    CREATE TABLE lines (sku TEXT);
                    DROP TABLE lines;
                    """)));

    Graph facts = layer.facts();

    assertThat(facts.diagnostics()).isEmpty();
    assertThat(facts.nodes())
        .extracting(Node::id, Node::kind, Node::span, Node::fields)
        .containsExactly(
            tuple(
                new CanonicalId("#field:schema:orders.id"),
                NodeKind.FIELD,
                new Span("db/V1__orders.sql", 2, 2),
                Map.of("type", "integer", "nullable", "false")),
            tuple(
                new CanonicalId("#field:schema:orders.note"),
                NodeKind.FIELD,
                new Span("db/V2__notes.sql", 2, 2),
                Map.of("type", "text", "nullable", "true")),
            tuple(
                new CanonicalId("#field:schema:orders.placed_at"),
                NodeKind.FIELD,
                new Span("db/V1__orders.sql", 5, 5),
                Map.of("type", "temporal", "nullable", "false")),
            tuple(
                new CanonicalId("#field:schema:orders.total"),
                NodeKind.FIELD,
                new Span("db/V1__orders.sql", 3, 3),
                Map.of("type", "text", "nullable", "true")));
  }

  @Test
  void columnOfHeldTableNamesFieldAndWordOfAnotherTableNamesNone() {
    SqlLayer layer =
        new SqlLayer(new TreeMap<>(Map.of("db/V1__orders.sql", "CREATE TABLE orders (id INT);")));

    assertThat(layer.named("Orders.memo")).contains(new CanonicalId("#field:schema:orders.memo"));
    assertThat(layer.named("hodos.yml")).isEmpty();
    assertThat(layer.named("orders")).isEmpty();
  }

  @Test
  void migrationThatDoesNotParseGivesParseDiagnosticNamingTheFileAndLine() {
    SqlLayer layer =
        new SqlLayer(
            new TreeMap<>(
                Map.of(
                    "db/V1__orders.sql",
                    "CREATE TABLE orders (id INT);\nCREATE TABLE a (x int,);")));

    assertThat(layer.facts().diagnostics())
        .extracting(Diagnostic::code, diagnostic -> diagnostic.spans().getFirst())
        .containsExactly(tuple("parse-error", new Span("db/V1__orders.sql", 2, 2)));
  }

  @Test
  void minorVersionIsAppliedAfterItsMajor() {
    SqlLayer layer =
        new SqlLayer(
            new TreeMap<>(
                Map.of(
                    "db/V1.1__notes.sql",
                    "ALTER TABLE orders ADD COLUMN note TEXT;",
                    "db/V1__orders.sql",
                    "CREATE TABLE orders (id INT);")));

    assertThat(layer.facts().nodes())
        .extracting(Node::id)
        .containsExactly(
            new CanonicalId("#field:schema:orders.id"),
            new CanonicalId("#field:schema:orders.note"));
  }

  @Test
  void enumColumnIsTextHoldingItsValuesAndNumberIsDecimal() {
    SqlLayer layer =
        new SqlLayer(
            new TreeMap<>(
                Map.of(
                    "db/V1__orders.sql",
                    """
                    CREATE TYPE refund_state AS ENUM ('asked', 'paid');
                    CREATE TABLE orders (
                      status ENUM('open', 'paid') NOT NULL,
                      refund refund_state,
                      kind VARCHAR(8) CHECK (kind IN ('shop', 'phone')),
                      total NUMBER(10, 2)
                    );
                    """)));

    assertThat(layer.facts().nodes())
        .extracting(Node::id, Node::fields)
        .containsExactly(
            tuple(
                new CanonicalId("#field:schema:orders.kind"),
                Map.of("type", "text", "nullable", "true", "values", "shop\nphone")),
            tuple(
                new CanonicalId("#field:schema:orders.refund"),
                Map.of("type", "text", "nullable", "true", "values", "asked\npaid")),
            tuple(
                new CanonicalId("#field:schema:orders.status"),
                Map.of("type", "text", "nullable", "false", "values", "open\npaid")),
            tuple(
                new CanonicalId("#field:schema:orders.total"),
                Map.of("type", "decimal", "nullable", "true")));
  }

  @Test
  void noMigrationGivesNoKind() {
    assertThat(new SqlLayer(new TreeMap<>()).kinds()).isEmpty();
  }
}
