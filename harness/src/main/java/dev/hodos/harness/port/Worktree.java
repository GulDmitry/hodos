package dev.hodos.harness.port;

import java.nio.file.Path;

// A worktree git lists: its branch without `refs/heads/`, empty when detached.
public record Worktree(Path path, String branch) {}
