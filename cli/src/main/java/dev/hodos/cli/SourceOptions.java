package dev.hodos.cli;

import dev.hodos.adapter.source.GitSource;
import dev.hodos.adapter.source.Source;
import java.nio.file.Path;
import java.util.Optional;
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

  Optional<String> unserved(String url) {
    return new GitSource(cache).holds(url, ref)
        ? Optional.empty()
        : Optional.of(
            "The cache `"
                + cache
                + "` holds no source for `"
                + url
                + "` at `"
                + ref
                + "`: give the `--ref` and `--cache` the server runs with");
  }

  Path refreshed(String url) {
    return new GitSource(cache).refresh(url, ref);
  }
}
