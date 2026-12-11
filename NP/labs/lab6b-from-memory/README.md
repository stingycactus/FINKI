# Lab 6b – Part B: FINKI Food (advanced maps and collectors)

In this part you will extend the FINKI Food app you implemented in Part A with more advanced map and collector operations: nested grouping, `partitioningBy`, `maxBy`, `toMap` with a merge function, `Optional`, and generic methods.

**Important:** Continue working on your Part A solution. All existing functionality must preserve its original behavior.

---

## 1. Generic class `MapUtils`

Implement the static generic method:

```java
public static <K extends Comparable<? super K>, V extends Comparable<? super V>>
List<Map.Entry<K, V>> topEntries(Map<K, V> map, int n)
```

The method returns at most `n` entries (`Map.Entry`) of the map, sorted by **value descending**, and by **key ascending** for equal values. If `map` is `null` or `n < 0`, throw `IllegalArgumentException`. The method must work for any comparable types `K` and `V`, not only `String` and `Integer`.

---

## 2. New methods in `FoodApp`

- `Map<String, Map<String, Integer>> categoryRevenue()` – for each restaurant that has orders, the revenue per dish category (sum of `OrderItem.getTotal()`). Both the outer and the inner map are `TreeMap`s. The category is taken from the item's `MenuItem`, i.e. the one valid when the order was placed.
  *Tip:* nested `Collectors.groupingBy`. Since the restaurant name is in `Order` and the category is in `OrderItem`, use `flatMap` to build pairs (e.g. `new AbstractMap.SimpleEntry<>(order.getRestaurant(), item)`).

- `Map<Boolean, List<Order>> partitionByFreeDelivery()` – splits the orders into those with free delivery (`true`) and those with paid delivery (`false`). Use `Collectors.partitioningBy`.

- `Map<String, Order> bestOrderPerRestaurant()` – for each restaurant (`TreeMap`), returns the order with the highest total (`getTotal`). On equal totals, the order with the lower id is chosen.
  *Tip:* `groupingBy` with `collectingAndThen(maxBy(...), Optional::get)`.

- `Map<String, Integer> spendingByCustomer()` – a `TreeMap` with the total spent (sum of `getTotal`) per customer. Use `Collectors.toMap` with the merge function `Integer::sum`.

- `Optional<String> favoriteRestaurant(String customer)` – the restaurant where the customer spent the most. This is the sum of **subtotal** (without delivery) of their orders in that restaurant. On a tie, the alphabetically first restaurant is chosen. If the customer has no orders, return `Optional.empty()`.
