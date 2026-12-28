(method_invocation
  object: (method_invocation name: (identifier) @verb)
  name: (identifier) @uri
  arguments: (argument_list . (_) @address)
  (#eq? @uri "uri")
  (#match? @verb "^(get|post|put|delete|patch|head|options)$")) @decl
