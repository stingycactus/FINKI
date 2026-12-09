# Maps, Grouping and Reduce – FINKI Food

Implement **FINKI Food**, a simple food-ordering app. The app stores restaurants with their menus, accepts orders and prints reports about them.

The task focuses on maps (`Map`, `HashMap`, `TreeMap`, `LinkedHashMap`), the methods `computeIfAbsent` and `merge`, and the Stream API: `reduce`, `flatMap`, `Collectors.groupingBy`.

All prices are in denars and are integers (`int`).

## 1. Exceptions

Both are checked exceptions (they extend `Exception`):

- `UnknownRestaurantException(String restaurant)` – message: `Unknown restaurant: <restaurant>`;
- `UnknownDishException(String dish, String restaurant)` – message: `Unknown dish: <dish> in restaurant <restaurant>`.

## 2. Class `MenuItem`

One dish on the menu. It stores `String name`, `String category` and `int price`. It has the constructor `MenuItem(String name, String category, int price)` and the methods `getName()`, `getCategory()`, `getPrice()`.

## 3. Class `Restaurant`

Stores a name and a menu as `Map<String, MenuItem>` (the key is the dish name). Methods:

- the constructor `Restaurant(String name)` and `getName()`;
- `void addItem(MenuItem item)` – adds the dish to the menu. If a dish with the same name already exists, it is replaced by the new one;
- `MenuItem getItem(String dish) throws UnknownDishException` – returns the dish with the given name. If there is none, throws an exception.

## 4. Class `OrderItem`

One line of an order: `MenuItem item` and `int quantity`. It has the constructor `OrderItem(MenuItem item, int quantity)`, the methods `getItem()` and `getQuantity()`, and the method `int getTotal()`, which returns price × quantity.

## 5. Class `Order`

Stores `int id`, `String customer`, `String restaurant` (the restaurant's name) and `List<OrderItem> items`. It has the constructor `Order(int id, String customer, String restaurant, List<OrderItem> items)`, the corresponding getters, and:

- `int getSubtotal()` – the sum of `getTotal()` over all items. It must be computed with `reduce`;
- `int getItemCount()` – the sum of all item quantities, also with `reduce`;
- `int getDeliveryFee()` – `100` if subtotal < 1000, otherwise `0` (free delivery);
- `int getTotal()` – subtotal + deliveryFee;
- `toString()`:
  ```java
  String.format("Order %d | %s | %s | %d items | subtotal: %d | delivery: %d | total: %d", id, customer, restaurant, itemCount, subtotal, deliveryFee, total)
  ```

Order items keep a reference to the `MenuItem` object that was valid when the order was placed. If a dish's price changes later, orders already placed keep the old price.

## 6. Class `FoodApp`

Stores the restaurants in a `Map<String, Restaurant>` and the orders in a list. Implement:

- `void addMenuItem(String restaurant, String dish, String category, int price)` – adds a dish to the restaurant's menu. If the restaurant does not exist, it is created. Use `computeIfAbsent`.
- `Order placeOrder(int id, String customer, String restaurant, String itemsSpec) throws UnknownRestaurantException, UnknownDishException` – creates, stores and returns an order.
  - `itemsSpec` has the format `dish:quantity,dish:quantity,...`, e.g. `Kebapi:2,Coke:1`.
  - If the same dish appears more than once, the quantities are added up into a single item. Use a `LinkedHashMap` and `merge`, so the order of first appearance is kept.
  - If the restaurant or any dish does not exist, the matching exception is thrown and the order is **not** stored.
- `void printOrders(OutputStream os)` – prints all orders sorted by total (`getTotal`) descending, then by id ascending.
- `Map<String, Integer> revenueByRestaurant()` – returns a `TreeMap` with the revenue (sum of subtotal) of every restaurant, including restaurants without orders (with value 0). *Tip: first put 0 for all restaurants, then add with `merge(..., Integer::sum)`.*
- `Map<String, Integer> dishQuantities()` – returns a `TreeMap` with the total ordered quantity of each dish, by name. The same name in different restaurants counts as the same dish. *Tip: `flatMap` over the items, then `groupingBy(..., TreeMap::new, summingInt(...))`.*
- `void printPopularDishes(OutputStream os, int n)` – prints the first `n` dishes from `dishQuantities()`, sorted by quantity descending, then by name ascending. Format: `<dish>: <quantity>`.
- `void printCustomers(OutputStream os)` – for each customer, in alphabetical order, prints:
  ```java
  String.format("%s: %d orders, spent: %d, avg: %.2f%n", customer, orderCount, spent, average)
  ```
  Spent is the sum of `getTotal()` (computed with `reduce`), and the average is per order. Use `groupingBy(Order::getCustomer, TreeMap::new, toList())`.

In the printing methods, use a `PrintWriter` and call `flush()`, but **not** `close()`.

## 7. Test class

The `FoodAppTest` class is given. Each input line is one command with fields separated by `;`:

| Command | Description |
|---|---|
| `MENU;restaurant;dish;category;price` | `addMenuItem` |
| `ORDER;id;customer;restaurant;items` | `placeOrder`, prints the order or the exception message |
| `PRINT_ORDERS` | `printOrders` |
| `REVENUE` | `revenueByRestaurant` |
| `POPULAR;n` | `printPopularDishes` |
| `CUSTOMERS` | `printCustomers` |

## Example

Input:
```
MENU;A;Soup;soup;300
MENU;A;Bread;bakery;100
MENU;B;Soup;soup;300
MENU;B;Pie;bakery;400
ORDER;1;mila;A;Soup:2
ORDER;2;mila;B;Soup:2
ORDER;3;nina;A;Bread:3,Soup:1
ORDER;4;nina;B;Pie:1,Bread:1
ORDER;5;ole;B;Pie:1,Soup:1
ORDER;6;ole;A;Bread:1
PRINT_ORDERS
REVENUE
POPULAR;5
CUSTOMERS
```

Output:
```
Placed: Order 1 | mila | A | 2 items | subtotal: 600 | delivery: 100 | total: 700
Placed: Order 2 | mila | B | 2 items | subtotal: 600 | delivery: 100 | total: 700
Placed: Order 3 | nina | A | 4 items | subtotal: 600 | delivery: 100 | total: 700
Unknown dish: Bread in restaurant B
Placed: Order 5 | ole | B | 2 items | subtotal: 700 | delivery: 100 | total: 800
Placed: Order 6 | ole | A | 1 items | subtotal: 100 | delivery: 100 | total: 200
=== ORDERS ===
Order 5 | ole | B | 2 items | subtotal: 700 | delivery: 100 | total: 800
Order 1 | mila | A | 2 items | subtotal: 600 | delivery: 100 | total: 700
Order 2 | mila | B | 2 items | subtotal: 600 | delivery: 100 | total: 700
Order 3 | nina | A | 4 items | subtotal: 600 | delivery: 100 | total: 700
Order 6 | ole | A | 1 items | subtotal: 100 | delivery: 100 | total: 200
=== REVENUE ===
A: 1300
B: 1300
=== POPULAR 5 ===
Soup: 6
Bread: 4
Pie: 1
=== CUSTOMERS ===
mila: 2 orders, spent: 1400, avg: 700.00
nina: 1 orders, spent: 700, avg: 700.00
ole: 2 orders, spent: 1000, avg: 500.00
```
