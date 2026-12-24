package dev.hodos.adapter.proto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.google.protobuf.DescriptorProtos.FileDescriptorProto;
import com.google.protobuf.DescriptorProtos.FileDescriptorSet;
import com.google.protobuf.DescriptorProtos.MethodDescriptorProto;
import com.google.protobuf.DescriptorProtos.ServiceDescriptorProto;
import com.google.protobuf.DescriptorProtos.SourceCodeInfo;
import com.google.protobuf.DescriptorProtos.SourceCodeInfo.Location;
import dev.hodos.core.graph.CanonicalId;
import dev.hodos.core.graph.Diagnostic;
import dev.hodos.core.graph.Graph;
import dev.hodos.core.graph.Node;
import dev.hodos.core.graph.NodeKind;
import dev.hodos.core.graph.Span;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;

class ProtoLayerTest {

  @Test
  void declaredRpcGivesOneOperationNodeAtItsSourceLines() {
    byte[] set =
        FileDescriptorSet.newBuilder()
            .addFile(
                FileDescriptorProto.newBuilder()
                    .setName("shop/v1/orders.proto")
                    .setPackage("shop.v1")
                    .addService(
                        ServiceDescriptorProto.newBuilder()
                            .setName("Orders")
                            .addMethod(MethodDescriptorProto.newBuilder().setName("Place"))
                            .addMethod(MethodDescriptorProto.newBuilder().setName("Cancel")))
                    .setSourceCodeInfo(
                        SourceCodeInfo.newBuilder()
                            .addLocation(
                                Location.newBuilder()
                                    .addAllPath(List.of(6, 0))
                                    .addAllSpan(List.of(4, 0, 9, 1)))
                            .addLocation(
                                Location.newBuilder()
                                    .addAllPath(List.of(6, 0, 2, 0))
                                    .addAllSpan(List.of(5, 2, 60)))
                            .addLocation(
                                Location.newBuilder()
                                    .addAllPath(List.of(6, 0, 2, 1))
                                    .addAllSpan(List.of(6, 2, 8, 3)))))
            .build()
            .toByteArray();
    ProtoLayer layer = new ProtoLayer(new TreeMap<>(Map.of("api/shop.binpb", set)));

    Graph facts = layer.facts();

    assertThat(facts.nodes())
        .containsExactly(
            new Node(
                new CanonicalId("#operation:/shop.v1.Orders/Cancel"),
                NodeKind.OPERATION,
                "rpc",
                new Span("shop/v1/orders.proto", 7, 9)),
            new Node(
                new CanonicalId("#operation:/shop.v1.Orders/Place"),
                NodeKind.OPERATION,
                "rpc",
                new Span("shop/v1/orders.proto", 6, 6)));
    assertThat(facts.diagnostics()).isEmpty();
    assertThat(layer.kinds()).containsExactly(NodeKind.OPERATION);
  }

  @Test
  void rpcOfAnUnpackagedSetWithoutSourceInfoIsPlacedAtTheSetsFirstLine() {
    byte[] set =
        FileDescriptorSet.newBuilder()
            .addFile(
                FileDescriptorProto.newBuilder()
                    .setName("orders.proto")
                    .addService(
                        ServiceDescriptorProto.newBuilder()
                            .setName("Orders")
                            .addMethod(MethodDescriptorProto.newBuilder().setName("Place"))))
            .build()
            .toByteArray();

    assertThat(new ProtoLayer(new TreeMap<>(Map.of("api/shop.binpb", set))).facts().nodes())
        .containsExactly(
            new Node(
                new CanonicalId("#operation:/Orders/Place"),
                NodeKind.OPERATION,
                "rpc",
                new Span("api/shop.binpb", 1, 1)));
  }

  @Test
  void grpcMethodPathNamesItsOperationAndPlainPathNamesNone() {
    ProtoLayer layer = new ProtoLayer(new TreeMap<>());

    assertThat(layer.named("/shop.v1.Orders/Place"))
        .contains(new CanonicalId("#operation:/shop.v1.Orders/Place"));
    assertThat(layer.named("/orders/place")).isEqualTo(Optional.empty());
  }

  @Test
  void setThatDoesNotParseGivesParseDiagnosticNamingTheFile() {
    ProtoLayer layer =
        new ProtoLayer(
            new TreeMap<>(
                Map.of("api/shop.binpb", "not a descriptor".getBytes(StandardCharsets.UTF_8))));

    assertThat(layer.facts().diagnostics())
        .extracting(Diagnostic::code, diagnostic -> diagnostic.spans().getFirst().file())
        .containsExactly(tuple("parse-error", "api/shop.binpb"));
  }
}
