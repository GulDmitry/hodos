; needs: Column
(property_declaration
  attributes: (attribute_list
    (attribute_group
      (attribute
        (qualified_name (name) @column)
        parameters: (arguments (argument name: (name) @key (_) @value)))))
  (#eq? @column "Column")) @decl
