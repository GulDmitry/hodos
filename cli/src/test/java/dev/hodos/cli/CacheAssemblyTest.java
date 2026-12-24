package dev.hodos.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class CacheAssemblyTest {

  @TempDir private Path root;

  @ParameterizedTest(name = "{0} {1}")
  @MethodSource("dev.hodos.cli.TestCacheTreeBuilder#cacheTrees")
  void uncachedColdAndWarmRunsPrintTheSame(String source, String fixture)
      throws IOException, URISyntaxException {
    Path tree = new TestCacheTreeBuilder(root).tree(source, fixture);
    String uncached = TestCacheTreeBuilder.printed(tree, "--no-cache");

    String cold = TestCacheTreeBuilder.printed(tree);
    String warm = TestCacheTreeBuilder.printed(tree);

    assertThat(cold).isEqualTo(uncached);
    assertThat(warm).isEqualTo(uncached);
  }

  @Test
  void hodosOwnSpecsDocsAndBacklogReadTheSameWithAndWithoutTheCache() throws IOException {
    Path tree = new TestCacheTreeBuilder(root).ownPages();
    String uncached = TestCacheTreeBuilder.printed(tree, "--no-cache");

    String cold = TestCacheTreeBuilder.printed(tree);
    String warm = TestCacheTreeBuilder.printed(tree);

    assertThat(cold).isEqualTo(uncached);
    assertThat(warm).isEqualTo(uncached);
  }

  @Property
  void afterRandomEditToRandomFileTheCachedRunEqualsTheUncachedRun(
      @ForAll TestCacheTreeBuilder.Edit edit, @ForAll @IntRange(max = 30) int file)
      throws IOException {
    try (TestCacheTreeBuilder.Temporary folder = TestCacheTreeBuilder.temporary()) {
      TestCacheTreeBuilder builder = new TestCacheTreeBuilder(folder.root());
      Path tree = builder.editable();
      TestCacheTreeBuilder.printed(tree);
      builder.edited(edit, file);

      String cached = TestCacheTreeBuilder.printed(tree);

      assertThat(cached).isEqualTo(TestCacheTreeBuilder.printed(tree, "--no-cache"));
    }
  }

  @ParameterizedTest
  @EnumSource(TestCacheTreeBuilder.Damage.class)
  void warmCacheWithEveryEntryDamagedStillPrintsTheUncachedOutput(
      TestCacheTreeBuilder.Damage damage) throws IOException {
    TestCacheTreeBuilder builder = new TestCacheTreeBuilder(root);
    Path tree = builder.editable();
    String uncached = TestCacheTreeBuilder.printed(tree, "--no-cache");
    TestCacheTreeBuilder.printed(tree);
    builder.damagedCache(damage);

    String damaged = TestCacheTreeBuilder.printed(tree);

    assertThat(damaged).isEqualTo(uncached);
  }
}
