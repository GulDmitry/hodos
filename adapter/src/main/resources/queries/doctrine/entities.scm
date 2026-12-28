; needs: Entity|Document
(class_declaration
  attributes: (attribute_list
    (attribute_group
      (attribute
        (qualified_name prefix: (namespace_name (name) @store) (name) @attribute))))
  name: (name) @class
  (#match? @attribute "^(Entity|Document|EmbeddedDocument)$")) @decl
