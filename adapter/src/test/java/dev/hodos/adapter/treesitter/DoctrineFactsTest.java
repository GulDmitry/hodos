package dev.hodos.adapter.treesitter;

import static org.assertj.core.api.Assertions.assertThat;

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
  void constantGroupWithOnePrefixIsAValueSet() {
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
  void constantGroupNamedLikeAPersistedFieldIsTheValuesOfThatField() {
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
}
