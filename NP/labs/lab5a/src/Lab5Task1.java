import java.util.*;
import java.util.stream.Collectors;

class Product {
    // TODO: fields for the product's data
    private String id;
    private String name;
    private String category;
    private int price;
    private int quantity;

    public Product(String id, String name, String category, int price, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return String.format("%s %s [%s] %d x%d", id, name, category, price, quantity);
    }
}

class Inventory {
    // TODO: choose a collection for the products
    Map<String, Product> products = new TreeMap<>();

    public boolean addProduct(Product product) {
        if (!products.containsKey(product.getId())) {
            products.put(product.getId(), product);
            return true;
        }
        return false;
    }

    public Product findById(String id) {
        if (!products.containsKey(id)) {
            return null;
        }
        return products.get(id);
    }

    public int size() {
        return products.size();
    }

    public boolean addStock(String id, int amount) {
        if (!products.containsKey(id)) {
            return false;
        }
        Product p = products.get(id);
        p.setQuantity(p.getQuantity() + amount);
        return true;
    }

    public boolean removeStock(String id, int amount) {
        if (!products.containsKey(id)) {
            return false;
        }
        Product p = products.get(id);
        if (p.getQuantity() < amount) {
            return false;
        }
        p.setQuantity(p.getQuantity() - amount);
        return true;
    }

    public Set<String> getCategories() {
        return products.values().stream().map(Product::getCategory).collect(Collectors.toCollection(TreeSet::new));
    }

    public Set<String> getOutOfStock() {
        return products.values().stream().filter(p -> p.getQuantity() == 0)
                .map(Product::getId).collect(Collectors.toCollection(TreeSet::new));
    }

    public Map<String, Integer> quantityByCategory() {
        return products.values()
                .stream()
                .collect(Collectors.groupingBy(Product::getCategory, TreeMap::new, Collectors.summingInt(Product::getQuantity)));
    }

    public int totalValue() {
        return products.values().stream().mapToInt(p -> p.getQuantity() * p.getPrice()).sum();
    }
}

