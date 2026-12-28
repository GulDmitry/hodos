; needs: dispatch
(member_call_expression
  object: (_) @bus
  name: (name) @method
  arguments: (arguments . (argument (object_creation_expression (name) @address)))
  (#match? @bus "[bB]us")
  (#eq? @method "dispatch")) @decl
