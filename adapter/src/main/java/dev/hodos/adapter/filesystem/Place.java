package dev.hodos.adapter.filesystem;

import java.nio.file.Path;

record Place(Path root, GitPaths git) {}
