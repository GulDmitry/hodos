package dev.hodos.adapter.filesystem;

import dev.hodos.adapter.profile.Profiles;
import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.org.Mount;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;

final class TestMountedTreeBuilder {

  private final Path root;

  TestMountedTreeBuilder(Path root) {
    this.root = root;
  }

  MountedTree tree(List<Mount> mounts, List<String> ignore) throws IOException {
    Path store = Files.createDirectories(root.resolve("store"));
    return new MountedTree(
        new DirectoryTree(store, new Profiles().reader("openspec", store)),
        store,
        new OrgSettings(Optional.empty(), mounts, List.of(), Optional.empty(), ignore, List.of()));
  }

  Mount mount(String id, String path) {
    return new Mount(id, path, Optional.empty(), Optional.empty(), Optional.empty());
  }

  Path repository(String name, String remote) throws IOException, GitAPIException {
    Path folder = Files.createDirectories(root.resolve(name));
    try (Git git = Git.init().setDirectory(folder.toFile()).call()) {
      var config = git.getRepository().getConfig();
      config.setString("remote", "origin", "url", remote);
      config.save();
    }
    return folder;
  }
}
