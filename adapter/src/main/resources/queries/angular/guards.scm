(object
  (pair
    key: (property_identifier) @key
    value: (array (identifier) @guard))
  (#match? @key "^can[A-Za-z]+$")) @route
