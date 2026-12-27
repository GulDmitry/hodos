package dev.hodos.cli;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

final class TestDescriptorsBuilder {

  private static final int READ_WRITE = 2;

  private TestDescriptorsBuilder() {}

  // The JDK opens no pseudo-terminal and exposes no descriptor number; libc is the one way,
  // restricted by the JDK.
  @SuppressWarnings("restricted")
  static int pseudoTerminal() throws Throwable {
    Linker linker = Linker.nativeLinker();
    MethodHandle open =
        linker.downcallHandle(
            linker.defaultLookup().find("posix_openpt").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));
    return (int) open.invokeExact(READ_WRITE);
  }

  // The JDK opens no pipe with a descriptor number; libc is the one way, restricted by the JDK.
  @SuppressWarnings("restricted")
  static int pipeEnd() throws Throwable {
    Linker linker = Linker.nativeLinker();
    MethodHandle pipe =
        linker.downcallHandle(
            linker.defaultLookup().find("pipe").orElseThrow(),
            FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
    try (Arena arena = Arena.ofConfined()) {
      MemorySegment ends = arena.allocate(2 * ValueLayout.JAVA_INT.byteSize());
      int created = (int) pipe.invokeExact(ends);
      if (created != 0) {
        throw new IllegalStateException("pipe failed");
      }
      return ends.get(ValueLayout.JAVA_INT, 0);
    }
  }
}
