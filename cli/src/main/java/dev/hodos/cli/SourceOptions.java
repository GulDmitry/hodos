package dev.hodos.cli;

import dev.hodos.adapter.source.GitSource;
import dev.hodos.adapter.source.Source;
import java.nio.file.Path;
import java.util.function.Supplier;
import picocli.CommandLine.Option;

final class SourceOptions {

  @Option(
      names = "--ref",
      paramLabel = "<ref>",
      description = "The branch, tag or commit of a git URL; default `HEAD`, its default branch.")
  private String ref = "HEAD";

  @Option(
      names = "--cache",
      paramLabel = "<directory>",
      description = "Where a git URL is cloned; default `.hodos/sources`.")
  private Path cache = Path.of(".hodos", "sources");

  Supplier<Path> folder(String location) {
    Source source = new Source(new GitSource(cache));
    return () -> source.folder(location, ref);
  }

  Path refreshed(String url) {
    return new GitSource(cache).refresh(url, ref);
  }
}
