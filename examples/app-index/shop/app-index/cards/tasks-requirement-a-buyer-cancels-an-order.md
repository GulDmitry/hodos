# A buyer cancels an order
id: tasks#requirement:a-buyer-cancels-an-order

Preconditions:
- the order is placed and not sent

Steps:
1. DELETE /orders/{id} · irreversible · confirm: human
   WHEN the buyer cancels it with `DELETE /orders/{id}`
   THEN `GET /orders` no longer lists it
2. GET /orders · read
   WHEN the buyer cancels it with `DELETE /orders/{id}`
   THEN `GET /orders` no longer lists it

Expected: `GET /orders` no longer lists it
