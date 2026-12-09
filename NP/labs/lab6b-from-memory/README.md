# Lab 6b – Part B (from memory)

> Reconstructed from memory after the lab. Method names, return types, tie-break rules and edge cases may differ from the original. The parts marked *(guess)* are the least certain.

Continue working on your Part A solution (FINKI Food). All existing functionality must keep its original behavior.

In this part, **no method prints anything**: every method returns its result, and the test class does the printing.

---

## 1. Generic class `MapUtils`

Implement a utility class `MapUtils` with generic static methods for working with maps whose values can be compared.

- `public static <K extends Comparable<K>, V extends Comparable<V>> Map<K, V> sortByValue(Map<K, V> map)` *(guess: exact name)* – returns a **new map** with the same entries, ordered by **value descending**, and entries with equal values by **key ascending**. The returned map keeps that order when iterated (e.g. a `LinkedHashMap`). The original map is not changed.

---

## 2. New methods in `FoodApp`

- `Optional<String> favouriteRestaurant(String customer)` – returns the restaurant the customer has ordered from **most often** (number of orders). On a tie, the restaurant whose name comes first alphabetically. If the customer has no orders, returns `Optional.empty()`.

- `Map<String, Map<String, Integer>> categoryResults()` – for each restaurant (outer key, alphabetical), returns a map from dish **category** (inner key, alphabetical) to the total ordered quantity *(or revenue – guess)* of dishes in that category at that restaurant. Restaurants without orders *(guess: are / are not)* included. Use `TreeMap` for both levels.

- `bestOrders` *(guess: name and exact meaning)* – returns, for each customer (alphabetical), their best order, i.e. the order with the largest total (`getTotal`). On equal totals, the order with the smaller id. Likely signature: `Map<String, Order> bestOrders()`.

Every collection the methods return is new: if the caller changes it, the app does not change.

---

## Notes (what I remember about the solution shape)

- `categoryResults` is a nested map: `restaurant -> (category -> Integer)`, built e.g. with `computeIfAbsent(restaurant, k -> new TreeMap<>()).merge(category, qty, Integer::sum)`, or `groupingBy(Order::getRestaurant, TreeMap::new, ...)` with a nested `groupingBy(category, TreeMap::new, summingInt(...))`.
- `favouriteRestaurant` is "count orders per restaurant for this customer, then take the one with the most (or `Optional.empty()` if there is none)".
- The `MapUtils` order (value desc, key asc) is the same comparator as `printPopularDishes` from Part A:
  `Map.Entry.<K, V>comparingByValue(Comparator.reverseOrder()).thenComparing(Map.Entry.comparingByKey())`.
