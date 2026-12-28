package dev.hodos.harness.fake;

import dev.hodos.harness.port.Machine;
import dev.hodos.harness.port.ProcessRow;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class FakeMachine implements Machine {

  private final Readings readings;
  private final List<String> signals = new ArrayList<>();
  private long self;

  public FakeMachine(Readings readings) {
    this.readings = readings;
  }

  // The pid the asking verb runs as; 0, no process, unless set.
  public FakeMachine runningAs(long pid) {
    self = pid;
    return this;
  }

  public List<String> signals() {
    return List.copyOf(signals);
  }

  @Override
  public String power() {
    return readings.power();
  }

  @Override
  public String memory() {
    return readings.memory();
  }

  @Override
  public long freeBytes(Path path) {
    return readings.freeBytes();
  }

  @Override
  public List<ProcessRow> processes() {
    return readings.processes();
  }

  @Override
  public long self() {
    return self;
  }

  @Override
  public void signal(long pid, String signal) {
    signals.add(signal + " " + pid);
  }

  @Override
  public long keepAwake(long pid) {
    signals.add("awake " + pid);
    return pid + 1;
  }

  public record Readings(String power, String memory, long freeBytes, List<ProcessRow> processes) {

    public Readings {
      processes = List.copyOf(processes);
    }

    public static Readings onBattery() {
      String power =
          """
          Now drawing from 'Battery Power'
           -InternalBattery-0 (id=1)\t20%; discharging; 1:00 left\
          """;
      return new Readings(power, "", Long.MAX_VALUE, List.of());
    }
  }
}
