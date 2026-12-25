# A buyer places an order
id: tasks#requirement:a-buyer-places-an-order

Preconditions:
- the cart holds an item

Steps:
1. POST /carts · write
   WHEN the buyer opens a cart with `POST /carts`
   THEN the cart is empty
2. POST /carts/{id}/items · write
   WHEN the buyer adds an item with `POST /carts/{id}/items`
   THEN the cart holds the item
3. POST /orders · write
   fallback: /orders (order-placed)
   WHEN the buyer places the order with `POST /orders`
   THEN the order is listed by `GET /orders` and the page shows `order-placed`
4. GET /orders · read
   fallback: /orders (order-placed)
   WHEN the buyer places the order with `POST /orders`
   THEN the order is listed by `GET /orders` and the page shows `order-placed`

Expected: the order is listed by `GET /orders` and the page shows `order-placed`
