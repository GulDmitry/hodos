; needs: Route
(class_declaration
  attributes: (attribute_list
    (attribute_group
      (attribute
        (name) @route
        parameters: (arguments . (argument [(string) (class_constant_access_expression)] @path)))))
  (#eq? @route "Route")) @decl
