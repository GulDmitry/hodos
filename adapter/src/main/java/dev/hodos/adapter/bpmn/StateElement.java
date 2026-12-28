package dev.hodos.adapter.bpmn;

import java.util.Arrays;
import org.jspecify.annotations.Nullable;

enum StateElement {
  TASK("task"),
  USER_TASK("userTask"),
  SERVICE_TASK("serviceTask"),
  SCRIPT_TASK("scriptTask"),
  SEND_TASK("sendTask"),
  RECEIVE_TASK("receiveTask"),
  MANUAL_TASK("manualTask"),
  RULE_TASK("businessRuleTask"),
  CALL_ACTIVITY("callActivity"),
  SUB_PROCESS("subProcess"),
  START_EVENT("startEvent"),
  END_EVENT("endEvent"),
  BOUNDARY_EVENT("boundaryEvent"),
  CATCH_EVENT("intermediateCatchEvent"),
  THROW_EVENT("intermediateThrowEvent"),
  EXCLUSIVE_GATEWAY("exclusiveGateway"),
  PARALLEL_GATEWAY("parallelGateway"),
  INCLUSIVE_GATEWAY("inclusiveGateway"),
  EVENT_GATEWAY("eventBasedGateway"),
  COMPLEX_GATEWAY("complexGateway");

  private final String element;

  StateElement(String element) {
    this.element = element;
  }

  static boolean named(@Nullable String name) {
    return Arrays.stream(values()).anyMatch(state -> state.element.equals(name));
  }

  static String kindOf(String element) {
    if (START_EVENT.element.equals(element)) {
      return "initial";
    }
    return END_EVENT.element.equals(element) ? "terminal" : "";
  }
}
