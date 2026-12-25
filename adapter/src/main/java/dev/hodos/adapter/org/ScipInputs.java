package dev.hodos.adapter.org;

import com.google.protobuf.ByteString;
import dev.hodos.adapter.scip.ScipIndex;
import dev.hodos.core.org.Mount;
import java.util.List;
import java.util.Map;

/**
 * Pairs each committed SCIP index with the mount whose folder holds it. An index no mount holds is
 * left out; the commit an index was written for is not read, so none is compared.
 */
public final class ScipInputs {

  private ScipInputs() {}

  public static List<ScipIndex.Input> of(Map<String, byte[]> files, List<Mount> mounts) {
    return files.entrySet().stream()
        .flatMap(file ->
            mounts.stream()
                .filter(mount -> file.getKey().startsWith(mount.path() + "/"))
                .findFirst()
                .map(mount ->
                    new ScipIndex.Input(
                        mount.id(),
                        mount.path(),
                        file.getKey(),
                        ByteString.copyFrom(file.getValue()),
                        "",
                        ""))
                .stream())
        .toList();
  }
}
