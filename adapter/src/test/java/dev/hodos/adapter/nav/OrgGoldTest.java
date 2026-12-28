package dev.hodos.adapter.nav;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.nav.CaseException;
import dev.hodos.core.nav.OrgRow;
import dev.hodos.core.nav.RowClass;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OrgGoldTest {

  @TempDir private Path root;

  @Test
  void goldRowIsReadAsItsIdClassAndFactNames() throws IOException {
    Path file = root.resolve("gold.tsv");
    Files.writeString(
        file, "id\tclass\tfacts\ns1#r1\tas-is\ta#route:x, a#route:y\n\ns2\tintent\t\n");

    assertThat(new OrgGold().read(file))
        .containsExactly(
            new OrgRow("s1#r1", RowClass.AS_IS, Set.of("a#route:x", "a#route:y")),
            new OrgRow("s2", RowClass.INTENT, Set.of()));
  }

  @Test
  void goldWithAnUnknownClassFailsNamingTheLine() throws IOException {
    Path file = root.resolve("gold.tsv");
    Files.writeString(file, "id\tclass\tfacts\ns1#r1\tmaybe\ta#route:x\n");

    assertThatThrownBy(() -> new OrgGold().read(file))
        .isInstanceOf(CaseException.class)
        .hasMessageContaining("line 2: `class` is none of as-is, to-be, intent");
  }

  @Test
  void goldRepeatingAnIdFailsNamingTheLine() throws IOException {
    Path file = root.resolve("gold.tsv");
    Files.writeString(file, "id\tclass\tfacts\ns1#r1\tas-is\ta\ns1#r1\tto-be\tb\n");

    assertThatThrownBy(() -> new OrgGold().read(file))
        .hasMessageContaining("line 3 repeats the id");
  }
}
