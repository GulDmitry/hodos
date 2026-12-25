; language: java
; kind: component
; id: class
; field.stereotype: stereotype
(class_declaration
  (modifiers
    (marker_annotation name: (identifier) @stereotype)
    (#match? @stereotype "^(Service|Repository|Component|RestController|Controller)$"))
  name: (identifier) @class)
