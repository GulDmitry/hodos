package dev.hodos.adapter.profile;

import dev.hodos.core.config.ConfigurationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class ProfileFolders {

  static final String PROFILE = "profile.yml";

  private static final String FOLDER = "profiles";

  private final ResourceFolder resources = new ResourceFolder();

  <T> T inFolder(String name, Path root, Function<Path, T> use) {
    Path local = root.resolve(FOLDER).resolve(name);
    if (Files.isRegularFile(local.resolve(PROFILE))) {
      return use.apply(local);
    }
    URL builtIn =
        Optional.ofNullable(Profiles.class.getResource("/" + FOLDER + "/" + name + "/" + PROFILE))
            .orElseThrow(() ->
                new ConfigurationException(
                    "profile `"
                        + name
                        + "` is not one hodos has; it has: "
                        + String.join(", ", names(root))));
    return resources.open(
        builtIn, profile -> use.apply(Objects.requireNonNull(profile.getParent(), name)));
  }

  static String contents(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }

  private SortedSet<String> names(Path root) {
    SortedSet<String> names =
        resources.open(
            Objects.requireNonNull(Profiles.class.getResource("/" + FOLDER), FOLDER),
            ProfileFolders::profiles);
    names.addAll(profiles(root.resolve(FOLDER)));
    return names;
  }

  private static SortedSet<String> profiles(Path folder) {
    if (!Files.isDirectory(folder)) {
      return new TreeSet<>();
    }
    try (Stream<Path> listed = Files.list(folder)) {
      return listed
          .filter(profile -> Files.isRegularFile(profile.resolve(PROFILE)))
          .map(profile -> profile.getFileName().toString())
          .collect(Collectors.toCollection(TreeSet::new));
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + folder, e);
    }
  }
}
