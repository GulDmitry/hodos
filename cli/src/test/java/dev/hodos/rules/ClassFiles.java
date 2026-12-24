package dev.hodos.rules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.constantpool.ClassEntry;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

// The class files alone, not an ArchUnit import: the rule tests import concurrently within one
// heap.
final class ClassFiles {

  List<String> mainRecordsAndEnums(List<Path> classDirectories) {
    return classDirectories.stream()
        .filter(directory ->
            "main".equals(String.valueOf(directory.getFileName())) && Files.isDirectory(directory))
        .flatMap(directory -> classFiles(directory).stream())
        .map(ClassFiles::model)
        .filter(model ->
            model
                .superclass()
                .map(ClassEntry::asInternalName)
                .filter(name -> name.matches("java/lang/(Record|Enum)"))
                .isPresent())
        .map(model -> model.thisClass().asInternalName().replace('/', '.'))
        .toList();
  }

  private static List<Path> classFiles(Path directory) {
    try (Stream<Path> walk = Files.walk(directory)) {
      return walk.filter(file -> file.toString().endsWith(".class")).toList();
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot walk " + directory, e);
    }
  }

  private static ClassModel model(Path file) {
    try {
      return ClassFile.of().parse(file);
    } catch (IOException e) {
      throw new UncheckedIOException("Cannot read " + file, e);
    }
  }
}
