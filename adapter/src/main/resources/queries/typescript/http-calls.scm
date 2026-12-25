(call_expression
  function: (member_expression
    object: (_) @client
    property: (property_identifier) @verb)
  arguments: (arguments . (_) @address)
  (#match? @client "[hH]ttp")
  (#match? @verb "^(get|post|put|delete|patch|head|options)$")) @decl
