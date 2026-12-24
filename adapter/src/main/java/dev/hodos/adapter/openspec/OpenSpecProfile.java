package dev.hodos.adapter.openspec;

import dev.hodos.core.graph.CanonicalId;

final class OpenSpecProfile {

  static final String CHANGE_DELTA = "change-delta";
  static final String CHANGE = "change";

  private OpenSpecProfile() {}

  static CanonicalId change(String folder) {
    int slash = folder.lastIndexOf('/');
    return CanonicalId.namespaced(
        folder.substring(0, Math.max(slash, 0)), "change", folder.substring(slash + 1));
  }

  static CanonicalId requirement(String capability, String title) {
    return CanonicalId.namespaced(
        capability, "requirement", CanonicalId.slugged(capability, title).local().orElse(title));
  }

  static String folder(String file, int up) {
    String folder = file;
    for (int i = 0; i < up; i++) {
      folder = folder.substring(0, Math.max(folder.lastIndexOf('/'), 0));
    }
    return folder;
  }
}
