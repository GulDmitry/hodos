package dev.hodos.cli;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

final class StandardErrorProbe {

  private static final int STANDARD_ERROR = 2;

  private StandardErrorProbe() {}

  // The JDK offers no probe for standard error alone; libc's isatty is the one call, restricted by
  // the JDK.
  @SuppressWarnings("restricted")
  static boolean isTerminal() {
    try {
      Linker linker = Linker.nativeLinker();
      MethodHandle isatty =
          linker.downcallHandle(
              linker.defaultLookup().find("isatty").orElseThrow(),
              FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));
      return (int) isatty.invokeExact(STANDARD_ERROR) == 1;
    } catch (Throwable unavailable) {
      return false;
    }
  }
}
