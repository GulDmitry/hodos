(object
  (pair
    key: (property_identifier) @key
    value: (arrow_function
      body: (call_expression
        function: (member_expression
          object: (call_expression function: (import) arguments: (arguments (string) @source))))))
  (#eq? @key "loadChildren")) @route
