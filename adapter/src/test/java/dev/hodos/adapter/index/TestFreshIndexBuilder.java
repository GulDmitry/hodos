package dev.hodos.adapter.index;

import dev.hodos.adapter.filesystem.DirectoryTree;
import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.index.IndexCompiler;
import dev.hodos.core.index.Summary;
import java.nio.file.Path;

final class TestFreshIndexBuilder {

  private final Path root;
  private final IndexCompiler compiler = new IndexCompiler(new Summary(200));

  TestFreshIndexBuilder(Path root) {
    this.root = root;
  }

  IndexCompiler compiler() {
    return compiler;
  }

  DirectoryTree tree() {
    return new DirectoryTree(root, new Profiles().reader("openspec", root));
  }

  FreshIndex indexed() {
    DirectoryTree first = tree();
    FreshIndex index =
        new FreshIndex(
            new IndexFolder(root.resolve(".hodos")),
            new PagedIndex(compiler, new SegmentsFolder(root.resolve(".hodos"))),
            "abc-25");
    index.index(first, first.sources(), "openspec@1", "files: []", false);
    return index;
  }
}
