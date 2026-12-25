(interface_declaration
  (modifiers
    (annotation name: (identifier) @client)
    (#eq? @client "FeignClient"))) @decl

(interface_declaration
  (modifiers
    (annotation
      name: (identifier) @client
      arguments: (annotation_argument_list
        (element_value_pair key: (identifier) @key value: (_) @path)))
    (#eq? @client "FeignClient")
    (#eq? @key "path"))) @decl
