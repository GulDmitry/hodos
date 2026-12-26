; needs: lient|ttp
(member_call_expression
  object: (_) @client
  name: (name) @method
  arguments: (arguments . (argument (_) @verb) . (argument (_) @address))
  (#match? @client "[cC]lient|[hH]ttp")
  (#eq? @method "request")) @decl

(member_call_expression
  object: (_) @client
  name: (name) @verb
  arguments: (arguments . (argument (_) @address))
  (#match? @client "[cC]lient|[hH]ttp")
  (#match? @verb "^(get|post|put|delete|patch|head|options)$")) @decl
