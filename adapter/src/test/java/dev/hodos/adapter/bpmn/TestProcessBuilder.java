package dev.hodos.adapter.bpmn;

final class TestProcessBuilder {

  static final String ORDER =
      """
      <?xml version="1.0" encoding="UTF-8"?>
      <definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL" xmlns:flowable="http://flowable.org/bpmn">
        <process id="order" name="Order">
          <startEvent id="start" name="Placed"/>
          <serviceTask id="pay" name="Pay" flowable:delegateExpression="${paymentBean}"/>
          <endEvent id="done" name="Closed"/>
          <sequenceFlow id="f1" sourceRef="start" targetRef="pay"/>
          <sequenceFlow id="f2" sourceRef="pay" targetRef="done"/>
        </process>
      </definitions>
      """;

  private TestProcessBuilder() {}
}
