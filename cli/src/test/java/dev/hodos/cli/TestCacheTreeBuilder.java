package dev.hodos.cli;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

final class TestCacheTreeBuilder {

  private final Path root;

  TestCacheTreeBuilder(Path root) {
    this.root = root;
  }

  static Stream<Arguments> cacheTrees() throws IOException, URISyntaxException {
    Path stand =
        Path.of(Objects.requireNonNull(TestCacheTreeBuilder.class.getResource("/.stand")).toURI());
    Path hodos = Path.of(System.getProperty("hodos.root"));
    List<Arguments> trees = new ArrayList<>();
    for (String profile :
        List.of("adapter/src/main/resources/profiles/openspec", "examples/profiles/custom")) {
      try (Stream<Path> fixtures = Files.list(hodos.resolve(profile).resolve("fixtures"))) {
        fixtures
            .sorted()
            .forEach(fixture -> trees.add(Arguments.of(profile, fixture.getFileName().toString())));
      }
    }
    try (Stream<Path> folders = Files.list(stand)) {
      folders
          .sorted()
          .forEach(folder -> trees.add(Arguments.of("stand", folder.getFileName().toString())));
    }
    return trees.stream();
  }

  Path tree(String source, String fixture) throws IOException, URISyntaxException {
    TestTreeBuilder trees = new TestTreeBuilder(root);
    return "stand".equals(source) ? trees.stand(fixture) : trees.profiled(source, fixture);
  }

  Path ownPages() throws IOException {
    Path hodos = Path.of(System.getProperty("hodos.root"));
    TestTreeBuilder trees = new TestTreeBuilder(root);
    for (String folder : List.of("openspec", "docs", "backlog")) {
      trees.own(folder);
    }
    for (String file :
        List.of(
            "AGENTS.md",
            "ARCHITECTURE.md",
            "README.md",
            "CONTRIBUTING.md",
            "SECURITY.md",
            "hodos.yml",
            ".gitignore")) {
      Files.copy(hodos.resolve(file), root.resolve(file));
    }
    Files.createDirectories(root.resolve(".git"));
    return root;
  }

  Path editable() throws IOException {
    new TestTreeBuilder(root).profiled("examples/profiles/custom", "shop");
    Files.createDirectories(root.resolve(".git"));
    Files.writeString(root.resolve(".gitignore"), "*.local.txt\n");
    Files.writeString(root.resolve("leak-terms.local.txt"), "voucher\n");
    Files.createDirectories(root.resolve("src/main/java"));
    Files.writeString(root.resolve("src/main/java/Order.java"), "class Order {}\n");
    Files.writeString(
        root.resolve("hodos.yml"), "profile: custom\ncode: {sources: [src/main/java]}\n");
    Files.writeString(
        root.resolve("billing/04-notes.md"),
        "\nAn `Order` is paid as the [diagram](../diagram.png) shows.\n",
        StandardOpenOption.APPEND);
    return root;
  }

  void edited(Edit edit, int file) throws IOException {
    List<Path> files;
    try (Stream<Path> walk = Files.walk(root)) {
      files =
          walk.filter(Files::isRegularFile)
              .filter(path -> !root.relativize(path).toString().startsWith("."))
              .sorted()
              .toList();
    }
    edit.apply(root, files.get(Math.floorMod(file, files.size())));
  }

  void damagedCache(Damage damage) throws IOException {
    List<Path> entries;
    try (Stream<Path> listed = Files.list(root.resolve(".hodos/cache"))) {
      entries =
          listed.filter(entry -> entry.getFileName().toString().matches("[0-9a-f]{64}")).toList();
    }
    for (Path entry : entries) {
      Files.write(entry, damage.damaged(Files.readAllBytes(entry)));
    }
  }

  Path shuffled(Path planted, long order) throws IOException {
    List<Path> files;
    try (Stream<Path> walk = Files.walk(planted)) {
      files = new ArrayList<>(walk.filter(Files::isRegularFile).sorted().toList());
    }
    Collections.shuffle(files, new Random(order));
    for (Path file : files) {
      Path target = root.resolve(planted.relativize(file).toString());
      Files.createDirectories(target.getParent());
      Files.copy(file, target);
    }
    Files.createDirectories(root.resolve(".git"));
    return root;
  }

  static String printed(Path tree, String... flags) throws IOException {
    Path index = tree.resolve(".hodos/index.json");
    String runs =
        run(tree, flags, "index")
            + run(tree, flags, "check", "--format", "json")
            + run(tree, flags, "advise", "--format", "json");
    return runs + (Files.exists(index) ? Files.readString(index) : "");
  }

  private static String run(Path tree, String[] flags, String... command) {
    List<String> args = new ArrayList<>(List.of(command));
    args.addAll(List.of(flags));
    args.add(tree.toString());
    StringWriter out = new StringWriter();
    StringWriter err = new StringWriter();
    int exit =
        Hodos.commandLine()
            .setOut(new PrintWriter(out))
            .setErr(new PrintWriter(err))
            .execute(args.toArray(String[]::new));
    return String.join(" ", command) + " exited " + exit + "\n" + out + err;
  }

  static Temporary temporary() throws IOException {
    return new Temporary(
        Files.createDirectories(
            Path.of(System.getProperty("java.io.tmpdir")).resolve("hodos-" + UUID.randomUUID())));
  }

  enum Edit {
    PAGE_TEXT {
      @Override
      void apply(Path root, Path picked) throws IOException {
        Files.writeString(picked, "\nA refund follows R2.\n", StandardOpenOption.APPEND);
      }
    },
    RENAME {
      @Override
      void apply(Path root, Path picked) throws IOException {
        Files.move(picked, picked.resolveSibling("moved-" + picked.getFileName()));
      }
    },
    DELETION {
      @Override
      void apply(Path root, Path picked) throws IOException {
        Files.delete(picked);
      }
    },
    AMBIGUITY {
      @Override
      void apply(Path root, Path picked) throws IOException {
        Files.writeString(
            root.resolve("shipping/02-rules.md"),
            "| R1 | A parcel is weighed once. |\n",
            StandardOpenOption.APPEND);
      }
    },
    LINK_TARGET {
      @Override
      void apply(Path root, Path picked) throws IOException {
        Files.write(root.resolve("diagram.png"), new byte[] {1});
      }
    },
    PROFILE {
      @Override
      void apply(Path root, Path picked) throws IOException {
        Path profile = root.resolve("profiles/custom/profile.yml");
        Files.writeString(
            profile, Files.readString(profile).replace("levels: [2, 3]", "levels: [2]"));
      }
    },
    CONFIGURATION {
      @Override
      void apply(Path root, Path picked) throws IOException {
        Files.writeString(
            root.resolve("hodos.yml"),
            "exempt:\n  - {path: billing/**, gates: [references], reason: a draft}\n",
            StandardOpenOption.APPEND);
      }
    },
    TYPE_NAME {
      @Override
      void apply(Path root, Path picked) throws IOException {
        Files.writeString(root.resolve("src/main/java/Order.java"), "class Invoice {}\n");
      }
    },
    LEAK_TERMS {
      @Override
      void apply(Path root, Path picked) throws IOException {
        Files.writeString(root.resolve("leak-terms.local.txt"), "refund\n");
      }
    };

    abstract void apply(Path root, Path picked) throws IOException;
  }

  enum Damage {
    CUT_SHORT {
      @Override
      byte[] damaged(byte[] entry) {
        return Arrays.copyOf(entry, entry.length - 1);
      }
    },
    ONE_BYTE_CHANGED {
      @Override
      byte[] damaged(byte[] entry) {
        byte[] changed = entry.clone();
        changed[entry.length / 2] ^= 1;
        return changed;
      }
    };

    abstract byte[] damaged(byte[] entry);
  }

  record Temporary(Path root) implements AutoCloseable {

    @Override
    public void close() throws IOException {
      List<Path> files;
      try (Stream<Path> walk = Files.walk(root)) {
        files = walk.sorted(Comparator.reverseOrder()).toList();
      }
      for (Path file : files) {
        Files.delete(file);
      }
    }
  }
}
