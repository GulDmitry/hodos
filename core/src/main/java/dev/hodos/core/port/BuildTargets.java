package dev.hodos.core.port;

import java.util.List;

/**
 * The targets a tree's build declares, read from its build files as text; no build tool is started.
 * A command line of no runner whose build file the tree holds names no target.
 */
public interface BuildTargets {

  boolean holdsBuildFile();

  List<Target> named(String line);

  /** One target a command line names, and whether a build file or the configuration declares it. */
  record Target(String name, boolean declared) {}
}
