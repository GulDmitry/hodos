; needs: Route
(method_declaration
  attributes: (attribute_list
    (attribute_group
      (attribute
        (name) @route
        parameters: (arguments . (argument [(string) (class_constant_access_expression)] @path)))))
  (#eq? @route "Route")) @decl

(method_declaration
  attributes: (attribute_list
    (attribute_group
      (attribute
        (name) @route
        parameters: (arguments
          (argument
            name: (name) @key
            (array_creation_expression (array_element_initializer (string) @method)))))))
  (#eq? @route "Route")
  (#eq? @key "methods")) @decl
