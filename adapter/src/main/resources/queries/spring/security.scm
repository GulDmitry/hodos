(method_declaration
  (modifiers
    (annotation
      name: (identifier) @security
      arguments: (annotation_argument_list (string_literal) @expression))
    (#match? @security "^(PreAuthorize|Secured|RolesAllowed)$"))) @decl
