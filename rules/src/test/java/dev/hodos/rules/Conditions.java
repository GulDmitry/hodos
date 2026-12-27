package dev.hodos.rules;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import java.util.stream.Stream;

final class Conditions {

  private Conditions() {}

  static ArchCondition<JavaClass> implementsNoPortOutside(String ports, String compose) {
    return new NoPortOutside(ports, compose);
  }

  static ArchCondition<JavaClass> implementsNoInterfaceOfHodosOutside(String ports) {
    return new ArchCondition<>("implement no interface of hodos outside " + ports) {
      @Override
      public void check(JavaClass type, ConditionEvents events) {
        type.getRawInterfaces().stream()
            .filter(each -> each.getPackageName().startsWith("dev.hodos."))
            .filter(each -> !each.getPackageName().equals(ports))
            .filter(each -> !each.getPackageName().startsWith("dev.hodos.core.gate"))
            .forEach(each ->
                events.add(
                    SimpleConditionEvent.violated(
                        type, type.getName() + " implements " + each.getName())));
      }
    };
  }

  static ArchCondition<JavaClass> signatureTypesInItsOwnPackage() {
    return new ArchCondition<>("have signature types in its own package") {
      @Override
      public void check(JavaClass port, ConditionEvents events) {
        for (JavaMethod method : port.getMethods()) {
          Stream.concat(
                  Stream.of(method.getRawReturnType()), method.getRawParameterTypes().stream())
              .filter(type -> type.getPackageName().startsWith("dev.hodos.core"))
              .filter(type -> !type.getPackageName().equals(port.getPackageName()))
              .forEach(type ->
                  events.add(
                      SimpleConditionEvent.violated(
                          method, method.getFullName() + " uses " + type.getName())));
        }
      }
    };
  }

  private static final class NoPortOutside extends ArchCondition<JavaClass> {

    private final String ports;
    private final String compose;

    NoPortOutside(String ports, String compose) {
      super("implement no port outside " + compose);
      this.ports = ports;
      this.compose = compose;
    }

    @Override
    public void check(JavaClass type, ConditionEvents events) {
      boolean port =
          type.getAllRawInterfaces().stream().anyMatch(each -> each.getPackageName().equals(ports));
      if (port && !type.getPackageName().equals(compose)) {
        events.add(
            SimpleConditionEvent.violated(
                type, type.getName() + " implements a port outside " + compose));
      }
    }
  }
}
