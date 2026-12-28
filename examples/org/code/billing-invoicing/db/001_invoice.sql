CREATE TABLE invoice (
  id BIGINT PRIMARY KEY,
  number VARCHAR(20) NOT NULL,
  total_cents INT NOT NULL,
  state VARCHAR(10) NOT NULL
);

CREATE TABLE payment (
  id BIGINT PRIMARY KEY,
  invoice_id BIGINT NOT NULL REFERENCES invoice (id),
  paid_cents INT NOT NULL
);
