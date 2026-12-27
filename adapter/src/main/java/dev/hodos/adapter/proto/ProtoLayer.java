package dev.hodos.adapter.proto;

import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorSet;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.DescriptorProtos.SourceCodeInfo.Location;
import com.google.protobuf.InvalidProtocolBufferException;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import dev.hodos.core.port.LayerSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class ProtoLayer implements LayerSource {

  public static final String ID = "proto";

  private static final String LAYER = "rpc";
  private static final Pattern METHOD = Pattern.compile("/(?:\\w+\\.)+\\w+/\\w+");
  private static final int SERVICE = 6;
  private static final int RPC = 2;
  private static final int ONE_LINE = 3;
  private static final int END_LINE = 2;

  private final SortedMap<String, byte[]> sets;

  public ProtoLayer(SortedMap<String, byte[]> sets) {
    this.sets = new TreeMap<>(sets);
  }

  @Override
  public Set<NodeKind> kinds() {
    return sets.isEmpty() ? Set.of() : Set.of(NodeKind.OPERATION);
  }

  @Override
  public Graph facts() {
    List<Node> nodes = new ArrayList<>();
    List<Diagnostic> diagnostics = new ArrayList<>();
    sets.forEach((file, bytes) -> {
      try {
        FileDescriptorSet.parseFrom(bytes).getFileList().forEach(proto -> rpcs(file, proto, nodes));
      } catch (InvalidProtocolBufferException e) {
        diagnostics.add(
            new Diagnostic(
                "parse-error", String.valueOf(e.getMessage()), List.of(new Span(file, 1, 1))));
      }
    });
    return new Graph(nodes, List.of(), diagnostics);
  }

  @Override
  public Optional<CanonicalId> named(String word) {
    return METHOD.matcher(word).matches() ? Optional.of(id(word)) : Optional.empty();
  }

  private static void rpcs(String file, FileDescriptorProto proto, List<Node> nodes) {
    Map<List<Integer>, Location> located =
        proto.getSourceCodeInfo().getLocationList().stream()
            .collect(
                Collectors.toMap(
                    location -> List.copyOf(location.getPathList()),
                    Function.identity(),
                    (first, _) -> first));
    IntStream.range(0, proto.getServiceCount())
        .forEach(service -> service(file, proto, service, located, nodes));
  }

  private static void service(
      String file,
      FileDescriptorProto proto,
      int service,
      Map<List<Integer>, Location> located,
      List<Node> nodes) {
    String prefix = proto.getPackage().isEmpty() ? "/" : "/" + proto.getPackage() + ".";
    ServiceDescriptorProto declared = proto.getService(service);
    IntStream.range(0, declared.getMethodCount())
        .mapToObj(rpc ->
            new Node(
                id(prefix + declared.getName() + "/" + declared.getMethod(rpc).getName()),
                NodeKind.OPERATION,
                LAYER,
                Optional.ofNullable(located.get(List.of(SERVICE, service, RPC, rpc)))
                    .map(location -> span(proto.getName(), location))
                    .orElseGet(() -> new Span(file, 1, 1))))
        .forEach(nodes::add);
  }

  private static Span span(String file, Location location) {
    int last = location.getSpanCount() == ONE_LINE ? 0 : END_LINE;
    return new Span(file, location.getSpan(0) + 1, location.getSpan(last) + 1);
  }

  private static CanonicalId id(String method) {
    return CanonicalId.namespaced("", NodeKind.OPERATION.label(), method);
  }
}
