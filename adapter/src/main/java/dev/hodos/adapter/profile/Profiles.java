package dev.hodos.adapter.profile;

import dev.hodos.adapter.profile.hook.InstalledHooks;
import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.profile.Profile;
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

public final class Profiles {

  private static final String OPENSPEC = "openspec";
  private static final String ORGANIZATION = "organization";
  private static final String FOLDER = "profiles";
  private static final String PROFILE = "profile.yml";

  private final ProfileLoader loader = new ProfileLoader();
  private final InstalledHooks hooks = new InstalledHooks();
  private final ResourceFolder resources = new ResourceFolder();

  public String defaultName() {
    return OPENSPEC;
  }

  public String organizationName() {
    return ORGANIZATION;
  }

  public ProfileReader reader(String name, Path root) {
    return inFolder(name, root, this::loaded);
  }

  public FixtureRun test(String name, Path root) {
    return inFolder(name, root, folder -> new Fixtures(loaded(folder)).run(folder));
  }

  public String text(String name, Path root) {
    return inFolder(name, root, folder -> contents(folder.resolve(PROFILE)));
  }

  public ProfileReader loaded(String source, String text) {
    Profile profile = loader.load(source, text);
    return new ProfileReader(profile, hooks.named(source, profile.hooks()));
  }

  private ProfileReader loaded(Path folder) {
    Path profile = folder.resolve(PROFILE);
    return loaded(profile.toString(), contents(profile));
  }

  private <T> T inFolder(String name, Path root, Function<Path, T> use) {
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

  private SortedSet<String> names(Path root) {
    SortedSet<String> names =
        resources.open(
            Objects.requireNonNull(Profiles.class.getResource("/" + FOLDER), FOLDER),
            Profiles::profiles);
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

  private static String contents(Path file) {
    try {
      return Files.readString(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
