package dev.hodos.adapter.profile.mention;

import dev.hodos.adapter.profile.node.Built;
import dev.hodos.core.profile.FieldRule;
import dev.hodos.core.tree.Row;

record FieldRow(Built owner, Row row, FieldRule field) {}
