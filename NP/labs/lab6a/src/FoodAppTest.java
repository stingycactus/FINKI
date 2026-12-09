import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

class UnknownRestaurantException extends Exception {
    public UnknownRestaurantException(String restaurant) {
        // TODO: порака / message: "Unknown restaurant: <restaurant>"
        super(String.format("Unknown restaurant: %s", restaurant));
    }
}

class UnknownDishException extends Exception {
    public UnknownDishException(String dish, String restaurant) {
        // TODO: порака / message: "Unknown dish: <dish> in restaurant <restaurant>"
        super(String.format("Unknown dish: %s in restaurant %s", dish, restaurant));
    }
}

class MenuItem {
    // TODO: name, category, price
    private String name;
    private String category;
    private int price;

    public MenuItem(String name, String category, int price) {
        this.name = name;
        this.category = category;
        this.price = price;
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
}

class Restaurant {
    // TODO: name, menu (Map<String, MenuItem>)
    private String name;
    private Map<String, MenuItem> menu = new HashMap<>();

    public Restaurant(String name) {
        // TODO
        this.name = name;
    }

    public String getName() {
        // TODO
        return name;
    }

    public void addItem(MenuItem item) {
        // TODO
        menu.put(item.getName(), item);
    }

    public MenuItem getItem(String dish) throws UnknownDishException {
        // TODO
        MenuItem menuDish = menu.get(dish);
        if (menuDish == null) {
            throw new UnknownDishException(dish, name);
        }
        return menuDish;
    }
}

class OrderItem {
    // TODO: item, quantity
    private MenuItem item;
    private int quantity;

    public OrderItem(MenuItem item, int quantity) {
        // TODO
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() {
        // TODO
        return item;
    }

    public int getQuantity() {
        // TODO
        return quantity;
    }

    public int getTotal() {
        // TODO
        return item.getPrice() * quantity;
    }
}

class Order {
    // TODO: id, customer, restaurant, items
    private int id;
    private String customer;
    private String restaurant;
    List<OrderItem> items;

    public Order(int id, String customer, String restaurant, List<OrderItem> items) {
        // TODO
        this.id = id;
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = items;
    }

    public int getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public String getRestaurant() {
        return restaurant;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public int getSubtotal() {
        // TODO: со reduce / using reduce
        return items.stream().map(OrderItem::getTotal).reduce(0, Integer::sum);
    }

    public int getItemCount() {
        // TODO: со reduce / using reduce
        return items.stream().map(OrderItem::getQuantity).reduce(0, Integer::sum);
    }

    public int getDeliveryFee() {
        // TODO
        return getSubtotal() < 1000 ? 100 : 0;
    }

    public int getTotal() {
        // TODO
        return getSubtotal() + getDeliveryFee();
    }

    @Override
    public String toString() {
        // TODO
        return String.format("Order %d | %s | %s | %d items | subtotal: %d | delivery: %d | total: %d"
                , id, customer, restaurant, getItemCount(), getSubtotal(), getDeliveryFee(), getTotal());
    }
}

class FoodApp {
    // TODO: restaurants (Map<String, Restaurant>), orders (List<Order>)
    private Map<String, Restaurant> restaurants = new HashMap<>();
    private List<Order> orders = new ArrayList<>();

    public void addMenuItem(String restaurant, String dish, String category, int price) {
        // TODO
        MenuItem item = new MenuItem(dish, category, price);
        restaurants.computeIfAbsent(restaurant, Restaurant::new).addItem(item);
    }

    public Order placeOrder(int id, String customer, String restaurantName, String itemsSpec)
            throws UnknownRestaurantException, UnknownDishException {
        // TODO
        Map<String, Integer> quantities = new LinkedHashMap<>();
        String[] items = itemsSpec.split(",");
        for (String item : items) {
            String[] parts = item.split(":");
            String dish = parts[0];
            int quantity = Integer.parseInt(parts[1]);
            quantities.merge(dish, quantity, Integer::sum);
        }
        Restaurant r = restaurants.get(restaurantName);
        if (r == null) {
            throw new UnknownRestaurantException(restaurantName);
        }
        List<OrderItem> orderItems = new ArrayList<>();
        for (Map.Entry<String, Integer> e : quantities.entrySet()) {
            if (r.getItem(e.getKey()) == null) {
                throw new UnknownDishException(e.getKey(), restaurantName);
            }
            OrderItem item = new OrderItem(r.getItem(e.getKey()), e.getValue());
            orderItems.add(item);
        }
        Order order = new Order(id, customer, restaurantName, orderItems);
        orders.add(order);
        return order;
    }

    public void printOrders(OutputStream os) {
        // TODO
        PrintWriter pw = new PrintWriter(os);
        orders.stream()
                .sorted(Comparator.comparing(Order::getTotal, Comparator.reverseOrder())
                        .thenComparing(Order::getId))
                .forEach(pw::println);
        pw.flush();
    }

    public Map<String, Integer> revenueByRestaurant() {
        // TODO
        Map<String, Integer> revenueMap = new TreeMap<>();
        for (String r : restaurants.keySet()) {
            revenueMap.put(r, 0);
        }
        for (Order order : orders) {
            revenueMap.merge(order.getRestaurant(), order.getSubtotal(), Integer::sum);
        }
        return revenueMap;
    }

    public Map<String, Integer> dishQuantities() {
        return orders
                .stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        oi -> oi.getItem().getName(),
                        TreeMap::new,
                        Collectors.summingInt(OrderItem::getQuantity)));
    }

    public void printPopularDishes(OutputStream os, int n) {
        // TODO
        PrintWriter pw = new PrintWriter(os);
        dishQuantities()
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(n)
                .forEach(e -> pw.printf("%s: %d%n", e.getKey(), e.getValue()));
        pw.flush();
    }

    public void printCustomers(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        Map<String, List<Order>> customerMap = orders.stream()
                .collect(Collectors.groupingBy(Order::getCustomer, TreeMap::new, Collectors.toList()));

        customerMap.forEach((customer, list) -> {
            int count = list.size();
            int spent = list.stream()
                    .map(Order::getTotal)
                    .reduce(0, Integer::sum);
            double average = (double) spent / count;
            pw.printf("%s: %d orders, spent: %d, avg: %.2f%n", customer, count, spent, average);
        });
        pw.flush();
    }
}

public class FoodAppTest {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        FoodApp app = new FoodApp();
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split(";");
            switch (parts[0]) {
                case "MENU":
                    app.addMenuItem(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]));
                    break;
                case "ORDER":
                    try {
                        Order order = app.placeOrder(Integer.parseInt(parts[1]), parts[2], parts[3], parts[4]);
                        System.out.println("Placed: " + order);
                    } catch (UnknownRestaurantException | UnknownDishException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case "PRINT_ORDERS":
                    System.out.println("=== ORDERS ===");
                    app.printOrders(System.out);
                    break;
                case "REVENUE":
                    System.out.println("=== REVENUE ===");
                    app.revenueByRestaurant().forEach((r, v) -> System.out.printf("%s: %d%n", r, v));
                    break;
                case "POPULAR":
                    System.out.println("=== POPULAR " + parts[1] + " ===");
                    app.printPopularDishes(System.out, Integer.parseInt(parts[1]));
                    break;
                case "CUSTOMERS":
                    System.out.println("=== CUSTOMERS ===");
                    app.printCustomers(System.out);
                    break;
                default:
                    System.out.println("Unknown command: " + parts[0]);
            }
        }
    }
}
