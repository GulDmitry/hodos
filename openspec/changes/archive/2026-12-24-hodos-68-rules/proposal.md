# hodos-68-rules: a team's own rules run as SHACL shapes over the graph exported as RDF

## Why

Every team has a rule hodos will never ship, and a Java gate per team does not scale; SHACL is the standard notation
for such rules over a graph, and Jena runs it.

## What Changes

- The graph is exported as RDF: a node typed by its kind, each field a literal, each resolved edge a triple of its kind.
- The key `rules` names the globs of the shape files; `hodos check rules` reports each violation at its node.
- With no shape named, no RDF library class loads; a shape file that does not parse stops the run naming it.

## Impact

`consistency` spec: one requirement modified.
