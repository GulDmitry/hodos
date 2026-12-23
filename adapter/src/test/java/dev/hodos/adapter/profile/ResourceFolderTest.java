package dev.hodos.adapter.profile;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ResourceFolderTest {

  @TempDir private Path root;

  @Test
  void resourceInsideJarIsOpenedThroughItsZipFileSystem() throws IOException {
    Path jar = root.resolve("adapter.jar");
    try (OutputStream out = Files.newOutputStream(jar);
        ZipOutputStream zip = new ZipOutputStream(out)) {
      zip.putNextEntry(new ZipEntry("profiles/acme/profile.yml"));
      zip.write("profile: acme\n".getBytes(StandardCharsets.UTF_8));
      zip.closeEntry();
    }

    String opened =
        new ResourceFolder()
            .open(
                URI.create("jar:" + jar.toUri() + "!/profiles/acme/profile.yml").toURL(),
                Path::toString);

    assertThat(opened).isEqualTo("/profiles/acme/profile.yml");
  }

  @Test
  void resourceInFolderIsOpenedInPlace() throws IOException {
    Path profile = Files.writeString(root.resolve("profile.yml"), "profile: acme\n");

    String opened = new ResourceFolder().open(profile.toUri().toURL(), Path::toString);

    assertThat(opened).isEqualTo(profile.toString());
  }
}
