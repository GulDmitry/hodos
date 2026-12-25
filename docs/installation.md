# Installation

[← README.md](../README.md)

From a release: [README.md](../README.md#install). From source:

You need JDK 25 and git.

```sh
git clone https://github.com/GulDmitry/hodos.git
cd hodos
./gradlew :cli:installDist
cli/build/install/hodos/bin/hodos --help
```

With a GraalVM JDK 25 as `GRAALVM_HOME`, `./gradlew :cli:nativeCompile` builds `cli/build/native/nativeCompile/hodos`, a
binary that needs no Java; `./gradlew :cli:nativeSmokeTest` compares it with the JVM build. The binary is experimental
and may be dropped: on macOS arm64 it builds in about five minutes, weighs 76 MiB, starts in about 30 ms against the
JVM's second, and checks every fixture as the JVM does ([measurements](measurements.md)).

## Completion

The distribution holds `completions/hodos.bash` and `completions/hodos.zsh` beside `bin/`; they equal what `hodos
completion bash` and `hodos completion zsh` print. Source one from the shell's startup file:

```sh
source <(hodos completion bash)
source <(hodos completion zsh)
```

Take the line of your shell. The zsh script runs through `bashcompinit`, so source it and do not place it on `fpath`.
Reference: [usage](usage.md#help-colour-and-hodos-completion).
