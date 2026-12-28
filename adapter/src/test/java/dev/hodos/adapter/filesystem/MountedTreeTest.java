package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.hodos.core.config.ConfigurationException;
import dev.hodos.core.org.Mount;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Optional;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MountedTreeTest {

  @TempDir private Path root;
  private TestMountedTreeBuilder builder;

  @BeforeEach
  void builder() {
    builder = new TestMountedTreeBuilder(root);
  }

  @Test
  void fileOfMountIsReadUnderItsMountId() throws IOException, GitAPIException {
    Path web = builder.repository("web", "git@git.example.org:acme/web.git");
    Files.createDirectories(web.resolve("src"));
    Files.writeString(web.resolve("src/App.java"), "class App {}\n");

    MountedTree tree = builder.tree(List.of(builder.mount("web", "../web")), List.of());

    assertThat(tree.text("web/src/App.java")).contains("class App {}\n");
    assertThat(tree.holds("web/src/App.java")).isTrue();
    assertThat(tree.mounted())
        .extracting(Mount::remote)
        .containsExactly(Optional.of("git.example.org/acme/web"));
  }

  @Test
  void twoMountsOfOneRemoteAreRefusedNamingBoth() throws IOException, GitAPIException {
    builder.repository("first", "https://git.example.org/acme/web.git");
    builder.repository("second", "git@git.example.org:acme/web");

    assertThatThrownBy(() ->
            builder.tree(
                List.of(builder.mount("one", "../first"), builder.mount("two", "../second")),
                List.of()))
        .isInstanceOf(ConfigurationException.class)
        .hasMessage(
            "keys `org.mounts.one` and `org.mounts.two` mount two checkouts of one remote:"
                + " git.example.org/acme/web");
  }

  @Test
  void mountPathOutsideItsDeclaredRootIsRefused() throws IOException {
    Files.createDirectories(root.resolve("web"));
    Files.writeString(root.resolve("secret.txt"), "outside\n");
    Files.writeString(root.resolve("web/inside.txt"), "inside\n");
    Files.createSymbolicLink(root.resolve("web/link.txt"), root.resolve("secret.txt"));

    MountedTree tree = builder.tree(List.of(builder.mount("web", "../web")), List.of());

    assertThat(tree.text("web/inside.txt")).contains("inside\n");
    assertThat(tree.text("web/../secret.txt")).isEmpty();
    assertThat(tree.holds("web/../secret.txt")).isFalse();
    assertThat(tree.text("web/link.txt")).isEmpty();
  }

  @Test
  void testSourceOfMountGivesNoText() throws IOException, GitAPIException {
    Path web = builder.repository("web", "git@git.example.org:acme/web.git");
    for (String folder : List.of("src/test/java", "src/main/java", "app", "tests/unit")) {
      Files.createDirectories(web.resolve(folder));
    }
    Files.writeString(web.resolve("src/test/java/A.java"), "x\n");
    Files.writeString(web.resolve("src/main/java/BTest.java"), "x\n");
    Files.writeString(web.resolve("app/c.spec.ts"), "x\n");
    Files.writeString(web.resolve("tests/unit/D.php"), "x\n");
    Files.writeString(web.resolve("src/main/java/E.java"), "x\n");

    MountedTree tree = builder.tree(List.of(builder.mount("web", "../web")), List.of());

    assertThat(tree.texts(List.of(".java", ".ts", ".php")))
        .containsOnlyKeys("web/src/main/java/E.java");
    assertThat(tree.holds("web/tests/unit/D.php")).isFalse();
  }

  @Test
  void testSourceOfOtherStacksGivesNoText() throws IOException, GitAPIException {
    Path web = builder.repository("web", "git@git.example.org:acme/web.git");
    for (String folder :
        List.of(
            "src/main/java", "src/integrationTest/java", "src/testFixtures/java", "test", "app")) {
      Files.createDirectories(web.resolve(folder));
    }
    Files.writeString(web.resolve("src/main/java/FTest.php"), "x\n");
    Files.writeString(web.resolve("src/integrationTest/java/G.java"), "x\n");
    Files.writeString(web.resolve("src/testFixtures/java/H.java"), "x\n");
    Files.writeString(web.resolve("test/I.php"), "x\n");
    Files.writeString(web.resolve("app/j.test.ts"), "x\n");
    Files.writeString(web.resolve("src/main/java/K.java"), "x\n");

    MountedTree tree = builder.tree(List.of(builder.mount("web", "../web")), List.of());

    assertThat(tree.texts(List.of(".java", ".ts", ".php")))
        .containsOnlyKeys("web/src/main/java/K.java");
  }

  @Test
  void binaryFileAndIgnoredFolderOfMountAreNeverOpened() throws IOException, GitAPIException {
    Path web = builder.repository("web", "git@git.example.org:acme/web.git");
    Files.writeString(web.resolve(".gitignore"), "cache/\n");
    Files.createDirectories(web.resolve("cache"));
    Files.createDirectories(web.resolve("legacy"));
    Files.createDirectories(web.resolve("build"));
    Files.writeString(web.resolve("cache/a.txt"), "ignored\n");
    Files.writeString(web.resolve("legacy/b.txt"), "listed\n");
    Files.writeString(web.resolve("build/c.txt"), "generated\n");
    Path logo = Files.writeString(web.resolve("logo.png"), "not text");
    Files.setPosixFilePermissions(logo, PosixFilePermissions.fromString("---------"));

    MountedTree tree = builder.tree(List.of(builder.mount("web", "../web")), List.of("legacy/**"));

    assertThat(tree.text("web/logo.png")).isEmpty();
    assertThat(tree.text("web/cache/a.txt")).isEmpty();
    assertThat(tree.text("web/legacy/b.txt")).isEmpty();
    assertThat(tree.text("web/build/c.txt")).isEmpty();
    assertThat(tree.holds("web/cache/a.txt")).isFalse();
    Files.setPosixFilePermissions(logo, PosixFilePermissions.fromString("rw-------"));
  }

  @Nested
  class Texts {

    @TempDir private Path root;
    private TestMountedTreeBuilder builder;

    @BeforeEach
    void textsBuilder() {
      builder = new TestMountedTreeBuilder(root);
    }

    @Test
    void mountNamingNoDirectoryFailsNamingItsKey() {
      assertThatThrownBy(() -> builder.tree(List.of(builder.mount("web", "../missing")), List.of()))
          .isInstanceOf(ConfigurationException.class)
          .hasMessage("key `org.mounts.web.path` names no directory: ../missing");
    }

    @Test
    void twoModulesOfOneMonorepoAreTwoMounts() throws IOException, GitAPIException {
      builder.repository("mono", "https://git.example.org/acme/mono.git");
      Files.createDirectories(root.resolve("mono/billing"));
      Files.createDirectories(root.resolve("mono/cart"));

      MountedTree tree =
          builder.tree(
              List.of(
                  new Mount(
                      "billing",
                      "../mono/billing",
                      Optional.of("billing"),
                      Optional.empty(),
                      Optional.empty()),
                  new Mount(
                      "cart",
                      "../mono/cart",
                      Optional.of("cart"),
                      Optional.empty(),
                      Optional.empty())),
              List.of());

      assertThat(tree.mounted()).extracting(Mount::id).containsExactly("billing", "cart");
    }

    @Test
    void textsOfMountHoldOnlyKeptFilesOfTheAskedExtensionsUnderTheirMountId()
        throws IOException, GitAPIException {
      Path web = builder.repository("web", "git@git.example.org:acme/web.git");
      Files.createDirectories(web.resolve("src/test/java"));
      Files.createDirectories(web.resolve("build"));
      Files.createDirectories(web.resolve(".hidden"));
      Files.createDirectories(web.resolve("tools"));
      Files.writeString(web.resolve("src/App.java"), "class App {}\n");
      Files.writeString(web.resolve("src/notes.txt"), "notes\n");
      Files.writeString(web.resolve("src/test/java/Other.java"), "class Other {}\n");
      Files.writeString(web.resolve("build/Made.java"), "class Made {}\n");
      Files.writeString(web.resolve(".hidden/Secret.java"), "class Secret {}\n");
      Files.writeString(web.resolve("tools/build"), "script\n");
      Files.write(web.resolve("src/Blob.java"), new byte[] {'a', 0, 'b'});

      MountedTree tree = builder.tree(List.of(builder.mount("web", "../web")), List.of());

      assertThat(tree.texts(List.of(".java")))
          .containsOnlyKeys("web/src/App.java")
          .containsValue("class App {}\n");
      assertThat(tree.texts(List.of("build"))).containsOnlyKeys("web/tools/build");
    }

    @Test
    void mountRootAndFileOfNoMountAreNotHeldAsMountedFiles() throws IOException, GitAPIException {
      Path web = builder.repository("web", "git@git.example.org:acme/web.git");
      Files.writeString(web.resolve("App.java"), "class App {}\n");

      MountedTree tree = builder.tree(List.of(builder.mount("web", "../web")), List.of());

      assertThat(tree.holds("web")).isFalse();
      assertThat(tree.text("web")).isEmpty();
      assertThat(tree.holds("web/Missing.java")).isFalse();
      assertThat(tree.text("web/Missing.java")).isEmpty();
    }

    @Test
    void orgIgnoreGlobLeavesOutOnlyTheFilesItMatches() throws IOException, GitAPIException {
      Path web = builder.repository("web", "git@git.example.org:acme/web.git");
      Files.createDirectories(web.resolve("legacy"));
      Files.createDirectories(web.resolve("app"));
      Files.writeString(web.resolve("legacy/b.txt"), "listed\n");
      Files.writeString(web.resolve("app/d.txt"), "kept\n");

      MountedTree tree =
          builder.tree(List.of(builder.mount("web", "../web")), List.of("legacy/**"));

      assertThat(tree.text("web/legacy/b.txt")).isEmpty();
      assertThat(tree.text("web/app/d.txt")).contains("kept\n");
      assertThat(tree.texts(List.of(".txt"))).containsOnlyKeys("web/app/d.txt");
    }

    @Test
    void pathOfNoMountIsAnsweredByTheStoreItself() throws IOException, GitAPIException {
      builder.repository("web", "git@git.example.org:acme/web.git");
      Files.createDirectories(root.resolve("store"));
      Files.writeString(root.resolve("store/notes.md"), "store note\n");

      MountedTree tree = builder.tree(List.of(builder.mount("web", "../web")), List.of());

      assertThat(tree.holds("notes.md")).isTrue();
      assertThat(tree.text("notes.md")).contains("store note\n");
      assertThat(tree.holds("other.md")).isFalse();
      assertThat(tree.text("other.md")).isEmpty();
    }

    @Test
    void mountPathThatIsNoValidPathIsNotHeldAndHasNoText() throws IOException, GitAPIException {
      builder.repository("web", "git@git.example.org:acme/web.git");

      MountedTree tree = builder.tree(List.of(builder.mount("web", "../web")), List.of());

      assertThat(tree.holds("web/bad\0name")).isFalse();
      assertThat(tree.text("web/bad\0name")).isEmpty();
    }
  }
}
