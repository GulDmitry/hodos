package dev.hodos.adapter.filesystem;

import java.util.Arrays;

enum BinaryExtension {
  PNG,
  JPG,
  JPEG,
  GIF,
  ICO,
  PDF,
  ZIP,
  GZ,
  JAR,
  CLASS,
  SO,
  DYLIB,
  DLL,
  EXE,
  WOFF,
  WOFF2,
  TTF,
  EOT,
  BIN,
  BINPB;

  static boolean named(String extension) {
    return Arrays.stream(values()).anyMatch(binary -> binary.name().equalsIgnoreCase(extension));
  }
}
