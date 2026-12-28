# A buyer sends an order to its supplier
id: tasks#requirement:a-buyer-sends-an-order-to-its-supplier

Preconditions:
- the order is placed

Steps:
1. POST /orders/{id}/send · outward · confirm: human
   fallback: /orders (order-sent)
   WHEN the buyer sends it with `POST /orders/{id}/send`
   THEN the page shows `order-sent`

Expected: the page shows `order-sent`
