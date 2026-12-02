# NP prep: Lab 5b (mock Part B)

**Prediction:** every b-lab so far extended its a-lab (4b added free slots, first fit, a report and `filter` on top of 4a). So 5b will most likely extend **Task 2 (`Post` / `Feed`)** the way aud 6's **Chatbot** is built: objects that hold their own collections (map → object → set), errors as checked exceptions, `flatMap` across the nested data, "for each X, the best Y", and multi-key reports. If it extends `Inventory` instead, the same patterns apply.

**Based on:** lab 4a→4b, lab 5a tasks 1–2, aud 5 (Maps), MK aud 6 (Chatbot, `class6/ChatbotTest2.java`). Things the auds don't show are marked **not in auds**.

Part 1 covers the Chatbot syntax; each section ends by pointing at the mock method that uses it. Part 2 is the mock lab, which you build on top of your own `Lab5Task2.java` (copy it into this folder). No solution included.

**Workflow:** like the real lab, there's no given `main`. Put a temporary `main` at the bottom of `Feed` that runs the usage example from Part 2, then delete it before you submit.

---

# 1. Concepts

## 1.1 Objects that hold collections, and returning copies (Chatbot `Session`, lab 5a)

- In Chatbot, `Session` keeps its interactions in a `TreeSet` sorted by timestamps, and `User` keeps its sessions in a `HashMap`. The map lives **inside the object**, and the outer class keeps a map of those objects.
- Pick the collection by what the field has to do: kept sorted → `TreeSet<>(cmp)`, unique users → `Set<String>`, look up by id → `Map`.
- `Set.add` returns `false` if the element is already there, so "like only once" is a one-liner: `return likes.add(user);`
- "Every collection returned is new": return a **copy**, e.g. `new ArrayList<>(comments)` or `new TreeSet<>(tags)`. Returning the field itself lets the caller `clear()` your data.
- Trap (also in the posted Chatbot solution): a `TreeSet` drops elements its comparator calls equal, so two comments with the same timestamp lose one. End the comparator with an id.

```java
private Set<Comment> comments = new TreeSet<>(Comparator.comparing(Comment::getTimestamp).thenComparing(Comment::getId));
public List<Comment> getComments() { return new ArrayList<>(comments); }
```

**Used in:** `Comment`, and `Post.addComment` / `getComments` / `addLike` / `getLikes`.

## 1.2 Reaching into nested data, and failing with an exception (Chatbot `addInteraction`)

- Chatbot finds the user in the outer map, then the session inside the user, then adds to the session's set. Each step is a `get` on the level above.
- Chatbot creates users and sessions on first use with `putIfAbsent` + `get`. The `computeIfAbsent` version returns the object, so you can chain the call:
  ```java
  users.computeIfAbsent(userId, k -> new User(userId)).addInteraction(sessionId, interaction);
  ```
- If something has to already exist (here, the post), don't let `get` return `null` and crash later. Write a small helper that throws your checked exception, and reuse it in every method:

```java
private Post getOrThrow(String postId) throws PostNotFoundException {
    Post p = posts.get(postId);
    if (p == null) throw new PostNotFoundException(postId);
    return p;
}
```

**Used in:** `comment`, `like`, `printThread`.

## 1.3 `flatMap` across the nested data (Chatbot `User.longestProcessingTimeInteractions`)

- `flatMap(x -> x.getList().stream())` turns "a stream of objects, each holding a collection" into one stream of the items inside. It's a nested loop in stream form.
- Chatbot uses it to go from a user's sessions to all of that user's interactions: `sessions.values().stream().flatMap(s -> s.getInteractions().stream())`.
- Filter **before** `flatMap` if you only want some of the outer objects (e.g. one author's posts).

```java
posts.values().stream()
     .filter(p -> p.getAuthor().equals(author))
     .flatMap(p -> p.getComments().stream())      // Stream<Post> → Stream<Comment>
     .map(Comment::getAuthor)
```

**Used in:** `activityPerUser` (count posts, then `flatMap` + `merge` for comments) and `commentersOf`.

## 1.4 "The best one", and "the best one for each X" (Chatbot `mostExpensiveInteractions`)

- `stream().max(cmp)` / `min(cmp)` gives an `Optional<T>`, which is empty if there's nothing. `Collections.max(list, cmp)` gives the element itself but **throws** on an empty list.
- **Tie-break on max:** you want the *smaller* id to win, so on equal values the smaller id has to count as "bigger". That means a **reversed** id: `.thenComparing(Post::getId, Comparator.reverseOrder())`.
- **For each X:** group first (`computeIfAbsent` into a `TreeMap<String, List<Post>>`), then loop over the groups and take the max of each. That's exactly what Chatbot's per-user methods do.
- **not in auds:** the stream version is `groupingBy(Post::getAuthor, TreeMap::new, Collectors.collectingAndThen(Collectors.maxBy(cmp), o -> o.get().getId()))`.

```java
Comparator<Post> byLikes = Comparator.comparing(Post::getLikes)
        .thenComparing(Post::getId, Comparator.reverseOrder());
Optional<Post> best = posts.values().stream().max(byLikes);
```

**Used in:** `mostLikedPost` and `mostDiscussedPostPerAuthor`.

## 1.5 Multi-key sort with mixed directions: the `.reversed()` trap (Chatbot `printUserDetails` bug)

- `.reversed()` reverses **the whole comparator built so far**. In the posted Chatbot solution, the `.reversed()` comes after `thenComparing`, so it flips both keys.
- To make only one key descending, reverse that key on its own, or give it `Comparator.reverseOrder()`:

```java
Comparator.comparing((Post p) -> p.getComments().size()).reversed()        // 1st key desc
        .thenComparing(Comparator.comparing(Post::getLikes).reversed())   // 2nd key desc
        .thenComparing(Post::getId)                                       // 3rd key asc
```

- `(Post p) ->` needs the type because the lambda is followed by a chain (`.reversed()`). A method reference like `Post::getLikes` doesn't.

**Used in:** `printUserReport`.

## 1.6 Totals: `mapToInt` / `mapToDouble` / `mapToLong` + `sum`, and `Math.ceil` (Chatbot `printSessionDetails`)

- Chatbot adds up tokens, price and time with `mapToInt(...).sum()`, `mapToDouble(...).sum()` and `mapToLong(...).sum()`. That's simpler than `Collectors.summingX` when you want one number, not one per group.
- Chatbot counts tokens as `ceil(length / 4.0)`. The `4.0` matters: `length / 4` is integer division and has already rounded down before `ceil` runs. `Math.ceil` returns a `double`, so cast it: `(int) Math.ceil(text.length() / 4.0)`.

```java
int totalLikes = list.stream().mapToInt(Post::getLikes).sum();
```

**Used in:** the `Total:` line of `printUserReport`.

---

# 2. Mock lab: Part B – comments and likes

Continue working on your Part A solution. All existing functionality must keep its original behavior.

1. **`PostNotFoundException(String id)`** (checked): message `Post <id> not found`.
2. **Class `Comment`**: `public Comment(String id, String author, String text, long timestamp)`, getters `getId()`, `getAuthor()`, `getText()`, `getTimestamp()`, and `toString()` → `String.format("[%d] %s: %s", timestamp, author, text)`, e.g. `[90] elena: Same here`.
3. **New methods in `Post`:**
   - `public void addComment(Comment comment)`: adds the comment. Comments are kept sorted by timestamp ascending, ties by comment ID (no `sort()`).
   - `public List<Comment> getComments()`: returns a **new** list of the comments in that order.
   - `public boolean addLike(String user)`: the user likes the post. Returns `true`, or `false` if this user already liked it (counted once).
   - `public int getLikes()`: the number of distinct users who liked the post.
4. **New methods in `Feed`:**
   - `public void comment(String postId, String commentId, String author, String text, long timestamp) throws PostNotFoundException`: adds a comment to the post.
   - `public boolean like(String postId, String user) throws PostNotFoundException`: likes the post. Returns what `addLike` returns.
   - `public void printThread(OutputStream os, String postId) throws PostNotFoundException`: prints the post (`toString`), then each comment on its own line, indented by two spaces.
   - `public Map<String, Integer> activityPerUser()`: for every user, the number of posts they wrote plus the number of comments they wrote (on any post). Users in alphabetical order.
   - `public Optional<Post> mostLikedPost()`: the post with the most likes; on a tie, the smaller ID. Empty if there are no posts.
   - `public Map<String, String> mostDiscussedPostPerAuthor()`: for every author, the ID of their post with the most comments; on a tie, the smaller ID. Authors in alphabetical order.
   - `public void printUserReport(OutputStream os, String user)`: the user's posts, sorted by number of comments **descending**, then likes **descending**, then ID ascending, one line each: `"%s comments: %d likes: %d%n"`. Then `"Total: %d posts, %d comments, %d likes%n"`. If the user has no posts, print only `No posts`.
   - `public Set<String> commentersOf(String author)`: the users who commented on any of `author`'s posts, excluding `author` themselves, in alphabetical order.

**Usage example 1:**
```java
Feed feed = new Feed();
feed.addPost(new Post("p1", "ana", "Learning #Java and #Collections"));
feed.addPost(new Post("p2", "marko", "#java is fun"));
feed.addPost(new Post("p3", "ana", "Coffee time"));
feed.addPost(new Post("p4", "ana", "Weekend #java"));
feed.comment("p1", "c1", "marko", "Nice!", 100);
feed.comment("p1", "c2", "elena", "Same here", 90);
feed.comment("p2", "c3", "ana", "Agreed", 120);
feed.comment("p1", "c4", "ana", "Thanks", 90);
try {
    feed.comment("p9", "c5", "ana", "Hi", 130);
} catch (PostNotFoundException e) {
    System.out.println(e.getMessage());
}
System.out.println(feed.like("p2", "ana"));
System.out.println(feed.like("p2", "ana"));
feed.like("p2", "elena");
feed.like("p1", "marko");
feed.like("p3", "marko");
feed.like("p3", "elena");
feed.like("p4", "elena");
feed.printThread(System.out, "p1");
feed.findById("p1").getComments().clear();
System.out.println(feed.findById("p1").getComments().size());
System.out.println(feed.activityPerUser());
System.out.println(feed.mostLikedPost().get());
System.out.println(feed.mostDiscussedPostPerAuthor());
feed.printUserReport(System.out, "ana");
System.out.println(feed.commentersOf("ana"));
```
**Output 1:**
```
Post p9 not found
true
false
p1 @ana: Learning #Java and #Collections
  [90] elena: Same here
  [90] ana: Thanks
  [100] marko: Nice!
3
{ana=5, elena=1, marko=2}
p2 @marko: #java is fun
{ana=p1, marko=p2}
p1 comments: 3 likes: 1
p3 comments: 0 likes: 2
p4 comments: 0 likes: 1
Total: 3 posts, 3 comments, 4 likes
[elena, marko]
```
Things to check: c2 and c4 share timestamp 90 and both stay (ordered by ID). `3` after `clear()` proves `getComments` returns a copy. p2 and p3 both have 2 likes, and p2 wins on the smaller ID. ana's 5 = 3 posts + 2 comments.

**Usage example 2 (empty feed and ties):**
```java
Feed feed = new Feed();
System.out.println(feed.mostLikedPost().isPresent());
System.out.println(feed.activityPerUser());
System.out.println(feed.commentersOf("ana"));
feed.printUserReport(System.out, "ana");
try {
    feed.printThread(System.out, "p1");
} catch (PostNotFoundException e) {
    System.out.println(e.getMessage());
}
feed.addPost(new Post("p7", "ivan", "a"));
feed.addPost(new Post("p5", "ivan", "b"));
feed.addPost(new Post("p6", "ivan", "c"));
feed.like("p7", "x");
feed.like("p6", "y");
System.out.println(feed.mostLikedPost().get().getId());
System.out.println(feed.mostDiscussedPostPerAuthor());
feed.printUserReport(System.out, "ivan");
```
**Output 2:**
```
false
{}
[]
No posts
Post p1 not found
p6
{ivan=p5}
p6 comments: 0 likes: 1
p7 comments: 0 likes: 1
p5 comments: 0 likes: 0
Total: 3 posts, 0 comments, 2 likes
```

**Build order:** exception + `Comment` → `Post` fields and methods (1.1) → `getOrThrow` + `comment` / `like` / `printThread` (1.2) → `activityPerUser` + `commentersOf` (1.3) → `mostLikedPost` + `mostDiscussedPostPerAuthor` (1.4) → `printUserReport` (1.5, 1.6). Run both examples after each step.

**Common mistakes:**
| Symptom | Cause | Fix |
|---|---|---|
| Only 2 comments under p1 | comparator by timestamp only, so c2/c4 tie and one is dropped | `.thenComparing(Comment::getId)` |
| `0` instead of `3` after `clear()` | `getComments()` returns the field itself | `return new ArrayList<>(comments);` |
| `NullPointerException` on `p9` | `posts.get(id)` used without a check | `getOrThrow` that throws `PostNotFoundException` |
| p3 instead of p2 as most liked | id tie-break not reversed inside `max` | `.thenComparing(Post::getId, Comparator.reverseOrder())` |
| ivan's report prints p7 before p6 | `.reversed()` at the end of the whole chain also flips the id | reverse each descending key on its own (1.5) |
| `NoSuchElementException` in example 2 | `Collections.max` or `.get()` on an empty collection | `stream().max(...)` → `Optional` |
| ana's activity is 3, not 5 | only posts counted, comments forgotten | add a `flatMap` over comments, or a second loop |
| `Total:` printed after `No posts` | no early `return` | print `No posts` and return |

---

Sources: [MK aud 6 (Chatbot)](https://finki-mk.github.io/NP_2025/mk/6.html), [aud 5 (Maps)](https://finki-mk.github.io/NP_2025/en/5.html), [atodorovska/np-code-2025](https://github.com/atodorovska/np-code-2025) (`class5`, `class6`).
