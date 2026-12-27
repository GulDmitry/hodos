package dev.hodos.adapter.java;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeclaredTypesTest {

  @Test
  void theStoredTypesOfAnUnchangedFileAreServed() {
    FakeCache cache = new FakeCache();
    new DeclaredTypes(cache, "tool").of("A.java", "class A {}");
    cache.write(cache.keys().getFirst(), "Stored\t3\t4\n");

    assertThat(new DeclaredTypes(cache, "tool").of("A.java", "class A {}"))
        .containsExactly(new DeclaredType("Stored", 3, 4));
  }

  @Test
  void theTypesOfAnUnchangedFileAreServedAsParsedTheFirstTime() {
    FakeCache cache = new FakeCache();
    new DeclaredTypes(cache, "tool").of("A.java", "class A {}");

    assertThat(new DeclaredTypes(cache, "tool").of("A.java", "class A {}"))
        .containsExactly(new DeclaredType("A", 1, 1));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "tool  | A.java | class B {} | B",
        "tool  | B.java | class A {} | A",
        "other | A.java | class A {} | A"
      })
  void aChangedToolKeyPathOrTextIsParsedAgain(
      String toolKey, String path, String text, String declared) {
    FakeCache cache = new FakeCache();
    new DeclaredTypes(cache, "tool").of("A.java", "class A {}");
    cache.write(cache.keys().getFirst(), "Stored\t3\t4\n");

    assertThat(new DeclaredTypes(cache, toolKey).of(path, text))
        .containsExactly(new DeclaredType(declared, 1, 1));
  }

  @Test
  void aStoredPayloadThatIsNoTypeListIsParsedAgain() {
    FakeCache cache = new FakeCache();
    new DeclaredTypes(cache, "tool").of("A.java", "class A {}");
    cache.write(cache.keys().getFirst(), "no type list\n");

    assertThat(new DeclaredTypes(cache, "tool").of("A.java", "class A {}"))
        .containsExactly(new DeclaredType("A", 1, 1));
  }

  @Test
  void aFileIsReadAsItsTypesInDeclaredOrderEachWithItsLines() {
    DeclaredTypes types = new DeclaredTypes(new FakeCache(), "tool");

    assertThat(types.of("A.java", "class Outer {\n  record Inner() {}\n}\nenum Last { ONE }\n"))
        .containsExactly(
            new DeclaredType("Outer", 1, 3),
            new DeclaredType("Inner", 2, 2),
            new DeclaredType("Last", 4, 4));
  }
}
