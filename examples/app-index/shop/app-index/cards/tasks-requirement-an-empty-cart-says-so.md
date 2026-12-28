# An empty cart says so
id: tasks#requirement:an-empty-cart-says-so

Steps:
1. /cart · write · expect cart-empty
   WHEN the buyer opens the cart page holding no item
   THEN the page shows `cart-empty`

Expected: the page shows `cart-empty`
