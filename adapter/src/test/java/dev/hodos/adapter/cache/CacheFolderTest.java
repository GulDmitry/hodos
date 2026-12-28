package dev.hodos.adapter.cache;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CacheFolderTest {

  @TempDir private Path root;

  @ParameterizedTest
  @ValueSource(strings = {"paylo", "paxload"})
  void anEntryCutShortOrWithOneByteChangedIsNotServed(String damaged) throws IOException {
    new CacheFolder(root.resolve(".hodos")).write("a", "payload");
    Path entry =
        root.resolve(
            ".hodos/cache/ca978112ca1bbdcafac231b39a23dc4da786eff8147c4e72b9807785afee48bb");
    Files.writeString(entry, Files.readString(entry).replace("payload", damaged));

    assertThat(new CacheFolder(root.resolve(".hodos")).read("a")).isEmpty();
  }

  @Test
  void anEntryCopiedUnderAnotherKeyIsNotServed() throws IOException {
    new CacheFolder(root.resolve(".hodos")).write("a", "payload");
    Files.copy(
        root.resolve(
            ".hodos/cache/ca978112ca1bbdcafac231b39a23dc4da786eff8147c4e72b9807785afee48bb"),
        root.resolve(
            ".hodos/cache/3e23e8160039594a33894f6564e1b1348bbd7a0088d42c4acb73eeaed59c009d"));

    assertThat(new CacheFolder(root.resolve(".hodos")).read("b")).isEmpty();
  }

  @Test
  void twoFoldersWritingOneKeyAfterBothMissedBothReadTheWholeEntry() {
    CacheFolder one = new CacheFolder(root.resolve(".hodos"));
    CacheFolder two = new CacheFolder(root.resolve(".hodos"));
    List<Optional<String>> missed = List.of(one.read("a"), two.read("a"));

    one.write("a", "first line\nsecond line\n");
    two.write("a", "first line\nsecond line\n");

    assertThat(List.of(missed, List.of(one.read("a"), two.read("a"))))
        .containsExactly(
            List.of(Optional.empty(), Optional.empty()),
            List.of(
                Optional.of("first line\nsecond line\n"),
                Optional.of("first line\nsecond line\n")));
  }

  @Test
  void theFolderIgnoresItselfAndCarriesTheCacheTag() throws IOException {
    new CacheFolder(root.resolve(".hodos")).write("a", "payload");

    assertThat(Files.readString(root.resolve(".hodos/cache/.gitignore"))).isEqualTo("*\n");
    assertThat(Files.readString(root.resolve(".hodos/cache/CACHEDIR.TAG")))
        .startsWith("Signature: 8a477f597d28d172789f06886806bc55\n");
  }

  @Test
  void aReadAloneCreatesNoFolder() {
    new CacheFolder(root.resolve(".hodos")).read("a");

    assertThat(root.resolve(".hodos")).doesNotExist();
  }

  @Test
  void anEntryNeitherOfTheLastTwoRunsUsedIsDeleted() {
    CacheFolder first = new CacheFolder(root.resolve(".hodos"));
    first.write("a", "payload");
    first.finish();
    CacheFolder second = new CacheFolder(root.resolve(".hodos"));
    second.write("b", "payload");
    second.finish();
    CacheFolder third = new CacheFolder(root.resolve(".hodos"));
    third.write("c", "payload");
    third.finish();

    assertThat(
            root.resolve(
                ".hodos/cache/ca978112ca1bbdcafac231b39a23dc4da786eff8147c4e72b9807785afee48bb"))
        .doesNotExist();
  }

  @Test
  void anEntryTheRunBeforeUsedIsKept() {
    CacheFolder first = new CacheFolder(root.resolve(".hodos"));
    first.write("a", "payload");
    first.finish();
    CacheFolder second = new CacheFolder(root.resolve(".hodos"));
    second.read("b");
    second.finish();

    assertThat(new CacheFolder(root.resolve(".hodos")).read("a")).contains("payload");
  }

  @Test
  void theSameRunTwiceKeepsTheRunBeforeIt() {
    CacheFolder first = new CacheFolder(root.resolve(".hodos"));
    first.write("a", "payload");
    first.finish();
    CacheFolder second = new CacheFolder(root.resolve(".hodos"));
    second.write("b", "payload");
    second.finish();
    CacheFolder third = new CacheFolder(root.resolve(".hodos"));
    third.read("b");
    third.finish();

    assertThat(
            root.resolve(
                ".hodos/cache/ca978112ca1bbdcafac231b39a23dc4da786eff8147c4e72b9807785afee48bb"))
        .exists();
  }

  @Test
  void anUnreadableRunsFileDeletesNothing() throws IOException {
    new CacheFolder(root.resolve(".hodos")).write("a", "payload");
    Files.writeString(root.resolve(".hodos/cache/runs"), "not a record of runs\n");
    CacheFolder next = new CacheFolder(root.resolve(".hodos"));
    next.write("b", "payload");
    next.finish();

    assertThat(
            root.resolve(
                ".hodos/cache/ca978112ca1bbdcafac231b39a23dc4da786eff8147c4e72b9807785afee48bb"))
        .exists();
  }

  @Test
  void anEntryWrittenUnderTheEmptyKeyIsServedUnderIt() {
    CacheFolder folder = new CacheFolder(root.resolve(".hodos"));
    folder.write("", "payload");

    assertThat(new CacheFolder(root.resolve(".hodos")).read("")).contains("payload");
  }
}
