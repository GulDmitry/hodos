package dev.hodos.adapter.filesystem;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.org.Mount;
import dev.hodos.core.org.Remote;
import dev.hodos.core.port.ForwardingSpecTree;
import dev.hodos.core.port.Mounts;
import dev.hodos.core.port.SpecTree;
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
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;

/**
 * The store plus each mounted code repository under its id as a path prefix, read only. A mount
 * leaves out what its own gitignore ignores, what {@code org.ignore} globs match, a hidden or
 * generated folder, a binary file and a test source; none of these is opened.
 */
public final class MountedTree extends ForwardingSpecTree implements Mounts {

  private static final int SNIFFED = 8000;

  private final List<Mount> mounts;
  private final Map<String, Place> places = new HashMap<>();
  private final List<Glob> ignored;

  public MountedTree(SpecTree store, Path storeRoot, OrgSettings org) {
    super(store);
    ignored = org.ignore().stream().map(Glob::new).toList();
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
              remote(root).map(Remote::normalised),
              mount.reason()));
    }
    refuseSecondCheckouts(resolved);
    mounts = List.copyOf(resolved);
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
          .filter(file -> kept(place, file))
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
          new MountedFile(file, inside && !relative.toString().isEmpty() && kept(place, file)));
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

  private boolean kept(Place place, Path file) {
    Path root = place.root();
    Path relative = root.relativize(file);
    String slashed = relative.toString().replace('\\', '/');
    if (ignored.stream().anyMatch(glob -> glob.matches(slashed)) || testSource(slashed)) {
      return false;
    }
    Path folder = root;
    for (int at = 0; at < relative.getNameCount(); at++) {
      folder = folder.resolve(relative.getName(at).toString());
      String name = relative.getName(at).toString();
      boolean directory = at < relative.getNameCount() - 1 || Files.isDirectory(folder);
      if (name.startsWith(".")
          || (directory && generated(name))
          || place.git().leavesOut(folder, directory)) {
        return false;
      }
    }
    return !binary(extension(file));
  }

  private static boolean testSource(String relative) {
    String slashed = "/" + relative;
    return slashed.contains("/src/test/")
        || slashed.contains("/test/")
        || slashed.contains("/tests/")
        || slashed.contains("/src/integrationTest/")
        || slashed.contains("/src/testFixtures/")
        || relative.endsWith("Test.java")
        || relative.endsWith("Test.php")
        || relative.endsWith(".test.ts")
        || relative.endsWith(".spec.ts");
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

  private static boolean generated(String folder) {
    return switch (folder) {
      case "build", "target", "node_modules", "dist", "out", "generated", "vendor" -> true;
      case null, default -> false;
    };
  }

  private static boolean binary(String extension) {
    return switch (extension) {
      case "png",
          "jpg",
          "jpeg",
          "gif",
          "ico",
          "pdf",
          "zip",
          "gz",
          "jar",
          "class",
          "so",
          "dylib",
          "dll",
          "exe",
          "woff",
          "woff2",
          "ttf",
          "eot",
          "bin",
          "binpb" ->
          true;
      case null, default -> false;
    };
  }

  private static String extension(Path file) {
    String name = file.getFileName().toString();
    return name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
  }

  private static Optional<String> remote(Path root) {
    FileRepositoryBuilder builder = new FileRepositoryBuilder().findGitDir(root.toFile());
    if (builder.getGitDir() == null) {
      return Optional.empty();
    }
    try (Repository repository = builder.build()) {
      return Optional.ofNullable(repository.getConfig().getString("remote", "origin", "url"));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the remote of " + root, e);
    }
  }

  private static void refuseSecondCheckouts(List<Mount> mounts) {
    for (int first = 0; first < mounts.size(); first++) {
      for (int second = first + 1; second < mounts.size(); second++) {
        Mount one = mounts.get(first);
        Mount other = mounts.get(second);
        if (sameCheckout(one, other)) {
          throw new ConfigurationException(
              "keys `org.mounts."
                  + one.id()
                  + "` and `org.mounts."
                  + other.id()
                  + "` mount two checkouts of one remote: "
                  + one.remote().get());
        }
      }
    }
  }

  private static boolean sameCheckout(Mount one, Mount other) {
    boolean sameRemote = one.remote().isPresent() && one.remote().equals(other.remote());
    boolean apart =
        one.module().isPresent()
            && other.module().isPresent()
            && !one.module().equals(other.module());
    return sameRemote && !apart;
  }

  private record Place(Path root, GitPaths git) {}

  private record MountedFile(Path path, boolean readable) {}
}
