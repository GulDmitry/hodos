package dev.hodos.rules;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

// One CodeBase for the whole run: JUnit builds a test class per method, and an import of every
// module per instance
// filled the test heap.
final class SharedCodeBase implements ParameterResolver {

  @Override
  public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
    return parameter.getParameter().getType() == CodeBase.class;
  }

  @Override
  public CodeBase resolveParameter(ParameterContext parameter, ExtensionContext context) {
    return context
        .getRoot()
        .getStore(ExtensionContext.Namespace.create(CodeBase.class))
        .computeIfAbsent(CodeBase.class);
  }
}
