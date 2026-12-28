# hodos-83-removed: message contracts and rpcs are read into the graph, and a removed requirement's contract is reported

## Why

A change that removes a requirement leaves its endpoint or message shipping, behaviour nobody owns; no single-layer
tool reads the change beside the contracts.

## What Changes

- An AsyncAPI layer reads the contracts of `layers.asyncapi` with Jackson into one message node per channel.
- A protobuf layer reads the descriptor sets of `layers.proto` with protobuf-java into one operation node per rpc.
- `hodos check removed` reports a contract node a requirement still specifies while a pending change removes it.

## Impact

`consistency` spec: one requirement modified.
