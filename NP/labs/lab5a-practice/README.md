# NP prep: Maps (next lab)

**The lab:** not known yet. Maps were just covered, so this README drills the map syntax and patterns from the auds.

**Based on:**
- **Aud 5 (Maps)**: Healthy Meals, Airports, Payroll System, Car map (`atodorovska/np-code-2025`, `class5`)
- **Class 7 code**: `BookCollection`, `HealthyMealsSolution` (`groupingBy`, `counting`, `averagingDouble`, `partitioningBy`, `max(comparingByValue)`)
- **Lecture NP26-07 Collections2**: `Set` operations (`addAll`/`retainAll`/`removeAll`), `HashSet` vs `TreeSet`, `HashMap` vs `TreeMap`

Each section names where it comes from. The aud code uses `.toList()` (Java 16+). Use `Collectors.toList()` like in your labs, since it works on any version.

The exercises build one practice project, `WatchLog` (who watched which show for how long). Each exercise adds a method to it.

**Workflow:** one file `WatchLogTest.java` in IntelliJ. Run → Edit Configurations → **Redirect input from** a file with the input below (or paste the input into the console and press Ctrl+D).

---


## 1.0 Setup: `Watch` and the test class

**Exercise (setup):**

In class `Watch` implement:
- fields `String user`, `String show`, `String genre`, `int minutes`, a constructor taking all four, and getters.
- `public static Watch create(String line)`: takes a line `user;show;genre;minutes`, splits it on `;`, trims each part and returns a new `Watch`.
- `public String toString()`: returns `show(minutes)`, e.g. `Dark(50)`.

In class `WatchLog` implement:
- a field `private List<Watch> watches = new ArrayList<>();`
- `public void readWatches(InputStream is)`: reads every non-blank line with a `BufferedReader`, creates a `Watch` from it and adds it to `watches`.

Test class: copy it as is, and uncomment each section's lines as you finish that section:
```java
public class WatchLogTest {
    public static void main(String[] args) {
        WatchLog log = new WatchLog();
        log.readWatches(System.in);
        // System.out.println("=== 1.1 ==="); System.out.println(log.getGenreByShow());
        // System.out.println(log.genreOf("Dark")); System.out.println(log.genreOf("Lost"));
        // System.out.println("=== 1.2 ==="); System.out.println(log.watchesByUser());
        // System.out.println("=== 1.3 ==="); System.out.println(log.sortedWatchesByUser());
        // System.out.println("=== 1.4 ==="); System.out.println(log.minutesPerUser()); System.out.println(log.watchCountPerShow());
        // System.out.println("=== 1.5 ==="); log.printTopUsers(System.out);
        // System.out.println("=== 1.6 ==="); System.out.println(log.mostWatchedShow().orElse("none"));
        // System.out.println(new WatchLog().mostWatchedShow().orElse("none"));
        // System.out.println("=== 1.7 ==="); System.out.println(log.countByGenre());
        // System.out.println(log.avgMinutesByGenre()); System.out.println(log.heavyViewers(100));
        // System.out.println("=== 1.8 ==="); System.out.println(log.showsPerUser());
        // System.out.println(log.commonShows("ana", "bojan")); System.out.println(log.onlyFirst("ana", "bojan"));
        // System.out.println(log.allShows("mila", "zoran"));
        // System.out.println("=== 1.9 ===");
        // System.out.println(log.printByUsers(System.out, new HashSet<>(Arrays.asList("ana", "zoran", "petar"))).keySet());
    }
}
```

Input (use it for every section):
```
ana;Dark;thriller;50
bojan;Friends;comedy;25
ana;Friends;comedy;25
mila;Dark;thriller;55
bojan;Dark;thriller;45
ana;Office;comedy;22
mila;Chernobyl;drama;60
bojan;Friends;comedy;24
zoran;Chernobyl;drama;60
ana;Dark;thriller;48
zoran;Office;comedy;34
```

## 1.1 Map basics: `put`, `get`, `getOrDefault`, `HashMap` vs `TreeMap` (lecture slides 62-71, Airports)

- A map stores **key → value** pairs, and each key appears only once. `put` with an existing key **overwrites** the value and returns the old one.
- `get(key)` returns `null` if the key is missing. Asking with a *value* (`get("thriller")`) also gives `null`, because only keys are looked up.
- `getOrDefault(key, def)` returns `def` instead of `null`.
- **`HashMap`** has no order (the order can even change). **`TreeMap`** keeps keys sorted (String A→Z, numbers ascending, dates oldest first). Airports uses `new TreeMap<>()` for airports keyed by code.
- Airports checks `if (flights != null)` after `get`. That's the aud way to handle a missing key.

```java
Map<String, String> genreByShow = new TreeMap<>();
genreByShow.put("Dark", "thriller");
genreByShow.get("Dark");                       // "thriller"
genreByShow.getOrDefault("Lost", "unknown");   // "unknown"
```

**Exercise:**
1. In class `WatchLog` add a field `private Map<String, String> genreByShow = new TreeMap<>();`. In `readWatches`, also `put` each watch's show → genre.
2. Implement `public Map<String, String> getGenreByShow()`: returns the map.
3. Implement `public String genreOf(String show)`: takes a show title and returns its genre, or `"unknown"` if the show was never watched.
```
=== 1.1 ===
{Chernobyl=drama, Dark=thriller, Friends=comedy, Office=comedy}
thriller
unknown
```
4. **Break it:** change the field to `new HashMap<>()` and run again. The order is now "random" (`{Office=comedy, Chernobyl=drama, ...}`). Switch back.

## 1.2 Key → list: `computeIfAbsent` (Airports `addFlight`, Car map `groupByManufacturer`)

- `computeIfAbsent(key, k -> new ArrayList<>())`: if the key is missing, it creates the value with the lambda and stores it. Either way it **returns the value stored in the map**, so you can chain `.add(x)`.
- `k` is the key and goes unused. The lambda only runs when the key is new.
- The key is whatever you group by, taken from the current item.
- `putIfAbsent` returns `null` for a new key, so you can't chain `.add` onto it. That version needs two lines: `putIfAbsent(...)` then `get(key).add(x)`.

```java
map.computeIfAbsent(w.getUser(), k -> new ArrayList<>()).add(w);
```

**Exercise:**
1. In class `WatchLog` implement `public Map<String, List<Watch>> watchesByUser()`: returns a `TreeMap` from each user to their watches. Users (keys) are sorted A→Z by the `TreeMap`; each user's list keeps the watches in input order.
```
=== 1.2 ===
{ana=[Dark(50), Friends(25), Office(22), Dark(48)], bojan=[Friends(25), Dark(45), Friends(24)], mila=[Dark(55), Chernobyl(60)], zoran=[Chernobyl(60), Office(34)]}
```

## 1.3 Key → always-sorted set: `TreeSet` inside a map (Airports: "insert in the correct position, no `sort()`")

- Airports keeps `Map<String, Set<Flight>>` with `new TreeSet<>()` as the value. The set sorts itself on every `add`.
- `new TreeSet<>()` uses the class's `compareTo`. `new TreeSet<>(comparator)` uses your own order. `Watch` has no `compareTo`, so you have to pass a comparator.
- **Trap:** a `TreeSet` drops elements that its comparator says are **equal** (compare returns 0). Always end the comparator with a tie-breaker.

```java
Comparator<Watch> cmp = Comparator.comparing(Watch::getMinutes, Comparator.reverseOrder())
        .thenComparing(Watch::getShow);
map.computeIfAbsent(w.getUser(), k -> new TreeSet<>(cmp)).add(w);
```

**Exercise:**
1. In class `WatchLog` implement `public Map<String, Set<Watch>> sortedWatchesByUser()`: returns a `TreeMap` from each user to their watches, kept sorted by minutes **descending**, ties by show title.
```
=== 1.3 ===
{ana=[Dark(50), Dark(48), Friends(25), Office(22)], bojan=[Dark(45), Friends(25), Friends(24)], mila=[Chernobyl(60), Dark(55)], zoran=[Chernobyl(60), Office(34)]}
```
2. **Break it:** use `new TreeSet<>(Comparator.comparing(Watch::getShow))`. ana loses `Dark(48)` and bojan loses `Friends(24)`, because "same show" now counts as a duplicate.

## 1.4 Sum / count per key: `containsKey` + `put`, then `merge` (Payroll `totalPayPerEmployee`)

- Payroll first writes it the long way (if the key is missing, put; otherwise get + add + put), then uses `merge`.
- `merge(key, value, Integer::sum)`: if the key is new, it stores `value`. Otherwise it stores `old + value`. `Integer::sum` is short for `(old, nw) -> old + nw`.
- The same idea with `getOrDefault`: `map.put(k, map.getOrDefault(k, 0) + value);`

**Exercise:**
1. In class `WatchLog` implement `public Map<String, Integer> minutesPerUser()`: returns a `TreeMap` from each user to their total minutes. Use `merge`.
2. Implement `public Map<String, Integer> watchCountPerShow()`: returns a `TreeMap` from each show to how many times it was watched. Write it the aud way, with `containsKey` / `put` / `get`.
```
=== 1.4 ===
{ana=145, bojan=94, mila=115, zoran=94}
{Chernobyl=2, Dark=4, Friends=3, Office=2}
```

## 1.5 Sorting by value: stream the `entrySet()` (Healthy Meals; class 7 `evaluate4`)

- A map can only sort itself by **key** (`TreeMap`). To sort by **value**, stream `map.entrySet()`. Each element is a `Map.Entry` with `getKey()` and `getValue()`.
- The aud writes `sorted(Map.Entry.<Long, Long>comparingByKey().reversed())`. The `<K, V>` before the method name is **required** when you chain `.reversed()` or `.thenComparing`, because Java can't work out the types without it.
- A lambda works with no generics at all: `(a, b) -> { int c = b.getValue().compareTo(a.getValue()); if (c == 0) c = a.getKey().compareTo(b.getKey()); return c; }`. Swapping `a` and `b` gives descending order.

```java
map.entrySet().stream()
   .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
           .thenComparing(Map.Entry.comparingByKey()))
   .forEach(e -> pw.printf("%s: %d min%n", e.getKey(), e.getValue()));
```

**Exercise:**
1. In class `WatchLog` implement `public void printTopUsers(OutputStream os)`: prints every user as `user: N min`, sorted by total minutes descending, ties by name ascending. Use a `PrintWriter` and `flush()` (don't close it).
```
=== 1.5 ===
ana: 145 min
mila: 115 min
bojan: 94 min
zoran: 94 min
```
2. Write it once with `comparingByValue()` and once with the lambda. Both must print the same.

## 1.6 Max entry + `Optional` (class 7 `evaluate5_mostPopularHealthyMeal`)

- `entrySet().stream().max(Map.Entry.comparingByValue())` returns an `Optional<Map.Entry<K, V>>`. It's empty if the map is empty.
- `.map(Map.Entry::getKey)` turns it into an `Optional<K>`. The caller then uses `.orElse("none")`, or `isPresent()`/`get()` like the aud.

**Exercise:**
1. In class `WatchLog` implement `public Optional<String> mostWatchedShow()`: returns the show with the most watches (use `watchCountPerShow()`), or `Optional.empty()` if there are no watches.
```
=== 1.6 ===
Dark
none
```
(The second line comes from an empty `new WatchLog()`.)

## 1.7 `Collectors.groupingBy` and friends (class 7 `BookCollection`, `HealthyMealsSolution`)

| Goal | Collector |
|---|---|
| key → list, sorted keys | `groupingBy(Watch::getGenre, TreeMap::new, Collectors.toList())` |
| key → count (`Long`) | `groupingBy(f, TreeMap::new, Collectors.counting())` |
| key → average (`Double`) | `groupingBy(f, TreeMap::new, Collectors.averagingDouble(Watch::getMinutes))` |
| true/false → two lists | `partitioningBy(predicate)` gives `Map<Boolean, List<T>>` |
| key → list of one field | `..., Collectors.mapping(Map.Entry::getKey, Collectors.toList())` |

- Without `TreeMap::new` you get a `HashMap`, so the print order isn't guaranteed.
- `counting()` gives `Long`, not `Integer`.

**Exercise:**
1. In class `WatchLog` implement `public Map<String, Long> countByGenre()`: returns genre → number of watches, keys sorted.
2. Implement `public Map<String, Double> avgMinutesByGenre()`: returns genre → average minutes, keys sorted.
3. Implement `public Map<Boolean, List<String>> heavyViewers(int limit)`: takes a minute limit and returns `true` → users with total minutes ≥ `limit`, `false` → the rest. Use `minutesPerUser().entrySet().stream()` with `partitioningBy` and `mapping`.
```
=== 1.7 ===
{comedy=5, drama=2, thriller=4}
{comedy=26.0, drama=60.0, thriller=49.5}
{false=[bojan, zoran], true=[ana, mila]}
```

## 1.8 Sets: unique values and set operations (lecture slides 37-59)

- A `Set` holds no duplicates (`add` returns `false` for one). `TreeSet` keeps it sorted; `HashSet` has no order.
- **Union:** `a.addAll(b)`. **Intersection:** `a.retainAll(b)`. **Difference:** `a.removeAll(b)`. All three **change `a`**, so copy it first: `Set<String> r = new TreeSet<>(a);`. Otherwise you damage the set inside your map.

**Exercise:**
1. In class `WatchLog` implement `public Map<String, Set<String>> showsPerUser()`: returns user → the distinct shows they watched, sorted (`computeIfAbsent` + `TreeSet`).
2. Implement `public Set<String> commonShows(String u1, String u2)`: returns the shows both users watched.
3. Implement `public Set<String> onlyFirst(String u1, String u2)`: returns the shows `u1` watched and `u2` didn't.
4. Implement `public Set<String> allShows(String u1, String u2)`: returns the shows either of them watched.
   For an unknown user, use an empty set (`getOrDefault(u, new TreeSet<>())`).
```
=== 1.8 ===
{ana=[Dark, Friends, Office], bojan=[Dark, Friends], mila=[Chernobyl, Dark], zoran=[Chernobyl, Office]}
[Dark, Friends]
[Office]
[Chernobyl, Dark, Office]
```
5. **Break it:** in `commonShows`, call `retainAll` directly on `showsPerUser().get(u1)` without copying it first. It still works here only because `showsPerUser()` builds a new map each time. If the map were a field, ana's shows would be permanently cut down.

## 1.9 The task gives you the keys (Payroll `printEmployeesByLevels`)

- The method receives a `Set<String>` of keys. Loop over **that set**, not over the data. Keys that aren't in the set never get in; requested keys with no data get an empty collection.
- Payroll returns `Map<String, Collection<Employee>>`. `Collection` accepts a `List` or a `Set`. Copy the return type exactly from the spec, or the test class won't compile.
- **Aud bug to know about:** the posted Payroll solution skips a level with no employees (`if (set != null)`) and returns a `HashMap` (unordered). Check what your spec says about empty keys.

**Exercise:**
1. In class `WatchLog` implement `public Map<String, Collection<Watch>> printByUsers(OutputStream os, Set<String> users)`: for each user in `users`, collects their watches sorted by minutes descending, ties by show (an empty list if they have none). Prints `user: [watches]` per user in alphabetical order and returns the map (a `TreeMap`).
```
=== 1.9 ===
ana: [Dark(50), Dark(48), Friends(25), Office(22)]
petar: []
zoran: [Chernobyl(60), Office(34)]
[ana, petar, zoran]
```

---

Sources: [NP_2025 aud 5 (Maps)](https://finki-mk.github.io/NP_2025/en/5.html), [atodorovska/np-code-2025](https://github.com/atodorovska/np-code-2025) (`class5`, `class7`), lecture NP26-07 Collections2.
