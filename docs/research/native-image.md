# Native image: whether a GraalVM binary has a future

[← research](README.md)

Research checked 2026-12-25. Question: is GraalVM Native Image still a supported way to ship a Java command-line tool,
or should hodos ship the JVM distribution alone?

- V = read on the linked page on the check date.
- U = unverified, with what is missing.

| claim | source | state |
|-------|--------|-------|
| GraalVM for JDK 24 is the last GraalVM licensed and supported as part of Oracle's Java SE products; Native Image ends for Java SE customers | Oracle, [Detaching GraalVM from the Java Ecosystem Train](https://blogs.oracle.com/java/post/detaching-graalvm-from-the-java-ecosystem-train), Sept 2025 | U: the page refused automated fetch; read through [ADTmag](https://adtmag.com/Articles/2025/09/30/Oracle-shifts-GraalVM-focus-away-from-Java.aspx) 2025-09-30, InfoWorld and search snippets |
| Oracle moves Java startup work to OpenJDK's Project Leyden, which Native Image informed | the same blog, [inside.java](https://inside.java/2025/09/17/detaching-graalvm-java-ecosystem/) 2025-09-17 | U: snippets only |
| Native Image stays available as GraalVM Community Edition and under the GraalVM Free Terms | ADTmag 2025-09-30 | U: secondary source |
| GraalVM CE for JDK 25 builds hodos's binary on macOS arm64 | [measurements](../measurements.md) | V: built 2026-12-25, `25.6.5.1-graalce` |
| Red Hat Mandrel still ships a Native Image build | <https://github.com/graalvm/mandrel> | U: releases page not read |

What it means for hodos: the binary is a convenience on a toolchain whose vendor stepped back; the JVM distribution is
the deliverable ([0020](../decisions/0020-a-tag-releases-the-distribution-and-native-binaries-on-github.md)).
