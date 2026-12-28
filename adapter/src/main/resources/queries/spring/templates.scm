(method_invocation
  object: [(identifier) @template (field_access field: (identifier) @template)]
  name: (identifier) @method
  arguments: (argument_list . (_) @address)
  (#match? @template "(Kafka|Rabbit|Jms|Sqs)Template$|^(kafka|rabbit|jms|sqs)Template$")
  (#match? @method "^(send|sendDefault|convertAndSend|convertSendAndReceive)$")) @decl
