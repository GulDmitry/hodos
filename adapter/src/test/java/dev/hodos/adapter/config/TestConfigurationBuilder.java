package dev.hodos.adapter.config;

import dev.hodos.core.config.AgentFiles;
import dev.hodos.core.config.AppIndexSettings;
import dev.hodos.core.config.Budgets;
import dev.hodos.core.config.Caps;
import dev.hodos.core.config.Commands;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.config.ContractLayers;
import dev.hodos.core.config.CopyLayers;
import dev.hodos.core.config.Disclosure;
import dev.hodos.core.config.Drift;
import dev.hodos.core.config.Exemption;
import dev.hodos.core.config.GateSettings;
import dev.hodos.core.config.Hidden;
import dev.hodos.core.config.Layers;
import dev.hodos.core.config.ModelLayers;
import dev.hodos.core.config.Navigability;
import dev.hodos.core.config.OrgSettings;
import dev.hodos.core.config.Reach;
import dev.hodos.core.config.SourceCode;
import dev.hodos.core.config.TokenCaps;
import dev.hodos.core.config.Wording;
import dev.hodos.core.org.Context;
import dev.hodos.core.org.Mount;
import dev.hodos.core.org.Store;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

final class TestConfigurationBuilder {

  private TestConfigurationBuilder() {}

  static Configuration defaults(Configuration read) {
    return new Configuration(
        "openspec",
        new Reach(
            List.of(
                "**/README.md",
                "**/index.md",
                "**/CHANGELOG.md",
                "**/AGENTS.md",
                "**/SKILL.md",
                "**/SECURITY.md",
                "**/CONTRIBUTING.md",
                "**/CODE_OF_CONDUCT.md",
                "**/SUPPORT.md",
                "**/specs/*/spec.md",
                "**/changes/*/*.md"),
            Optional.empty(),
            List.of(),
            List.of(),
            new Navigability(false, 50)),
        List.of(
            new Exemption(
                "**/changes/archive/**",
                List.of(),
                "an archived change is the record of a past delta, never edited"),
            new Exemption(
                "**/CHANGELOG.md",
                List.of("size"),
                "a changelog grows by a section per release, its entries often written by a"
                    + " tool from change files"),
            new Exemption(
                "**/fixtures/**", List.of("reachable"), "a fixture is the input its test opens"),
            new Exemption(
                "**/src/*/resources/**",
                List.of("reachable"),
                "a resource is a file its program opens"),
            new Exemption(
                "**/schemas/*/templates/**",
                List.of("reachable"),
                "a template is copied into a change, not read in place")),
        new Budgets(500, 1200, 40),
        new Disclosure("leak-terms.local.txt", Hidden.defaults(), AgentFiles.defaults()),
        new Caps(200, 8000, new TokenCaps(2000, 2000, 2000, 2000, 2000), 5, 3, 10),
        new Layers(
            new SourceCode(List.of("src/main/java"), new TreeMap<>(), new TreeMap<>()),
            new ContractLayers(List.of(), List.of(), List.of(), List.of(), List.of()),
            new ModelLayers(List.of(), List.of(), List.of()),
            new CopyLayers(List.of(), List.of(), List.of(), new TreeMap<>()),
            List.of()),
        new GateSettings(
            read.nav(),
            read.wording(),
            Commands.none(),
            new Drift(false),
            AppIndexSettings.defaults(),
            OrgSettings.none()));
  }

  static Configuration everyKey(Configuration read) {
    return new Configuration(
        "acme",
        new Reach(
            List.of("AGENTS.md", "README.md"),
            Optional.of("docs/site"),
            List.of("https://example.com/acme/blob/main/"),
            List.of("openspec/specs/README.md"),
            new Navigability(true, 12)),
        List.of(new Exemption("backlog/**", List.of("reachable"), "a task is read from the board")),
        new Budgets(200, 900, 30),
        new Disclosure(
            "terms.local.txt",
            new Hidden(true, Hidden.defaults().cues(), Hidden.defaults().files()),
            new AgentFiles(Optional.of("0.66.2"), Optional.of("agnix.json"))),
        new Caps(120, 4000, new TokenCaps(600, 1000, 900, 800, 700), 3, 2, 4),
        new Layers(
            new SourceCode(
                List.of("core/src/main/java"),
                new TreeMap<>(Map.of("check", List.of("check/src/**"))),
                new TreeMap<>(Map.of("Class", "a commit trailer"))),
            new ContractLayers(
                List.of("api/*.yaml"),
                List.of("db/*.sql"),
                List.of("src/**/*.java"),
                List.of("events/*.yaml"),
                List.of("api/*.binpb")),
            new ModelLayers(
                List.of("api/*.graphql"), List.of("flows/*.bpmn"), List.of("index.scip")),
            new CopyLayers(
                List.of("i18n/*.json"),
                List.of("ui/routes.yaml"),
                List.of("en", "de"),
                new TreeMap<>(Map.of("orders.status", "order.status"))),
            List.of("rules/*.ttl")),
        new GateSettings(
            read.nav(),
            new Wording(List.of("TBD")),
            new Commands(
                List.of(
                    new Commands.KnownTarget("gradle", "test", "the java plugin registers it"))),
            new Drift(true),
            new AppIndexSettings(
                "build/app-index", List.of("POST /orders/*/send"), List.of("POST /orders/*/void")),
            new OrgSettings(
                Optional.of("model/workspace.json"),
                List.of(
                    new Mount(
                        "shop-web",
                        "../shop-web",
                        Optional.of("web"),
                        Optional.empty(),
                        Optional.of("the shop front end"))),
                List.of(new Context("ordering", Store.BUSINESS, List.of("cart-*"))),
                Optional.of("org"),
                List.of("**/legacy/**"),
                List.of("layers"))));
  }
}
