package dev.hodos.cli.compose;

import dev.hodos.adapter.asyncapi.AsyncApiLayer;
import dev.hodos.adapter.bpmn.ProcessLayer;
import dev.hodos.adapter.filesystem.MountedTree;
import dev.hodos.adapter.filesystem.TreeFiles;
import dev.hodos.adapter.graphql.SdlLayer;
import dev.hodos.adapter.i18n.CatalogLayer;
import dev.hodos.adapter.i18n.RouteInventory;
import dev.hodos.adapter.java.EntityLayer;
import dev.hodos.adapter.openapi.OpenApiLayer;
import dev.hodos.adapter.proto.ProtoLayer;
import dev.hodos.adapter.sql.SqlLayer;
import dev.hodos.adapter.structurizr.OrganizationLayer;
import dev.hodos.core.config.Configuration;
import dev.hodos.core.port.LayerSource;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class DocumentLayers {

  private DocumentLayers() {}

  static List<LayerSource> of(Path root, Configuration read, MountedTree mounted) {
    TreeFiles files = new TreeFiles(root);
    List<LayerSource> layers = new ArrayList<>(CodeFactLayers.of(mounted));
    layers.addAll(
        List.of(
            new OpenApiLayer(files.texts(read.layers().globs(OpenApiLayer.ID))),
            new SqlLayer(files.texts(read.layers().globs(SqlLayer.ID))),
            new EntityLayer(files.texts(read.layers().globs(EntityLayer.ID))),
            new AsyncApiLayer(files.texts(read.layers().globs(AsyncApiLayer.ID))),
            new ProtoLayer(files.bytes(read.layers().globs(ProtoLayer.ID))),
            new SdlLayer(files.texts(read.layers().globs(SdlLayer.ID))),
            new ProcessLayer(files.texts(read.layers().globs(ProcessLayer.ID))),
            new CatalogLayer(
                files.texts(read.layers().globs(CatalogLayer.ID)), read.layers().concepts()),
            new RouteInventory(files.texts(read.layers().globs(RouteInventory.ID))),
            OrganizationLayer.of(root, read.org(), mounted.mounted())));
    return layers;
  }
}
