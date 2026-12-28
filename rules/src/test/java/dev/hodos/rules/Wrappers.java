package dev.hodos.rules;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaModifier;
import dev.hodos.core.port.ForwardingSpecTree;
import dev.hodos.core.port.RewritingSpecTree;
import dev.hodos.core.port.SpecTree;
import java.util.List;
import java.util.stream.Stream;

// A wrapper implements an interface and holds an instance of it; a default it leaves out answers
// for the interface, not for the wrapped instance.
final class Wrappers {

  List<String> droppedDefaults(JavaClasses classes) {
    return classes.stream().flatMap(this::dropped).sorted().toList();
  }

  List<String> treesOutsideTheForwardingTree(JavaClasses classes) {
    return classes.stream()
        .filter(type ->
            type.getRawInterfaces().stream().anyMatch(port -> port.isEquivalentTo(SpecTree.class)))
        .filter(type -> wraps(type, classes.get(SpecTree.class)))
        .filter(type -> !type.isAssignableTo(ForwardingSpecTree.class))
        .map(type -> type.getName() + " wraps a SpecTree and does not extend ForwardingSpecTree")
        .sorted()
        .toList();
  }

  List<String> graphRewritersOutsideTheRewritingTree(JavaClasses classes) {
    return classes.stream()
        .filter(type -> type.isAssignableTo(ForwardingSpecTree.class))
        .filter(type -> !type.isEquivalentTo(ForwardingSpecTree.class))
        .filter(type -> !type.isEquivalentTo(RewritingSpecTree.class))
        .filter(type ->
            type.getMethods().stream()
                .anyMatch(method ->
                    "graph".equals(method.getName()) && method.getRawParameterTypes().isEmpty()))
        .filter(type -> !type.isAssignableTo(RewritingSpecTree.class))
        .map(type -> type.getName() + " changes the graph and does not extend RewritingSpecTree")
        .sorted()
        .toList();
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
