package dev.hodos.adapter.filesystem;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GitAttributesTest {

  @TempDir private Path root;

  @Test
  void aFileTheAttributesMarkGeneratedIsGenerated() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(
        root.resolve(".gitattributes"),
        "fixtures/** linguist-generated=true\nout.md linguist-generated\nREADME.md text\n");

    GitAttributes attributes = new GitAttributes(root);

    assertThat(attributes.generated(root.resolve("fixtures/v1/SKILL.md"))).isTrue();
    assertThat(attributes.generated(root.resolve("out.md"))).isTrue();
    assertThat(attributes.generated(root.resolve("README.md"))).isFalse();
  }

  @Test
  void aNearerFileOrLaterLineDecidesWhetherFileIsGenerated() throws IOException {
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(
        root.resolve(".gitattributes"), "docs/** linguist-generated\nlib/** -linguist-generated\n");
    Files.createDirectories(root.resolve("lib"));
    Files.writeString(root.resolve("lib/.gitattributes"), "out.md linguist-generated\n");
    Files.createDirectories(root.resolve("docs"));
    Files.writeString(
        root.resolve("docs/.gitattributes"),
        """
        keep.md -linguist-generated
        written.md linguist-generated
        written.md linguist-generated=false
        """);

    GitAttributes attributes = new GitAttributes(root);

    assertThat(attributes.generated(root.resolve("docs/keep.md"))).isFalse();
    assertThat(attributes.generated(root.resolve("docs/written.md"))).isFalse();
    assertThat(attributes.generated(root.resolve("docs/other.md"))).isTrue();
    assertThat(attributes.generated(root.resolve("lib/out.md"))).isTrue();
  }

  @Test
  void aDirectoryInNoRepositoryHasNoGeneratedFile() throws IOException {
    Files.writeString(root.resolve(".gitattributes"), "*.md linguist-generated\n");

    GitAttributes attributes = new GitAttributes(root);

    assertThat(attributes.generated(root.resolve("README.md"))).isFalse();
  }
}
