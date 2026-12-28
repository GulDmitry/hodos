package dev.hodos.cli;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandleProxies;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.NoSuchElementException;
import java.util.function.IntUnaryOperator;

final class StandardErrorProbe {

  private static final int STANDARD_ERROR = 2;

  private StandardErrorProbe() {}

  static boolean isTerminal() {
    return isTerminal(STANDARD_ERROR);
  }

  // The JDK offers no probe for standard error alone; libc's isatty is the one call, restricted by
  // the JDK.
  @SuppressWarnings("restricted")
  static boolean isTerminal(int descriptor) {
    try {
      Linker linker = Linker.nativeLinker();
      MethodHandle handle =
          linker.downcallHandle(
              linker.defaultLookup().find("isatty").orElseThrow(),
              FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));
      IntUnaryOperator isatty =
          MethodHandleProxies.asInterfaceInstance(IntUnaryOperator.class, handle);
      return isatty.applyAsInt(descriptor) == 1;
    } catch (UndeclaredThrowableException
        | NoSuchElementException
        | IllegalArgumentException
        | LinkageError _) {
      return false;
    }
  }
}
