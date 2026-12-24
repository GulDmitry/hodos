package dev.hodos.adapter.profile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;

final class ResourceFolder {

  private static final String JAR = "jar:";
  private static final String ENTRY = "!/";
  private static final String NATIVE = "resource";

  <T> T open(URL resource, Function<Path, T> use) {
    URI located = uri(resource);
    if (NATIVE.equals(located.getScheme())) {
      return use.apply(nativeResources(located).provider().getPath(located));
    }
    String written = located.toString();
    if (!written.startsWith(JAR)) {
      return use.apply(Path.of(located));
    }
    int entry = written.indexOf(ENTRY);
    Path jar = Path.of(URI.create(written.substring(JAR.length(), entry)));
    try (FileSystem zip = FileSystems.newFileSystem(jar)) {
      return use.apply(zip.getPath(written.substring(entry + 1)));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + jar, e);
    }
  }

  // A native image serves its resources from one file system, open for the life of the process.
  private static FileSystem nativeResources(URI located) {
    try {
      return FileSystems.newFileSystem(located, Map.of());
    } catch (FileSystemAlreadyExistsException _) {
      return FileSystems.getFileSystem(located);
    } catch (IOException e) {
      throw new UncheckedIOException(
          "Cannot open the resources of the native image at " + located, e);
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
