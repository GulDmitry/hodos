package dev.hodos.adapter.profile;

import dev.hodos.adapter.profile.hook.InstalledHooks;
import dev.hodos.adapter.profile.load.ProfileLoader;
import dev.hodos.core.profile.Profile;
import java.nio.file.Path;

public final class Profiles {

  private static final String OPENSPEC = "openspec";
  private static final String ORGANIZATION = "organization";

  private final ProfileLoader loader = new ProfileLoader();
  private final InstalledHooks hooks = new InstalledHooks();
  private final ProfileFolders folders = new ProfileFolders();

  public String defaultName() {
    return OPENSPEC;
  }

  public String organizationName() {
    return ORGANIZATION;
  }

  public ProfileReader reader(String name, Path root) {
    return folders.inFolder(name, root, this::loaded);
  }

  public FixtureRun test(String name, Path root) {
    return folders.inFolder(name, root, folder -> new Fixtures(loaded(folder)).run(folder));
  }

  public String text(String name, Path root) {
    return folders.inFolder(
        name, root, folder -> ProfileFolders.contents(folder.resolve(ProfileFolders.PROFILE)));
  }

  public ProfileReader loaded(String source, String text) {
    Profile profile = loader.load(source, text);
    return new ProfileReader(profile, hooks.named(source, profile.hooks()));
  }

  private ProfileReader loaded(Path folder) {
    Path profile = folder.resolve(ProfileFolders.PROFILE);
    return loaded(profile.toString(), ProfileFolders.contents(profile));
  }
}
