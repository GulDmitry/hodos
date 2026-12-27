package dev.hodos.adapter.config;

import dev.hodos.adapter.asyncapi.AsyncApiLayer;
import dev.hodos.adapter.bpmn.ProcessLayer;
import dev.hodos.adapter.graphql.SdlLayer;
import dev.hodos.adapter.i18n.CatalogLayer;
import dev.hodos.adapter.i18n.RouteInventory;
import dev.hodos.adapter.java.EntityLayer;
import dev.hodos.adapter.openapi.OpenApiLayer;
import dev.hodos.adapter.proto.ProtoLayer;
import dev.hodos.adapter.scip.ScipIndex;
import dev.hodos.adapter.sql.SqlLayer;
import java.util.Set;

final class LayerIds {

  private LayerIds() {}

  static Set<String> all() {
    return Set.of(
        OpenApiLayer.ID,
        SqlLayer.ID,
        EntityLayer.ID,
        AsyncApiLayer.ID,
        ProtoLayer.ID,
        SdlLayer.ID,
        ProcessLayer.ID,
        ScipIndex.ID,
        CatalogLayer.ID,
        RouteInventory.ID);
  }
}
