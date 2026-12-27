package dev.hodos.core.index;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StoreFoldersTest {

  @Test
  void fileInsideTheStoreOfTheLayerBelongsToThatStore() {
    assertThat(StoreFolders.of("business/orders/cap/spec.md")).hasValue("business/orders");
    assertThat(StoreFolders.of("infrastructure/db/x")).hasValue("infrastructure/db");
  }

  @ParameterizedTest
  @ValueSource(strings = {"business/orders", "other/orders/x", "business"})
  void fileDirectlyInTheLayerOrOutsideEveryLayerBelongsToNoStore(String file) {
    assertThat(StoreFolders.of(file)).isEmpty();
  }

  @Test
  void capabilityFolderNamesTheStoreHoldingIt() {
    assertThat(StoreFolders.holding("business/orders/cap")).hasValue("orders");
    assertThat(StoreFolders.holding("infrastructure/db/cap")).hasValue("db");
    assertThat(StoreFolders.holding("repo/business/orders/cap")).hasValue("orders");
  }

  @ParameterizedTest
  @ValueSource(strings = {"cap", "orders/cap", "other/orders/cap"})
  void folderWithoutTheLayerTwoLevelsUpIsHeldByNoStore(String folder) {
    assertThat(StoreFolders.holding(folder)).isEmpty();
  }
}
