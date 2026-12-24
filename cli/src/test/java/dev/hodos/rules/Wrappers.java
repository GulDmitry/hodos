package dev.hodos.rules;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import java.util.List;
import java.util.stream.Stream;

// A wrapper implements an interface and holds an instance of it; a default it leaves out answers
// for the interface, not for the wrapped instance.
final class Wrappers {

  List<String> droppedDefaults(JavaClasses classes) {
    return classes.stream().flatMap(this::dropped).sorted().toList();
  }

  private Stream<String> dropped(JavaClass type) {
    return type.getRawInterfaces().stream()
        .filter(port -> wraps(type, port))
        .flatMap(port -> port.getMethods().stream())
        .filter(Wrappers::isDefault)
        .filter(method -> !declares(type, method))
        .map(method -> type.getName() + " drops " + method.getFullName());
  }

  private static boolean wraps(JavaClass type, JavaClass port) {
    return type.getFields().stream()
        .filter(field -> !field.getModifiers().contains(JavaModifier.STATIC))
        .map(JavaField::getRawType)
        .anyMatch(port::equals);
  }

  private static boolean isDefault(JavaMethod method) {
    return !method.getModifiers().contains(JavaModifier.ABSTRACT)
        && !method.getModifiers().contains(JavaModifier.STATIC);
  }

  private static boolean declares(JavaClass type, JavaMethod method) {
    return type.getMethods().stream()
        .anyMatch(own ->
            own.getName().equals(method.getName())
                && own.getRawParameterTypes().equals(method.getRawParameterTypes()));
  }
}
