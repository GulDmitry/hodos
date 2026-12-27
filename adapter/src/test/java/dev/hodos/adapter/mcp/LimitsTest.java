package dev.hodos.adapter.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LimitsTest {

  @Test
  void answersWithinEveryLimitFailNothing() {
    String answers =
        """
        {"id":1,"result":{"instructions":"`abc` is served."}}
        {"id":2,"result":{"tools":[{"name":"open","description":"Reads."}]}}
        {"id":3,"result":{"isError":false,"content":[{"type":"text","text":"a"}]}}
        {"id":4,"result":{"isError":false,"content":[{"type":"text","text":"No finding.\\n"}]}}
        """;

    assertThat(new Limits().failures(answers.lines().toList())).isEmpty();
  }

  @Test
  void aDescriptionPast600CharactersFailsNamingTheTool() {
    String answers =
        """
        {"id":1,"result":{"instructions":"`abc` is served."}}
        {"id":2,"result":{"tools":[{"name":"open","description":"%s"}]}}
        {"id":3,"result":{"isError":false,"content":[{"type":"text","text":"a"}]}}
        {"id":4,"result":{"isError":false,"content":[{"type":"text","text":"No finding.\\n"}]}}
        """
            .formatted("x".repeat(601));

    assertThat(new Limits().failures(answers.lines().toList()))
        .containsExactly("the tool `open` has a description of 601 characters, past 600");
  }

  @Test
  void instructionsPast2000CharactersFailNamingTheCount() {
    String answers =
        """
        {"id":1,"result":{"instructions":"%s"}}
        {"id":2,"result":{"tools":[]}}
        {"id":3,"result":{"isError":false,"content":[{"type":"text","text":"a"}]}}
        {"id":4,"result":{"isError":false,"content":[{"type":"text","text":"No finding.\\n"}]}}
        """
            .formatted("x".repeat(2001));

    assertThat(new Limits().failures(answers.lines().toList()))
        .containsExactly("the instructions hold 2001 characters, not 1 to 2000");
  }

  @Test
  void aRefusedIndexFails() {
    String answers =
        """
        {"id":1,"result":{"instructions":"`abc` is served."}}
        {"id":2,"result":{"tools":[]}}
        {"id":3,"result":{"isError":true,"content":[{"type":"text","text":"refused"}]}}
        {"id":4,"result":{"isError":false,"content":[{"type":"text","text":"No finding.\\n"}]}}
        """;

    assertThat(new Limits().failures(answers.lines().toList()))
        .hasSize(1)
        .allMatch(failure -> failure.startsWith("the tool `index` refused: "));
  }

  @Test
  void aFindingOfCheckFailsQuotingIt() {
    String answers =
        """
        {"id":1,"result":{"instructions":"`abc` is served."}}
        {"id":2,"result":{"tools":[]}}
        {"id":3,"result":{"isError":false,"content":[{"type":"text","text":"a"}]}}
        {"id":4,"result":{"isError":false,"content":[{"type":"text","text":"m.md:3: broken\\n"}]}}
        """;

    assertThat(new Limits().failures(answers.lines().toList()))
        .containsExactly("the tool `check` finds:\nm.md:3: broken\n");
  }

  @Test
  void instructionsOf2000CharactersAndDescriptionOf600CharactersFailNothing() {
    String answers =
        """
        {"id":1,"result":{"instructions":"%s"}}
        {"id":2,"result":{"tools":[{"name":"open","description":"%s"}]}}
        {"id":3,"result":{"isError":false,"content":[{"type":"text","text":"a"}]}}
        {"id":4,"result":{"isError":false,"content":[{"type":"text","text":"No finding.\\n"}]}}
        """
            .formatted("x".repeat(2000), "y".repeat(600));

    assertThat(new Limits().failures(answers.lines().toList())).isEmpty();
  }
}
