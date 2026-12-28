; needs: route
(array_element_initializer
  (string (string_content) @name)
  (array_creation_expression
    (array_element_initializer
      (string (string_content) @options)
      (array_creation_expression
        (array_element_initializer
          (string (string_content) @key)
          [(string) (class_constant_access_expression)] @path))))
  (#eq? @options "options")
  (#eq? @key "route")) @entry

(return_statement
  (array_creation_expression
    (array_element_initializer
      (string (string_content) @options)
      (array_creation_expression
        (array_element_initializer
          (string (string_content) @key)
          [(string) (class_constant_access_expression)] @path))))
  @entry
  (#eq? @options "options")
  (#eq? @key "route"))
