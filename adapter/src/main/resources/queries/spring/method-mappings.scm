(method_declaration
  (modifiers
    (marker_annotation name: (identifier) @mapping)
    (#match? @mapping "^(Get|Post|Put|Delete|Patch|Request)Mapping$"))) @decl

(method_declaration
  (modifiers
    (annotation
      name: (identifier) @mapping
      arguments: (annotation_argument_list . [(string_literal) (identifier) (field_access)] @path))
    (#match? @mapping "^(Get|Post|Put|Delete|Patch|Request)Mapping$"))) @decl

(method_declaration
  (modifiers
    (annotation
      name: (identifier) @mapping
      arguments: (annotation_argument_list
        (element_value_pair key: (identifier) @key value: (_) @path)))
    (#match? @mapping "^(Get|Post|Put|Delete|Patch|Request)Mapping$"))) @decl
