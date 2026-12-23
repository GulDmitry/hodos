package dev.hodos.adapter.profile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.function.Function;

final class ResourceFolder {

  private static final String JAR = "jar:";
  private static final String ENTRY = "!/";

  <T> T open(URL resource, Function<Path, T> use) {
    String written = uri(resource).toString();
    if (!written.startsWith(JAR)) {
      return use.apply(Path.of(uri(resource)));
    }
    int entry = written.indexOf(ENTRY);
    Path jar = Path.of(URI.create(written.substring(JAR.length(), entry)));
    try (FileSystem zip = FileSystems.newFileSystem(jar)) {
      return use.apply(zip.getPath(written.substring(entry + 1)));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + jar, e);
    }
  }

  private static URI uri(URL resource) {
    try {
      return resource.toURI();
    } catch (URISyntaxException e) {
      throw new IllegalArgumentException("No URI: " + resource, e);
    }
  }
}
