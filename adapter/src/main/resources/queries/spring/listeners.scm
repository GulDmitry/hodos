(method_declaration
  (modifiers
    (annotation
      name: (identifier) @listener
      arguments: (annotation_argument_list
        (element_value_pair key: (identifier) @key value: (_) @address)))
    (#match? @listener "^(Rabbit|Jms|Kafka|Sqs)Listener$")
    (#match? @key "^(queues|queue|destination|topics|queueNames)$"))) @decl

(method_declaration
  (modifiers
    (annotation
      name: (identifier) @sender
      arguments: (annotation_argument_list . (_) @address))
    (#eq? @sender "SendTo"))) @decl
