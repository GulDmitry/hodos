package dev.hodos.loop.host;

import dev.hodos.loop.port.Machine;
import dev.hodos.loop.port.ProcessRow;
import dev.hodos.loop.port.Program;
import dev.hodos.loop.port.Programs;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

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

  @Override
  public List<ProcessRow> processes() {
    return ProcessHandle.allProcesses()
        .map(process ->
            new ProcessRow(
                process.pid(),
                process.parent().map(ProcessHandle::pid).orElse(0L),
                process.info().commandLine().orElse("")))
        .toList();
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

  private String output(List<String> command) {
    return programs.run(new Program(command, repository, Map.of(), "", LIMIT)).output();
  }
}
