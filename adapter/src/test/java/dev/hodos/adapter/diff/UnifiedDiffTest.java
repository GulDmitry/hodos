package dev.hodos.adapter.diff;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UnifiedDiffTest {

  @Test
  void diffNamesEachFileItChangesOnce() {
    assertThat(
            new UnifiedDiff(
                    """
                    diff --git a/src/Cart.java b/src/Cart.java
                    --- a/src/Cart.java
                    +++ b/src/Cart.java
                    @@ -1 +1 @@
                    -class Cart {}
                    +class Cart { }
                    diff --git a/src/Order.java b/src/Order.java
                    new file mode 100644
                    --- /dev/null
                    +++ b/src/Order.java
                    @@ -0,0 +1 @@
                    +class Order {}
                    """)
                .paths())
        .containsExactly("src/Cart.java", "src/Order.java");
  }

  @Test
  void textThatIsNoDiffNamesNoFile() {
    assertThat(new UnifiedDiff("make the cart forget its orders").paths()).isEmpty();
  }

  @Test
  void textThatIsNoDiffAppliesNothing(@TempDir Path folder) throws IOException {
    boolean applied = new UnifiedDiff("make the cart forget its orders").applyTo(folder);

    assertThat(applied).isFalse();
  }

  @Test
  void diffAddingOneFileAppliesAndWritesIt(@TempDir Path folder) throws IOException {
    boolean applied =
        new UnifiedDiff(
                """
                diff --git a/Cart.java b/Cart.java
                new file mode 100644
                --- /dev/null
                +++ b/Cart.java
                @@ -0,0 +1 @@
                +class Cart {}
                """)
            .applyTo(folder);

    assertThat(applied).isTrue();
    assertThat(folder.resolve("Cart.java")).hasContent("class Cart {}");
  }
}
