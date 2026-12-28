# hodos-14: a field table maps each named field to a typed edge with its attributes

## Why

Decisions say what they replace and where they apply in a two-column table; as prose those relations are invisible to every gate.

## What Changes

- `FieldTables` reads each row of a field table whose field has an `edge`: the mention patterns find its ids, each resolved
  like a mention and given the field's edge kind and `attrs` as the edge's attributes. An edge carries `attributes`.
- An id bound to a node of a kind outside the field's `targets` gives no edge and one `field-target` diagnostic naming the
  field and the id.

## Impact

`profile` spec: one requirement modified. No command reads field tables yet.
