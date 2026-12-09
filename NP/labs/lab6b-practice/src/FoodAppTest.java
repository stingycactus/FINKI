import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
class UnknownRestaurantException extends Exception { public UnknownRestaurantException(String r){super(String.format("Unknown restaurant: %s", r));}}
class UnknownDishException extends Exception { public UnknownDishException(String d,String r){super(String.format("Unknown dish: %s in restaurant %s", d, r));}}
class MenuItem { private String name,category; private int price; public MenuItem(String n,String c,int p){name=n;category=c;price=p;} public String getName(){return name;} public String getCategory(){return category;} public int getPrice(){return price;} public String toString(){return name+" ("+price+")";}}
class Restaurant { private String name; private Map<String,MenuItem> menu=new HashMap<>(); public Restaurant(String n){name=n;}
 public void addItem(MenuItem i){menu.put(i.getName(),i);} public Collection<MenuItem> getMenu(){return menu.values();}
 public MenuItem getItem(String d) throws UnknownDishException{MenuItem m=menu.get(d); if(m==null) throw new UnknownDishException(d,name); return m;}}
class OrderItem { private MenuItem item; private int quantity; public OrderItem(MenuItem i,int q){item=i;quantity=q;} public MenuItem getItem(){return item;} public int getQuantity(){return quantity;} public int getTotal(){return item.getPrice()*quantity;}}
class Order { private int id; private String customer, restaurant; List<OrderItem> items;
 public Order(int id,String c,String r,List<OrderItem> it){this.id=id;customer=c;restaurant=r;items=it;}
 public int getId(){return id;} public String getCustomer(){return customer;} public String getRestaurant(){return restaurant;} public List<OrderItem> getItems(){return items;}
 public int getSubtotal(){return items.stream().map(OrderItem::getTotal).reduce(0,Integer::sum);}
 public int getItemCount(){return items.stream().map(OrderItem::getQuantity).reduce(0,Integer::sum);}
 public int getDeliveryFee(){return getSubtotal()<1000?100:0;} public int getTotal(){return getSubtotal()+getDeliveryFee();}
 public String toString(){return String.format("Order %d | %s | %s | %d items | subtotal: %d | delivery: %d | total: %d", id, customer, restaurant, getItemCount(), getSubtotal(), getDeliveryFee(), getTotal());}}
class FoodApp { private Map<String,Restaurant> restaurants=new HashMap<>(); private List<Order> orders=new ArrayList<>();
 public void addMenuItem(String r,String d,String c,int p){restaurants.computeIfAbsent(r,Restaurant::new).addItem(new MenuItem(d,c,p));}
 public Order placeOrder(int id,String cu,String rn,String spec) throws UnknownRestaurantException, UnknownDishException{
  Map<String,Integer> q=new LinkedHashMap<>(); for(String it:spec.split(",")){String[] p=it.split(":"); q.merge(p[0],Integer.parseInt(p[1]),Integer::sum);}
  Restaurant r=restaurants.get(rn); if(r==null) throw new UnknownRestaurantException(rn);
  List<OrderItem> l=new ArrayList<>(); for(Map.Entry<String,Integer> e:q.entrySet()) l.add(new OrderItem(r.getItem(e.getKey()),e.getValue()));
  Order o=new Order(id,cu,rn,l); orders.add(o); return o;}
 public void printOrders(OutputStream os){PrintWriter pw=new PrintWriter(os); orders.stream().sorted(Comparator.comparing(Order::getTotal,Comparator.reverseOrder()).thenComparing(Order::getId)).forEach(pw::println); pw.flush();}
 public Map<String,Integer> revenueByRestaurant(){Map<String,Integer> m=new TreeMap<>(); for(String r:restaurants.keySet()) m.put(r,0); for(Order o:orders) m.merge(o.getRestaurant(),o.getSubtotal(),Integer::sum); return m;}
 public Map<String,Integer> dishQuantities(){return orders.stream().flatMap(o->o.getItems().stream()).collect(Collectors.groupingBy(oi->oi.getItem().getName(),TreeMap::new,Collectors.summingInt(OrderItem::getQuantity)));}
 public void printPopularDishes(OutputStream os,int n){PrintWriter pw=new PrintWriter(os); dishQuantities().entrySet().stream().sorted(Map.Entry.<String,Integer>comparingByValue(Comparator.reverseOrder()).thenComparing(Map.Entry.comparingByKey())).limit(n).forEach(e->pw.printf("%s: %d%n",e.getKey(),e.getValue())); pw.flush();}
 public void printCustomers(OutputStream os){PrintWriter pw=new PrintWriter(os); Map<String,List<Order>> m=orders.stream().collect(Collectors.groupingBy(Order::getCustomer,TreeMap::new,Collectors.toList()));
  m.forEach((c,l)->{int cnt=l.size(); int s=l.stream().map(Order::getTotal).reduce(0,Integer::sum); pw.printf("%s: %d orders, spent: %d, avg: %.2f%n",c,cnt,s,(double)s/cnt);}); pw.flush();}
 // ===== PART B MOCK =====
 // B1 change price
 public void changePrice(String restaurant, String dish, int newPrice) throws UnknownRestaurantException, UnknownDishException {
  Restaurant r = restaurants.get(restaurant);
  if (r == null) throw new UnknownRestaurantException(restaurant);
  MenuItem old = r.getItem(dish);
  r.addItem(new MenuItem(old.getName(), old.getCategory(), newPrice));
 }
 // B2 cancel
 public boolean cancelOrder(int id) { return orders.removeIf(o -> o.getId() == id); }
 // B3 filter
 public List<Order> filter(java.util.function.Predicate<? super Order> condition) {
  if (condition == null) throw new IllegalArgumentException();
  return orders.stream().filter(condition)
     .sorted(Comparator.comparing(Order::getId)).collect(Collectors.toList());
 }
 // B4 top restaurants
 public void printTopRestaurants(OutputStream os, int n) {
  if (n < 1) throw new IllegalArgumentException();
  PrintWriter pw = new PrintWriter(os);
  Map<String, List<Order>> byRestaurant = orders.stream()
     .collect(Collectors.groupingBy(Order::getRestaurant));
  List<Map.Entry<String, List<Order>>> sorted = byRestaurant.entrySet().stream()
     .sorted(Comparator.comparing((Map.Entry<String, List<Order>> e) -> e.getValue().stream().mapToInt(Order::getSubtotal).sum(), Comparator.reverseOrder())
         .thenComparing(e -> e.getValue().size(), Comparator.reverseOrder())
         .thenComparing(Map.Entry::getKey))
     .limit(n).collect(Collectors.toList());
  int rank = 1;
  for (Map.Entry<String, List<Order>> e : sorted) {
   int revenue = e.getValue().stream().mapToInt(Order::getSubtotal).sum();
   pw.printf("%d. %s revenue: %d, orders: %d%n", rank++, e.getKey(), revenue, e.getValue().size());
  }
  pw.flush();
 }
 // B5 category report
 public void printCategoryReport(OutputStream os) {
  PrintWriter pw = new PrintWriter(os);
  Map<String, IntSummaryStatistics> byCategory = orders.stream()
     .flatMap(o -> o.getItems().stream())
     .collect(Collectors.groupingBy(oi -> oi.getItem().getCategory(), TreeMap::new,
          Collectors.summarizingInt(OrderItem::getTotal)));
  if (byCategory.isEmpty()) { pw.println("No orders"); pw.flush(); return; }
  byCategory.forEach((cat, st) -> pw.printf("%-8s lines: %d, revenue: %d, min: %d, max: %d, avg: %.2f%n",
     cat, st.getCount(), st.getSum(), st.getMin(), st.getMax(), st.getAverage()));
  pw.flush();
 }
 // B6 favourite dish per customer
 public Map<String, String> favouriteDishes() {
  Map<String, Map<String, Integer>> perCustomer = new TreeMap<>();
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
      .map(Map.Entry::getKey).get();
   result.put(customer, fav);
  });
  return result;
 }
 // B7 customers per restaurant
 public Map<String, Set<String>> customersByRestaurant() {
  Map<String, Set<String>> result = new TreeMap<>();
  for (String r : restaurants.keySet()) result.put(r, new TreeSet<>());
  for (Order o : orders) result.get(o.getRestaurant()).add(o.getCustomer());
  return result;
 }
 // B8 most expensive dish
 public Optional<MenuItem> mostExpensiveDish() {
  return restaurants.values().stream()
     .flatMap(r -> r.getMenu().stream())
     .max(Comparator.comparing(MenuItem::getPrice).thenComparing(MenuItem::getName, Comparator.reverseOrder()));
 }
 // B9 summary
 public void printSummary(OutputStream os) {
  PrintWriter pw = new PrintWriter(os);
  IntSummaryStatistics st = orders.stream().mapToInt(Order::getTotal).summaryStatistics();
  long freeDelivery = orders.stream().filter(o -> o.getDeliveryFee() == 0).count();
  Map<Boolean, Long> bigVsSmall = orders.stream().collect(Collectors.partitioningBy(o -> o.getTotal() >= 700, Collectors.counting()));
  pw.printf("orders: %d, total: %d, avg: %.2f, free delivery: %d, >=700: %d, <700: %d%n",
    st.getCount(), st.getSum(), st.getAverage(), freeDelivery, bigVsSmall.get(true), bigVsSmall.get(false));
  pw.flush();
 }
}
public class FoodAppTest { public static void main(String[] a) throws IOException { BufferedReader br=new BufferedReader(new InputStreamReader(System.in)); FoodApp app=new FoodApp(); String line;
 while((line=br.readLine())!=null){line=line.trim(); if(line.isEmpty())continue; String[] p=line.split(";"); switch(p[0]){
 case "MENU": app.addMenuItem(p[1],p[2],p[3],Integer.parseInt(p[4])); break;
 case "ORDER": try{Order o=app.placeOrder(Integer.parseInt(p[1]),p[2],p[3],p[4]); System.out.println("Placed: "+o);}catch(UnknownRestaurantException|UnknownDishException e){System.out.println(e.getMessage());} break;
 case "PRINT_ORDERS": System.out.println("=== ORDERS ==="); app.printOrders(System.out); break;
 case "REVENUE": System.out.println("=== REVENUE ==="); app.revenueByRestaurant().forEach((r,v)->System.out.printf("%s: %d%n",r,v)); break;
 case "POPULAR": System.out.println("=== POPULAR "+p[1]+" ==="); app.printPopularDishes(System.out,Integer.parseInt(p[1])); break;
 case "PRICE": try{app.changePrice(p[1],p[2],Integer.parseInt(p[3]));}catch(Exception e){System.out.println(e.getMessage());} break;
 case "CANCEL": System.out.println("Cancel "+p[1]+": "+app.cancelOrder(Integer.parseInt(p[1]))); break;
 case "FILTER_CUSTOMER": System.out.println("=== FILTER "+p[1]+" ==="); app.filter(o -> o.getCustomer().equals(p[1])).forEach(System.out::println); break;
 case "FILTER_NULL": try{app.filter(null);}catch(IllegalArgumentException e){System.out.println("IllegalArgumentException");} break;
 case "TOP": System.out.println("=== TOP "+p[1]+" ==="); app.printTopRestaurants(System.out,Integer.parseInt(p[1])); break;
 case "CATEGORIES": System.out.println("=== CATEGORIES ==="); app.printCategoryReport(System.out); break;
 case "FAVOURITES": System.out.println("=== FAVOURITES ==="); app.favouriteDishes().forEach((c,d)->System.out.printf("%s: %s%n",c,d)); break;
 case "CUSTOMERS_BY_RESTAURANT": System.out.println("=== CUSTOMERS BY RESTAURANT ==="); app.customersByRestaurant().forEach((r,c)->System.out.printf("%s: %s%n",r,c)); break;
 case "EXPENSIVE": System.out.println("Most expensive: "+app.mostExpensiveDish().map(Object::toString).orElse("none")); break;
 case "SUMMARY": System.out.println("=== SUMMARY ==="); app.printSummary(System.out); break;
 case "CUSTOMERS": System.out.println("=== CUSTOMERS ==="); app.printCustomers(System.out); break;}}}}
