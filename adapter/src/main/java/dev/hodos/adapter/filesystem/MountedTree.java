package dev.hodos.adapter.filesystem;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.graph.Declarations;
import dev.hodos.core.graph.PageDeclarations;
import dev.hodos.core.org.Mount;
import dev.hodos.core.org.Remote;
import dev.hodos.core.port.ForwardingSpecTree;
import dev.hodos.core.port.Mounts;
import dev.hodos.core.port.PagedTree;
import dev.hodos.core.port.SpecPage;
import dev.hodos.core.tree.Glob;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * The store plus each mounted code repository under its id as a path prefix, read only. A mount
 * leaves out what its own gitignore ignores, what {@code org.ignore} globs match, a hidden or
 * generated folder, a binary file and a test source; none of these is opened.
 */
// PagedTree and SpecTree name twelve methods; any class that implements them passes the limit.
@SuppressWarnings("PMD.TooManyMethods")
public final class MountedTree extends ForwardingSpecTree implements Mounts, PagedTree {

  private static final int SNIFFED = 8000;

  private final List<Mount> mounts;
  private final Map<String, Place> places = new HashMap<>();
  private final MountFilter filter;
  private final PagedTree store;

  public MountedTree(PagedTree store, Path storeRoot, OrgSettings org) {
    super(store);
    this.store = store;
    filter = new MountFilter(org.ignore().stream().map(Glob::new).toList());
    List<Mount> resolved = new ArrayList<>();
    for (Mount mount : org.mounts()) {
      Path root = storeRoot.resolve(mount.path()).toAbsolutePath().normalize();
      if (!Files.isDirectory(root)) {
        throw new ConfigurationException(
            "key `org.mounts." + mount.id() + ".path` names no directory: " + mount.path());
      }
      places.put(mount.id(), new Place(root, new GitPaths(root)));
      resolved.add(
          new Mount(
              mount.id(),
              mount.path(),
              mount.module(),
              Checkouts.remote(root).map(Remote::normalised),
              mount.reason()));
    }
    Checkouts.refuseSecondCheckouts(resolved);
    mounts = List.copyOf(resolved);
  }

  @Override
  public List<String> paths() {
    return store.paths();
  }

  @Override
  public String context() {
    return store.context();
  }

  @Override
  public PageDeclarations declared(String path) {
    return store.declared(path);
  }

  @Override
  public SpecPage page(String path, Declarations declarations) {
    return store.page(path, declarations);
  }

  @Override
  public List<Mount> mounted() {
    return mounts;
  }

  /**
   * The text of every kept file of a mount ending in one of the extensions, by its {@code
   * mount/path}.
   */
  public SortedMap<String, String> texts(List<String> extensions) {
    SortedMap<String, String> texts = new TreeMap<>();
    places.forEach((id, place) -> collect(id, place, extensions, texts));
    return texts;
  }

  private void collect(
      String id, Place place, List<String> extensions, SortedMap<String, String> texts) {
    try (Stream<Path> files = Files.walk(place.root())) {
      files
          .filter(Files::isRegularFile)
          .filter(file -> extensions.stream().anyMatch(file.toString()::endsWith))
          .filter(file -> filter.kept(place, file))
          .forEach(file ->
              read(file)
                  .ifPresent(text ->
                      texts.put(
                          id + "/" + place.root().relativize(file).toString().replace('\\', '/'),
                          text)));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the mount " + id, e);
    }
  }

  @Override
  public boolean holds(String path) {
    return mountedFile(path)
        .map(file -> file.readable() && Files.exists(file.path()))
        .orElseGet(() -> super.holds(path));
  }

  @Override
  public Optional<String> text(String path) {
    return mountedFile(path)
        .map(file -> file.readable() ? read(file.path()) : Optional.<String>empty())
        .orElseGet(() -> super.text(path));
  }

  private Optional<MountedFile> mountedFile(String path) {
    int slash = path.indexOf('/');
    String id = slash < 0 ? path : path.substring(0, slash);
    Place place = places.get(id);
    if (place == null) {
      return Optional.empty();
    }
    Path root = place.root();
    try {
      Path relative = Path.of(slash < 0 ? "" : path.substring(slash + 1));
      Path file = root.resolve(relative).normalize();
      boolean inside = file.startsWith(root) && realInside(file, root);
      return Optional.of(
          new MountedFile(
              file, inside && !relative.toString().isEmpty() && filter.kept(place, file)));
    } catch (InvalidPathException _) {
      return Optional.of(new MountedFile(root, false));
    }
  }

  private static boolean realInside(Path file, Path root) {
    try {
      return !Files.exists(file) || file.toRealPath().startsWith(root.toRealPath());
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot resolve " + file, e);
    }
  }

  private static Optional<String> read(Path file) {
    if (!Files.isRegularFile(file)) {
      return Optional.empty();
    }
    try (InputStream in = Files.newInputStream(file)) {
      byte[] bytes = in.readAllBytes();
      for (int at = 0; at < Math.min(bytes.length, SNIFFED); at++) {
        if (bytes[at] == 0) {
          return Optional.empty();
        }
      }
      return Optional.of(new String(bytes, StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private record MountedFile(Path path, boolean readable) {}
}
