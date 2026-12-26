; needs: AsMessageHandler
(class_declaration
  attributes: (attribute_list (attribute_group (attribute (name) @attribute)))
  body: (declaration_list
    (method_declaration
      name: (name) @method
      parameters: (formal_parameters . (simple_parameter type: (named_type (name) @address)))))
  (#eq? @attribute "AsMessageHandler")
  (#eq? @method "__invoke")) @decl

(method_declaration
  attributes: (attribute_list (attribute_group (attribute (name) @attribute)))
  parameters: (formal_parameters . (simple_parameter type: (named_type (name) @address)))
  (#eq? @attribute "AsMessageHandler")) @decl
