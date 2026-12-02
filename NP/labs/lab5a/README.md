# Lab 5a – Task 1: Product / Inventory

## Class `Product`

Implement the class `Product` for a single product in a store. Each product has a unique ID, a name, a category, a price (in denars) and a stock quantity. The class must have the following constructor and methods:

- `public Product(String id, String name, String category, int price, int quantity)` — creates a product with the given data.
- `getId()`, `getName()`, `getCategory()`, `getPrice()`, `getQuantity()` — return the product's ID, name, category, price and quantity.
- `public void setQuantity(int quantity)` — sets the product's new stock quantity.
- `public String toString()` — returns a description of the product in the format `ID name [category] price xquantity`, for example `P1 Milk [dairy] 60 x5`.

## Class `Inventory`

Implement the class `Inventory` for the inventory of a store. The class stores a collection of products and must find a product by its ID quickly. Every collection the methods return is new: if the caller changes it, the inventory does not change. The class must have the following methods:

- `public boolean addProduct(Product product)` — adds the product to the inventory and returns `true`. If the inventory already has a product with the same ID, nothing changes and it returns `false`.
- `public Product findById(String id)` — returns the product with the given ID, or `null` if there is none.
- `public int size()` — returns the number of products in the inventory.
- `public boolean addStock(String id, int amount)` — increases the product's quantity by `amount` and returns `true`. If there is no such product, it returns `false`.
- `public boolean removeStock(String id, int amount)` — decreases the product's quantity by `amount` and returns `true`. If there is no such product or not enough stock, nothing changes and it returns `false`. The product stays in the inventory when its quantity drops to 0.
- `public Set<String> getCategories()` — returns all categories of the products in the inventory, without duplicates, in alphabetical order.
- `public Set<String> getOutOfStock()` — returns the IDs of the products that are out of stock (quantity 0), in alphabetical order.
- `public Map<String, Integer> quantityByCategory()` — returns, for each category, the total quantity of its products. The categories are in alphabetical order.
- `public int totalValue()` — returns the total value of the inventory, that is, the sum of price × quantity over all products.

## Usage example

The code below shows how the classes are used (the testing system does something similar).

```java
Inventory inventory = new Inventory();
inventory.addProduct(new Product("P1", "Milk", "dairy", 60, 5));
inventory.addProduct(new Product("P2", "Bread", "bakery", 40, 10));
inventory.addProduct(new Product("P3", "Yogurt", "dairy", 50, 0));
System.out.println(inventory.addProduct(new Product("P1", "Cheese", "dairy", 300, 2)));
System.out.println(inventory.removeStock("P2", 3));
System.out.println(inventory.removeStock("P2", 30));
System.out.println(inventory.findById("P2"));
System.out.println(inventory.findById("P9"));
System.out.println(inventory.getCategories());
System.out.println(inventory.getOutOfStock());
System.out.println(inventory.quantityByCategory());
System.out.println(inventory.totalValue());
```

Output:

```
false
true
false
P2 Bread [bakery] 40 x7
null
[bakery, dairy]
[P3]
{bakery=7, dairy=5}
580
```

## Submission

Submit the file `Lab5Task1.java` with the classes `Product` and `Inventory`. Do not write a `main` method — the testing system has its own `main` that calls your classes.

---

# Lab 5a – Task 2: Post / Feed

## Class `Post`

Implement the class `Post` for a single post on a social network. Each post has a unique ID, an author and a text. The text can contain hashtags, words that start with `#`, for example `#Java`. The class must have the following constructor and methods:

- `public Post(String id, String author, String text)` — creates a post with the given data.
- `getId()`, `getAuthor()`, `getText()` — return the post's ID, author and text.
- `public Set<String> getHashtags()` — returns the hashtags that appear in the text: without the `#` sign, in lowercase, without duplicates and in alphabetical order. `#Java`, `#java` and `#JAVA` are the same hashtag `java`, and a lone `#` is not a hashtag. If the caller changes the returned set, the post does not change.
- `public String toString()` — returns a description of the post in the format `ID @author: text`, for example `p1 @ana: Learning #Java today`.

## Class `Feed`

Implement the class `Feed` for the feed of a social network. The class stores a collection of posts and must find a post by its ID quickly. Every collection the methods return is new: if the caller changes it, the feed does not change. The class must have the following methods:

- `public boolean addPost(Post post)` — adds the post to the feed and returns `true`. If a post with the same ID already exists, nothing changes and it returns `false`.
- `public Post findById(String id)` — returns the post with the given ID, or `null` if there is none.
- `public boolean removePost(String id)` — removes the post with the given ID and returns `true`. If there is no such post, it returns `false`.
- `public int size()` — returns the number of posts in the feed.
- `public Set<String> getAuthors()` — returns all authors who have at least one post, without duplicates, in alphabetical order.
- `public Set<String> postsBy(String author)` — returns the IDs of the given author's posts, in alphabetical order.
- `public Map<String, Integer> tagCounts()` — returns, for each hashtag, the number of posts it appears in. The hashtags are in alphabetical order.
- `public Set<String> postsWithTag(String tag)` — returns the IDs of the posts that contain the given hashtag, in alphabetical order. The hashtag is given without `#`, and letter case does not matter: `postsWithTag("JAVA")` finds the posts with `#java`.

## Usage example

The code below shows how the classes are used (the testing system does something similar).

```java
Feed feed = new Feed();
feed.addPost(new Post("p1", "ana", "Learning #Java and #Collections"));
feed.addPost(new Post("p2", "marko", "#java is fun"));
feed.addPost(new Post("p3", "ana", "Coffee time"));
System.out.println(feed.addPost(new Post("p1", "elena", "Hello")));
System.out.println(feed.findById("p1").getHashtags());
System.out.println(feed.getAuthors());
System.out.println(feed.postsBy("ana"));
System.out.println(feed.tagCounts());
System.out.println(feed.postsWithTag("JAVA"));
System.out.println(feed.removePost("p2"));
System.out.println(feed.tagCounts());
```

Output:

```
false
[collections, java]
[ana, marko]
[p1, p3]
{collections=1, java=2}
[p1, p2]
true
{collections=1, java=1}
```

## Submission

Submit the file `Lab5Task2.java` with the classes `Post` and `Feed`. Do not write a `main` method — the testing system has its own `main` that calls your classes.
