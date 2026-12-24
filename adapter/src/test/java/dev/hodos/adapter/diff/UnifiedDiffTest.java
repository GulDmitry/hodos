package dev.hodos.adapter.diff;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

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
}
