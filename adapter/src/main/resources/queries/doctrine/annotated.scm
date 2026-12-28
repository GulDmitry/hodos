; needs: Entity|Document
((comment) @doc
  .
  (class_declaration name: (name) @class) @decl
  (#match? @doc "@(ORM\\\\|ODM\\\\)?(Entity|Document|EmbeddedDocument)\\b"))
