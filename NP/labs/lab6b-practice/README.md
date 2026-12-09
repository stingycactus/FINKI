# Lab 6 B prep: cheat sheet, how Part B works, mock Part B

## 1. Cheat sheet: the 12 patterns

| # | Key line | Use it when / why |
|---|---|---|
| 1 | `map.computeIfAbsent(key, k -> new TreeSet<>()).add(x);` | One key holds **many** things (restaurant → dishes). Creates the empty collection only the first time and returns it, so you can chain `.add`. |
| 1b | `map.putIfAbsent(key, new ArrayList<>()); map.get(key).add(x);` | The aud's older style of 1. Works, but creates a new list on every call. |
| 2 | `new TreeSet<>(comparing(A).thenComparing(B).thenComparing(C))` | An always-sorted collection. **Trap:** if the comparator returns 0, the element is dropped as a "duplicate", so always add tiebreakers. |
| 3 | `toMap(keyFn, valueFn, Integer::sum, TreeMap::new)` | Each element gives **one** key→value. Arg 3 = what to do on a duplicate key (without it: `IllegalStateException`). Arg 4 = map type (sorted). |
| 4 | `.mapToInt(X::getN).sum()` / `.average().orElse(0)` / `.summaryStatistics()` | Maths on numbers. `average` is Optional because an empty stream has no average. Use `reduce` only when the spec demands it. |
| 5 | `.flatMap(x -> x.getList().stream()).max(comparing(...)).get()` | The single best element across nested lists. Returns an `Optional`: `.get()`, `.orElse(..)`, `.orElseThrow()`. To get a field: `.map(Dish::getName).orElse("none")`. |
| 6 | `joining(", ")`, `anyMatch(...)`, `findFirst()`, `toCollection(LinkedHashSet::new)` | One-line string list / yes-no question / lookup in a list / a Set that keeps sorted order. |
| 7 | `comparing(A, reverseOrder()).thenComparing(B)` vs `...thenComparing(B).reversed()` | First = only A descending (usually what you want). Second = **everything** flipped. |
| 8 | `groupingBy(key, TreeMap::new, counting())` / `partitioningBy(cond, ...)` | Group many elements per key and choose what each bucket becomes (`toList`, `counting` → **Long**, `summingInt`, `mapping`). partitioningBy = exactly 2 buckets, both always present. |
| 9 | `entrySet().stream().sorted(Map.Entry.<K,V>comparingByValue(reverseOrder()).thenComparing(Map.Entry.comparingByKey()))` | Top-N by value. A TreeMap only sorts by key. |
| 10 | `counts.merge(k, 1, Integer::sum)` / `getOrDefault(k, 0)` | Counters/accumulators; reading without getting `null`. |
| 11 | `if (bad) throw ...;` **then** store | A thrown exception stops the method, so invalid data is never saved. |
| 12 | `computeIfAbsent(k, x -> new LinkedList<>()).add(..)` + `.poll()` | A queue per key (waiting lists). `add` = back, `poll` = front. |

`toMap` vs `groupingBy`: `toMap(r, sold, Integer::sum)` and `groupingBy(r, summingInt(sold))` give the same result. Use toMap when each element gives one value per key (unique keys), and groupingBy when you're collecting many elements into a bucket.

---

## 2. How Part B relates to Part A (your labs 2–5)

| Lab | Part A | Part B added |
|---|---|---|
| 2 | Validator, `and`, `notNull`, `minLength` | `field(name, getter, validator)` (generic `Function`), `allOf(list)` that collects **all** errors, null checks → `IllegalArgumentException` |
| 3 | Store: products, parsing, sort, stats | **ratings** list on Product + extended line format, `printTopRated(n)` (4-key comparator, rank), `printCategoryReport` (`groupingBy(TreeMap::new, summarizingDouble)`), `filter(Predicate)` |
| 4 | Room bookings, overlaps, stats | `TimeSlot`, `getFreeSlots` (cursor algorithm), `findFirstFit` (`Optional`), `printRoomReport` (`groupingBy(room, TreeMap::new, toList())` + per-group stats), `filter(Predicate)` |
| 5 | Inventory / Feed with maps | `removeProduct` that keeps **every** map consistent, `changeCategory` (move between maps), `lowStock` → `Map<String, Set<String>>`, follow/unfollow (`Map<String, Set<String>>` both ways), `mutualFollowers` (set intersection), `trendingHashtags(n)`, `feedFor(user)` |

**The pattern, every time:**
1. "Continue on Part A, all existing behaviour must stay the same."
2. **A new piece of data** on an existing class (ratings, follows, a changeable category).
3. **Top-N** with a multi-key comparator and printed ranks.
4. **Per-group report** with `groupingBy(..., TreeMap::new, ...)` and count/sum/min/max/avg per group.
5. **`filter(Predicate<? super X>)`** with `null` → `IllegalArgumentException` (labs 3 **and** 4).
6. **Change/remove** something and keep all the maps consistent (lab 5).
7. Often one harder algorithmic method (free slots, allOf).

Lab 6 A clue: `MenuItem.category` is **never used** in Part A, and the spec says "if a dish's price changes later, orders keep the old price", but Part A has no way to change a price. Both are almost certainly for Part B.

---

## 3. Mock Part B: FINKI Food

All of these were added to a working Part A and run (full file: `src/FoodAppTest.java`, input: `src/mock_input.txt`). The only Part A addition needed: `Restaurant.getMenu()` returning `menu.values()`, and `MenuItem.getCategory()`.

### B1. `changePrice(restaurant, dish, newPrice)` – old orders keep the old price
```java
public void changePrice(String restaurant, String dish, int newPrice)
        throws UnknownRestaurantException, UnknownDishException {
    Restaurant r = restaurants.get(restaurant);
    if (r == null) throw new UnknownRestaurantException(restaurant);
    MenuItem old = r.getItem(dish);                                        // throws if the dish is unknown
    r.addItem(new MenuItem(old.getName(), old.getCategory(), newPrice));   // NEW object, replaces the old one
}
```
Why it works: old `OrderItem`s still point to the **old** `MenuItem` object. Don't add a `setPrice` to MenuItem, because that would change past orders too.

### B2. `boolean cancelOrder(int id)`
```java
public boolean cancelOrder(int id) {
    return orders.removeIf(o -> o.getId() == id);   // true if something was removed
}
```
Reports are computed from `orders`, so revenue, popular dishes and customers all update automatically.

### B3. `List<Order> filter(Predicate<? super Order> condition)`
```java
public List<Order> filter(Predicate<? super Order> condition) {
    if (condition == null) throw new IllegalArgumentException();
    return orders.stream()
            .filter(condition)
            .sorted(Comparator.comparing(Order::getId))
            .collect(Collectors.toList());     // a NEW list
}
// test class would call e.g. app.filter(o -> o.getCustomer().equals("ole"))
```

### B4. `printTopRestaurants(os, n)` – revenue desc, orders desc, name asc, with rank
```java
public void printTopRestaurants(OutputStream os, int n) {
    if (n < 1) throw new IllegalArgumentException();
    PrintWriter pw = new PrintWriter(os);
    Map<String, List<Order>> byRestaurant = orders.stream()
            .collect(Collectors.groupingBy(Order::getRestaurant));

    List<Map.Entry<String, List<Order>>> top = byRestaurant.entrySet().stream()
            .sorted(Comparator.comparing((Map.Entry<String, List<Order>> e) ->
                            e.getValue().stream().mapToInt(Order::getSubtotal).sum(), Comparator.reverseOrder())
                    .thenComparing(e -> e.getValue().size(), Comparator.reverseOrder())
                    .thenComparing(Map.Entry::getKey))
            .limit(n)
            .collect(Collectors.toList());

    int rank = 1;
    for (Map.Entry<String, List<Order>> e : top) {
        int revenue = e.getValue().stream().mapToInt(Order::getSubtotal).sum();
        pw.printf("%d. %s revenue: %d, orders: %d%n", rank++, e.getKey(), revenue, e.getValue().size());
    }
    pw.flush();
}
```
Why the type in the first lambda: in a chained comparator Java can't infer the element type, so you state it once.

### B5. `printCategoryReport(os)` – per dish category: count/sum/min/max/avg
```java
public void printCategoryReport(OutputStream os) {
    PrintWriter pw = new PrintWriter(os);
    Map<String, IntSummaryStatistics> byCategory = orders.stream()
            .flatMap(o -> o.getItems().stream())                     // all order lines
            .collect(Collectors.groupingBy(
                    oi -> oi.getItem().getCategory(),
                    TreeMap::new,
                    Collectors.summarizingInt(OrderItem::getTotal)));  // count, sum, min, max, avg in one go
    if (byCategory.isEmpty()) { pw.println("No orders"); pw.flush(); return; }
    byCategory.forEach((cat, st) -> pw.printf("%-8s lines: %d, revenue: %d, min: %d, max: %d, avg: %.2f%n",
            cat, st.getCount(), st.getSum(), st.getMin(), st.getMax(), st.getAverage()));
    pw.flush();
}
```
This is the same shape as lab 3 B's `printCategoryReport`.

### B6. `Map<String, String> favouriteDishes()` – each customer's most-ordered dish (tie → alphabetical)
```java
public Map<String, String> favouriteDishes() {
    Map<String, Map<String, Integer>> perCustomer = new TreeMap<>();       // customer -> (dish -> qty)
    for (Order o : orders) {
        for (OrderItem oi : o.getItems()) {
            perCustomer.computeIfAbsent(o.getCustomer(), k -> new HashMap<>())
                       .merge(oi.getItem().getName(), oi.getQuantity(), Integer::sum);
        }
    }
    Map<String, String> result = new TreeMap<>();
    perCustomer.forEach((customer, dishes) -> {
        String fav = dishes.entrySet().stream()
                .max(Map.Entry.<String, Integer>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey(Comparator.reverseOrder())))
                .map(Map.Entry::getKey)
                .get();
        result.put(customer, fav);
    });
    return result;
}
```
Why `reverseOrder()` on the key: with `max`, the "biggest" wins, so reversing the name makes the alphabetically **first** name win a tie.

### B7. `Map<String, Set<String>> customersByRestaurant()` – including restaurants with no orders
```java
public Map<String, Set<String>> customersByRestaurant() {
    Map<String, Set<String>> result = new TreeMap<>();
    for (String r : restaurants.keySet()) result.put(r, new TreeSet<>());   // empty set for everyone first
    for (Order o : orders) result.get(o.getRestaurant()).add(o.getCustomer());
    return result;
}
```

### B8. `Optional<MenuItem> mostExpensiveDish()` – across all restaurants
```java
public Optional<MenuItem> mostExpensiveDish() {
    return restaurants.values().stream()
            .flatMap(r -> r.getMenu().stream())              // every dish of every restaurant
            .max(Comparator.comparing(MenuItem::getPrice));
}
// just the price:
int maxPrice = restaurants.values().stream().flatMap(r -> r.getMenu().stream())
        .mapToInt(MenuItem::getPrice).max().orElse(0);
```

### B9. `printSummary(os)` – summaryStatistics + count + partitioningBy
```java
IntSummaryStatistics st = orders.stream().mapToInt(Order::getTotal).summaryStatistics();
long freeDelivery = orders.stream().filter(o -> o.getDeliveryFee() == 0).count();
Map<Boolean, Long> bigVsSmall = orders.stream()
        .collect(Collectors.partitioningBy(o -> o.getTotal() >= 700, Collectors.counting()));
pw.printf("orders: %d, total: %d, avg: %.2f, free delivery: %d, >=700: %d, <700: %d%n",
        st.getCount(), st.getSum(), st.getAverage(), freeDelivery, bigVsSmall.get(true), bigVsSmall.get(false));
```

### Test run (Part A example + `MENU;C;Steak;grill;1200`, a price change, and one more order)
Extra input:
```
MENU;C;Steak;grill;1200
PRICE;A;Soup;500
ORDER;7;nina;A;Soup:2
```
Output (Part B parts):
```
Placed: Order 7 | nina | A | 2 items | subtotal: 1000 | delivery: 0 | total: 1000
=== ORDERS ===
Order 7 | nina | A | 2 items | subtotal: 1000 | delivery: 0 | total: 1000
Order 5 | ole | B | 2 items | subtotal: 700 | delivery: 100 | total: 800
Order 1 | mila | A | 2 items | subtotal: 600 | delivery: 100 | total: 700     <- still old Soup price
...
=== TOP 2 ===
1. A revenue: 2300, orders: 4
2. B revenue: 1300, orders: 2
=== CATEGORIES ===
bakery   lines: 3, revenue: 800, min: 100, max: 400, avg: 266.67
soup     lines: 5, revenue: 2800, min: 300, max: 1000, avg: 560.00
=== FAVOURITES ===
mila: Soup
nina: Bread        <- tie Bread 3 / Soup 3, alphabetical wins
ole: Bread         <- 3-way tie
=== CUSTOMERS BY RESTAURANT ===
A: [mila, nina, ole]
B: [mila, ole]
C: []
Most expensive: Steak (1200)
=== SUMMARY ===
orders: 6, total: 4100, avg: 683.33, free delivery: 1, >=700: 5, <700: 1
=== FILTER ole ===
Order 5 | ole | B | ...
Order 6 | ole | A | ...
IllegalArgumentException          <- filter(null)
Cancel 6: true
Cancel 99: false
=== FILTER ole ===
Order 5 | ole | B | ...
```

**Most likely in the real Part B, in order:** B1 (price change), B5 (category report), B4 (top-N), B3 (filter), then one of B6/B7/B2.
