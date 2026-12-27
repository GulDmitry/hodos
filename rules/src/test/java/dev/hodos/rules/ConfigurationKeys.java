package dev.hodos.rules;

import java.lang.reflect.RecordComponent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// The dotted path of every key of `hodos.yml` the reader's record tree accepts.
final class ConfigurationKeys {

  private final Class<?> root;

  ConfigurationKeys(Class<?> root) {
    this.root = root;
  }

  List<String> paths() throws ReflectiveOperationException {
    List<String> paths = new ArrayList<>();
    Deque<Map.Entry<Class<?>, String>> open = new ArrayDeque<>();
    open.add(Map.entry(root, ""));
    while (!open.isEmpty()) {
      Map.Entry<Class<?>, String> next = open.poll();
      for (RecordComponent component : next.getKey().getRecordComponents()) {
        String name = name(component);
        boolean unwrapped = annotated(component, "JsonUnwrapped");
        String path = unwrapped ? next.getValue() : next.getValue() + name;
        if (component.getType().isRecord()) {
          open.add(Map.entry(component.getType(), unwrapped ? path : path + "."));
        }
        if (!unwrapped) {
          paths.add(path);
        }
      }
    }
    return paths;
  }

  private static boolean annotated(RecordComponent component, String simpleName) {
    return java.util.Arrays.stream(component.getAccessor().getAnnotations())
        .anyMatch(annotation -> simpleName.equals(annotation.annotationType().getSimpleName()));
  }

  private static String name(RecordComponent component) throws ReflectiveOperationException {
    for (java.lang.annotation.Annotation annotation : component.getAccessor().getAnnotations()) {
      if ("JsonProperty".equals(annotation.annotationType().getSimpleName())) {
        return (String) annotation.annotationType().getMethod("value").invoke(annotation);
      }
    }
    return component.getName().replaceAll("([a-z0-9])([A-Z])", "$1-$2").toLowerCase(Locale.ROOT);
  }
}
