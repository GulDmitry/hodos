# tasks Specification

## Purpose
Holds what a buyer can do in the shop, each task naming the operations and screens it passes.

## Requirements

### Requirement: A buyer places an order
A buyer SHALL place an order from a cart holding an item.
#### Scenario: Open a cart
- **WHEN** the buyer opens a cart with `POST /carts`
- **THEN** the cart is empty
#### Scenario: Add an item
- **WHEN** the buyer adds an item with `POST /carts/{id}/items`
- **THEN** the cart holds the item
#### Scenario: Place the order
- **GIVEN** the cart holds an item
- **WHEN** the buyer places the order with `POST /orders`
- **THEN** the order is listed by `GET /orders` and the page shows `order-placed`

### Requirement: A buyer sends an order to its supplier
A buyer SHALL send a placed order to its supplier; the supplier reads it outside the shop.
#### Scenario: Send the order
- **GIVEN** the order is placed
- **WHEN** the buyer sends it with `POST /orders/{id}/send`
- **THEN** the page shows `order-sent`

### Requirement: A buyer cancels an order
A buyer SHALL cancel an order not yet sent; a cancelled order cannot be restored.
#### Scenario: Cancel the order
- **GIVEN** the order is placed and not sent
- **WHEN** the buyer cancels it with `DELETE /orders/{id}`
- **THEN** `GET /orders` no longer lists it

### Requirement: An empty cart says so
The cart page SHALL say the cart is empty when it holds no item.
#### Scenario: No item
- **WHEN** the buyer opens the cart page holding no item
- **THEN** the page shows `cart-empty`
