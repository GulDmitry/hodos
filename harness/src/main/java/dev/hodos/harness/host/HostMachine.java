package dev.hodos.harness.host;

import dev.hodos.harness.port.Machine;
import dev.hodos.harness.port.ProcessRow;
import dev.hodos.harness.port.Program;
import dev.hodos.harness.port.Programs;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class HostMachine implements Machine {

  private static final Duration LIMIT = Duration.ofSeconds(10);

  private final Programs programs;
  private final Path repository;

  public HostMachine(Programs programs, Path repository) {
    this.programs = programs;
    this.repository = repository;
  }

  @Override
  public String power() {
    return output(List.of("pmset", "-g", "batt"));
  }

  @Override
  public String memory() {
    return output(List.of("memory_pressure")) + output(List.of("sysctl", "-n", "vm.swapusage"));
  }

  @Override
  public long freeBytes(Path path) {
    try {
      return Files.getFileStore(path).getUsableSpace();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read the free space of " + path, e);
    }
  }

  // ps lists every process with and without its environment, lsof every working directory: three
  // calls, never one per process.
  @Override
  public List<ProcessRow> processes() {
    Map<Long, String> withEnvironment = byPid(List.of("ps", "-A", "-wwE", "-o", "pid=,command="));
    Map<Long, String> directories = directories();
    return byPid(List.of("ps", "-A", "-ww", "-o", "pid=,ppid=,command=")).entrySet().stream()
        .map(entry -> row(entry, withEnvironment, directories))
        .toList();
  }

  private static ProcessRow row(
      Map.Entry<Long, String> entry,
      Map<Long, String> withEnvironment,
      Map<Long, String> directories) {
    String[] fields = entry.getValue().split("\\s+", 2);
    String command = fields.length == 2 ? fields[1] : "";
    String full = withEnvironment.getOrDefault(entry.getKey(), "");
    return new ProcessRow(
        entry.getKey(),
        Long.parseLong(fields[0]),
        command,
        directories.getOrDefault(entry.getKey(), ""),
        full.startsWith(command) ? full.substring(command.length()).strip() : "");
  }

  @Override
  public void signal(long pid, String signal) {
    output(List.of("kill", "-" + signal, Long.toString(pid)));
  }

  @Override
  public long keepAwake(long pid) {
    return programs.start(
        new Program(
            List.of("caffeinate", "-i", "-w", Long.toString(pid)),
            repository,
            Map.of(),
            "",
            Duration.ZERO),
        Path.of("/dev/null"));
  }

  // Each row `pid rest`, keyed by the pid; the rest keeps its spaces.
  private Map<Long, String> byPid(List<String> command) {
    Map<Long, String> rows = new TreeMap<>();
    output(command)
        .lines()
        .map(String::strip)
        .map(row -> row.split("\\s+", 2))
        .filter(fields -> fields.length == 2 && fields[0].chars().allMatch(Character::isDigit))
        .forEach(fields -> rows.put(Long.parseLong(fields[0]), fields[1]));
    return rows;
  }

  // lsof's field output: a `p<pid>` line, then the `n<path>` of its working directory.
  private Map<Long, String> directories() {
    Map<Long, String> directories = new HashMap<>();
    long pid = 0;
    for (String line : output(List.of("lsof", "-nP", "-d", "cwd", "-Fn")).lines().toList()) {
      if (line.startsWith("p")) {
        pid = Long.parseLong(line.substring(1));
      } else if (line.startsWith("n")) {
        directories.put(pid, line.substring(1));
      }
    }
    return directories;
  }

  private String output(List<String> command) {
    return programs.run(new Program(command, repository, Map.of(), "", LIMIT)).output();
  }
}
