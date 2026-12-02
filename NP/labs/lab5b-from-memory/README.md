# Lab 5b – Part B (from memory)

> Reconstructed from memory after the lab. Method names, return types and edge cases may differ from the original.

Continue working on your Part A solution. All existing functionality must keep its original behavior.

---

## Task 1: Inventory by category

Extend the classes `Product` and `Inventory` from Task 1 so the inventory can also be browsed and changed by category. The inventory must be able to find all products of a given category quickly. Choose appropriate collections.

### Changes in `Product`

- `public void setCategory(String category)` — sets the product's new category.

### New methods in `Inventory`

- `public boolean removeProduct(String id)` — removes the product with the given ID from the inventory and returns `true`. If there is no such product, it returns `false`. After the removal the product must not appear in any method's result, including the category-based ones.
- `public boolean changeCategory(String id, String newCategory)` — moves the product with the given ID to `newCategory` and updates the product's own category. Returns `true`, or `false` if there is no such product. Moving a product to the category it is already in changes nothing and returns `true`.
- `public Map<String, Set<String>> lowStock(int threshold)` — returns, for each category, the IDs of its products whose quantity is less than `threshold`. The categories and the IDs are in alphabetical order. Categories with no such products are not included.

Every collection the methods return is new: if the caller changes it, the inventory does not change.

---

## Task 2: Following

Extend the class `Feed` from Task 2 so users can follow each other. A user does not need to have any posts to follow or be followed. Choose appropriate collections.

### New methods in `Feed`

- `public boolean follow(String user, String target)` — `user` starts following `target` and the method returns `true`. If `user` already follows `target`, nothing changes and it returns `false`. A user cannot follow themselves; in that case it returns `false`.
- `public boolean unfollow(String user, String target)` — `user` stops following `target` and the method returns `true`. If `user` was not following `target`, it returns `false`.
- `public Set<String> getFollowing(String user)` — returns the users that `user` follows, in alphabetical order. If there are none, returns an empty set.
- `public Set<String> getFollowers(String user)` — returns the users who follow `user`, in alphabetical order. If there are none, returns an empty set.
- `public Set<String> mutualFollowers(String user)` — returns the users who follow `user` and whom `user` follows back, in alphabetical order.
- `public List<String> trendingHashtags(int n)` — returns the `n` hashtags that appear in the most posts, sorted by number of posts descending; hashtags with the same number of posts are in alphabetical order. If there are fewer than `n` hashtags, returns all of them.
- `public List<Post> feedFor(String user)` — returns the posts written by the users that `user` follows, sorted by post ID. If `user` follows nobody, returns an empty list.

Every collection the methods return is new: if the caller changes it, the feed does not change.
