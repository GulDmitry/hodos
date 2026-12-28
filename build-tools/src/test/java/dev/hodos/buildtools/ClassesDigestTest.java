package dev.hodos.buildtools;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClassesDigestTest {

  @TempDir private Path root;

  @Test
  void aChangedClassFileChangesTheDigest() throws IOException {
    Path classes = root.resolve("classes");
    Files.createDirectories(classes.resolve("dev/hodos"));
    Files.write(classes.resolve("dev/hodos/Gate.class"), new byte[] {1, 2});
    String before = ClassesDigest.of(List.of(classes), List.of());
    Files.write(classes.resolve("dev/hodos/Gate.class"), new byte[] {1, 3});

    String after = ClassesDigest.of(List.of(classes), List.of());

    assertThat(after).isNotEqualTo(before).hasSize(64);
  }

  @Test
  void theSameClassesUnderAnotherFolderGiveTheSameDigest() throws IOException {
    Path one = root.resolve("one/classes");
    Path other = root.resolve("other/build/classes");
    Files.createDirectories(one.resolve("dev/hodos"));
    Files.createDirectories(other.resolve("dev/hodos"));
    Files.write(one.resolve("dev/hodos/Gate.class"), new byte[] {1, 2});
    Files.write(one.resolve("dev/hodos/Link.class"), new byte[] {3});
    Files.write(other.resolve("dev/hodos/Link.class"), new byte[] {3});
    Files.write(other.resolve("dev/hodos/Gate.class"), new byte[] {1, 2});

    String digest = ClassesDigest.of(List.of(other), List.of());

    assertThat(digest).isEqualTo(ClassesDigest.of(List.of(one), List.of()));
  }

  @Test
  void aJarOfAnotherVersionChangesTheDigest() throws IOException {
    Path classes = root.resolve("classes");
    Files.createDirectories(classes);
    Files.write(classes.resolve("Gate.class"), new byte[] {1});
    String before =
        ClassesDigest.of(List.of(classes), List.of(root.resolve("cache/picocli-4.7.6.jar")));

    String after =
        ClassesDigest.of(List.of(classes), List.of(root.resolve("cache/picocli-4.7.7.jar")));

    assertThat(after).isNotEqualTo(before);
  }

  @Test
  void theOrderOfTheFoldersDoesNotChangeTheDigest() throws IOException {
    Path one = root.resolve("one");
    Path two = root.resolve("two");
    Files.createDirectories(one);
    Files.createDirectories(two);
    Files.write(one.resolve("B.class"), new byte[] {1});
    Files.write(two.resolve("A.class"), new byte[] {2});

    assertThat(ClassesDigest.of(List.of(one, two), List.of()))
        .isEqualTo(ClassesDigest.of(List.of(two, one), List.of()));
  }

  @Test
  void aRenamedClassFileChangesTheDigest() throws IOException {
    Path one = root.resolve("one");
    Path two = root.resolve("two");
    Files.createDirectories(one);
    Files.createDirectories(two);
    Files.write(one.resolve("Gate.class"), new byte[] {1});
    Files.write(two.resolve("Link.class"), new byte[] {1});

    assertThat(ClassesDigest.of(List.of(one), List.of()))
        .isNotEqualTo(ClassesDigest.of(List.of(two), List.of()));
  }

  @Test
  void twoFoldersWhoseFilesRunTogetherToTheSameBytesGiveDifferentDigests() throws IOException {
    Path split = root.resolve("split");
    Path joined = root.resolve("joined");
    Files.createDirectories(split);
    Files.createDirectories(joined);
    Files.write(split.resolve("a"), new byte[] {'1'});
    Files.write(split.resolve("b"), new byte[] {});
    Files.write(joined.resolve("a"), new byte[] {'1', 'b', 0});

    assertThat(ClassesDigest.of(List.of(split), List.of()))
        .isNotEqualTo(ClassesDigest.of(List.of(joined), List.of()));
  }

  @Test
  void theCommandWritesTheDigestOfItsFoldersAndJarsToTheFirstArgument() throws IOException {
    Path classes = root.resolve("classes");
    Path jar = root.resolve("cache/picocli-4.7.6.jar");
    Files.createDirectories(classes);
    Files.createDirectories(jar.getParent());
    Files.write(classes.resolve("Gate.class"), new byte[] {1});
    Files.write(jar, new byte[] {9});
    Path out = root.resolve("out/digest.txt");

    ClassesDigest.main(new String[] {out.toString(), classes.toString(), jar.toString()});

    assertThat(Files.readString(out)).isEqualTo(ClassesDigest.of(List.of(classes), List.of(jar)));
    Files.delete(jar);
    Files.createDirectories(jar);
    ClassesDigest.main(new String[] {out.toString(), classes.toString(), jar.toString()});
    assertThat(Files.readString(out)).isEqualTo(ClassesDigest.of(List.of(classes, jar), List.of()));
  }
}
