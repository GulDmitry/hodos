CREATE TABLE orders (
  id BIGINT PRIMARY KEY,
  status VARCHAR(8) CHECK (status IN ('open', 'paid', 'closed'))
);
