package dev.hodos.core.org;

import java.util.Locale;

/** The one form two spellings of a remote share: no scheme, no user, no {@code .git}, no case. */
public final class Remote {

  private Remote() {}

  public static String normalised(String written) {
    String remote = written.strip().toLowerCase(Locale.ROOT);
    remote = remote.replaceFirst("^[a-z][a-z0-9+.-]*://", "");
    remote = remote.replaceFirst("^[^/@:]+@", "");
    remote = remote.replaceFirst("^([^/:]+):(?!\\d+/)", "$1/");
    remote = remote.replaceFirst("/+$", "").replaceFirst("\\.git$", "");
    return remote.replaceFirst("/+$", "");
  }
}
