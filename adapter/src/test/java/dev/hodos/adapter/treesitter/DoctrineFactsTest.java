package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.layer.FieldFact;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class DoctrineFactsTest {

  @Test
  void attributeEntityAndDocumentAreEntitiesOfTwoStores() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.php",
                    """
                    <?php
                    #[ORM\\Entity]
                    class Order {
                        #[ORM\\Column(name: 'order_no', nullable: false)]
                        private string $number;
                    }
                    #[ODM\\Document(collection: 'notes')]
                    class Note {}
                    """)));

    assertThat(facts.facts().nodes())
        .filteredOn(node -> node.id().value().startsWith("#entity"))
        .extracting(node -> node.id().value(), node -> node.fields().get("store"))
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple("#entity:doctrine:Note", "odm"),
            org.assertj.core.groups.Tuple.tuple("#entity:doctrine:Order", "orm"));
    assertThat(facts.facts().nodes())
        .filteredOn(node -> node.id().value().startsWith("#field"))
        .singleElement()
        .satisfies(node -> {
          assertThat(node.id().value()).isEqualTo("#field:doctrine:order.order_no");
          assertThat(node.fields())
              .containsEntry("nullable", "false")
              .containsEntry("type", "text");
        });
  }

  @Test
  void twoClassesOfOneSimpleNameInTwoNamespacesAreTwoEntitiesWithTwoFields() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "a/Order.php",
                    """
                    <?php
                    namespace App\\Shop;
                    #[ORM\\Entity]
                    class Order {
                        private string $number;
                    }
                    """,
                    "b/Order.php",
                    """
                    <?php
                    namespace App\\Crm;
                    #[ORM\\Entity]
                    class Order {
                        private string $number;
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value())
        .containsExactlyInAnyOrder(
            "#entity:doctrine:App.Shop.Order",
            "#entity:doctrine:App.Crm.Order",
            "#field:doctrine:app.shop.order.number",
            "#field:doctrine:app.crm.order.number");
  }

  @Test
  void constantGroupWithOnePrefixIsValueSet() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.php",
                    """
                    <?php
                    class Order {
                        const STATUS_OPEN = 'open';
                        const STATUS_DONE = 'done';
                        const LIMIT = 'x';
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node -> assertThat(FieldFact.valuesOf(node)).containsExactly("open", "done"));
  }

  @Test
  void constantGroupNamedLikePersistedFieldIsTheValuesOfThatField() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.php",
                    """
                    <?php
                    #[ODM\\Document(collection: 'orders')]
                    class Order {
                        const STATUS_OPEN = 'open';
                        const STATUS_DONE = 'done';
                        #[ODM\\Field(type: 'string')]
                        protected $status;
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .filteredOn(node -> node.id().value().startsWith("#field"))
        .singleElement()
        .satisfies(node -> {
          assertThat(node.id().value()).isEqualTo("#field:doctrine:order.status");
          assertThat(FieldFact.valuesOf(node)).containsExactly("open", "done");
        });
  }

  @Test
  void embeddedDocumentFieldsAreFieldFacts() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Address.php",
                    """
                    <?php
                    #[ODM\\EmbeddedDocument]
                    class Address {
                        #[ODM\\Field(type: 'string')]
                        private string $street;
                    }
                    """,
                    "Note.php",
                    """
                    <?php
                    /**
                     * @ODM\\EmbeddedDocument
                     */
                    class Note {
                        /** @ODM\\Field(type="string") */
                        private string $text;
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .filteredOn(node -> node.id().value().startsWith("#field"))
        .extracting(node -> node.id().value())
        .containsExactly("#field:doctrine:address.street", "#field:doctrine:note.text");
  }

  @Test
  void docblockAnnotatedEntityAndDocumentAreEntitiesOfTwoStores() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.php",
                    """
                    <?php
                    /** @ORM\\Entity */
                    class Order {}
                    /** @ODM\\Document */
                    class Note {}
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value(), node -> node.fields().get("store"))
        .containsExactlyInAnyOrder(
            org.assertj.core.groups.Tuple.tuple("#entity:doctrine:Note", "odm"),
            org.assertj.core.groups.Tuple.tuple("#entity:doctrine:Order", "orm"));
    assertThat(facts.kinds()).containsExactlyInAnyOrder(NodeKind.ENTITY, NodeKind.FIELD);
  }

  @Test
  void classWithAttributeAndDocblockIsOneEntity() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.php",
                    """
                    <?php
                    /** @ORM\\Entity */
                    #[ORM\\Entity]
                    class Order {}
                    """)));

    assertThat(facts.facts().nodes()).hasSize(1);
  }

  @Test
  void namespacedEntityAndItsFieldsShowTheirSimpleNames() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.php",
                    """
                    <?php
                    namespace App\\Shop;
                    #[ORM\\Entity]
                    class Order {
                        private string $number;
                    }
                    """,
                    "Note.php",
                    """
                    <?php
                    #[ORM\\Entity]
                    class Note {
                        private string $text;
                    }
                    """)));

    assertThat(facts.facts().nodes())
        .extracting(node -> node.id().value(), node -> node.fields().get(FieldFact.DISPLAY))
        .containsExactlyInAnyOrder(
            org.assertj.core.groups.Tuple.tuple(
                "#entity:doctrine:App.Shop.Order", "doctrine:Order"),
            org.assertj.core.groups.Tuple.tuple(
                "#field:doctrine:app.shop.order.number", "doctrine:order.number"),
            org.assertj.core.groups.Tuple.tuple("#entity:doctrine:Note", null),
            org.assertj.core.groups.Tuple.tuple("#field:doctrine:note.text", null));
    assertThat(facts.named("note.text")).isPresent();
    assertThat(facts.named("other.text")).isEmpty();
  }

  @Test
  void singleConstantOfOnePrefixIsNoValueSet() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(
                Map.of(
                    "Order.php",
                    """
                    <?php
                    class Order {
                        const STATUS_OPEN = 'open';
                        const _FIRST = 'a';
                        const _SECOND = 'b';
                    }
                    """)));

    assertThat(facts.facts().nodes()).isEmpty();
    assertThat(facts.kinds()).isEmpty();
  }

  @Test
  void phpEnumIsValueSetOfItsCases() {
    DoctrineFacts facts =
        new DoctrineFacts(
            new TreeSitterQueries(),
            new TreeMap<>(Map.of("Status.php", "<?php\nenum Status { case Open; case Done; }\n")));

    assertThat(facts.facts().nodes())
        .singleElement()
        .satisfies(node -> assertThat(FieldFact.valuesOf(node)).containsExactly("Open", "Done"));
  }
}
