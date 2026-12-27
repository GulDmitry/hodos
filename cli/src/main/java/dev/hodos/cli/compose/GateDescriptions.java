package dev.hodos.cli.compose;

import dev.hodos.check.AdvisoryGate;
import dev.hodos.core.gate.Gate;
import dev.hodos.core.gate.TreeGate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;

final class GateDescriptions {

  private GateDescriptions() {}

  static SequencedMap<String, String> listed(List<Gate> gates) {
    SequencedMap<String, String> listed = all();
    gates.stream()
        .map(GateDescriptions::unwrapped)
        .filter(TreeGate.class::isInstance)
        .map(TreeGate.class::cast)
        .forEach(gate ->
            listed.computeIfPresent(
                gate.id(),
                (_, description) -> description + " Reads the whole tree: " + gate.reason() + "."));
    return listed;
  }

  private static Gate unwrapped(Gate gate) {
    return gate instanceof AdvisoryGate advisory ? unwrapped(advisory.wrapped()) : gate;
  }

  static SequencedMap<String, String> all() {
    SequencedMap<String, String> gates = new LinkedHashMap<>();
    gates.put("links", "Every relative link and anchor resolves.");
    gates.put("structure", "No id is declared twice and the profile claims every structure.");
    gates.put("reachable", "Every document is reached by links from a root.");
    gates.put("size", "Pages, nodes and sentences stay within their budgets.");
    gates.put("lines", "No prose cites a line number.");
    gates.put("leaks", "No page names a term of the git-ignored leak terms file.");
    gates.put(
        "hidden",
        "No page or entry file hides an invisible character or an instructing comment; comments"
            + " advisory unless set gating.");
    gates.put(
        "agents",
        "The files an agent loads first hold to their tools' limits, imports and front matter, as"
            + " agnix reads them.");
    gates.put("references", "Every reference resolves to exactly one node.");
    gates.put("shape", "Requirements have scenarios, scenarios WHEN and THEN, specs a Purpose.");
    gates.put("duplicates", "No requirement is stated twice.");
    gates.put("index", "The index lists every capability once, with its spec's Purpose.");
    gates.put("terms", "Every marked term is defined, and one word has one meaning.");
    gates.put("supersession", "No superseded decision is cited.");
    gates.put("cycles", "No edge kind but links and mentions forms a cycle.");
    gates.put("markers", "No page holds an unresolved marker such as TBD.");
    gates.put("commands", "Every command target a page cites is declared by a build file.");
    gates.put("anchors", "Every requirement id the code names is declared by one node.");
    gates.put(
        "symbols", "Every code symbol a requirement names exists; every governs glob matches.");
    gates.put("states", "Every state a scenario names is declared and reachable.");
    gates.put("outcomes", "The same situation has one outcome.");
    gates.put(
        "operations",
        "Every operation of an API description is specified, and every named one exists.");
    gates.put("rules", "Every node holds to the SHACL shapes the configuration names.");
    gates.put("fields", "Every field a requirement names agrees with the schema and the entity.");
    gates.put(
        "removed", "No operation, message or field outlives the requirement a change removes.");
    gates.put("enums", "One concept has the same set of values in every layer holding it.");
    gates.put(
        "copy", "Every UI state a requirement names has its text in every configured locale.");
    gates.put(
        "app-index",
        "Every step and state of the stored app index exists,"
            + " and every card matches its requirement.");
    gates.put(
        "navigability",
        "A requirement is one link from the index, an index page within its fan-out, a link text"
            + " one file; advisory unless set gating.");
    gates.put(
        "drift",
        "A requirement and the code it names change together since `--since`; advisory unless set"
            + " gating.");
    gates.put("stamps", "No stamped link's specification end changed since it was stamped.");
    gates.put(
        "generated",
        "Every committed generated page equals the render of this tree and was not edited.");
    gates.put(
        "correspondence",
        "Every code container has a mount, every mount an owner, every instance a container.");
    gates.put(
        "architecture",
        "The model's relationships and the calls between containers agree; advisory unless set"
            + " gating.");
    gates.put(
        "layers",
        "No business requirement names an instance, environment, host or queue; advisory unless"
            + " set gating.");
    gates.put(
        "evidence",
        "No requirement is an unaccepted draft, and every fact a drafted one cites exists.");
    gates.put(
        "patterns", "A requirement statement follows an EARS pattern; advisory unless set gating.");
    return gates;
  }
}
