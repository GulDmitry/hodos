(class_declaration
  (modifiers
    (annotation
      name: (identifier) @mapping
      arguments: (annotation_argument_list . [(string_literal) (identifier) (field_access)] @path))
    (#eq? @mapping "RequestMapping"))) @decl

(class_declaration
  (modifiers
    (annotation
      name: (identifier) @mapping
      arguments: (annotation_argument_list
        (element_value_pair key: (identifier) @key value: (_) @path)))
    (#eq? @mapping "RequestMapping")
    (#match? @key "^(value|path)$"))) @decl
