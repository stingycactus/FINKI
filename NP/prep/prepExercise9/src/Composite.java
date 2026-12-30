import java.util.ArrayList;
import java.util.List;

interface Component {
    String getName();

    int getPrice();

    void print(String indent);
}

class Item implements Component {
    String name;
    int price;

    public Item(String name, int price) {
        this.name = name;
        this.price = price;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getPrice() {
        return price;
    }

    @Override
    public void print(String indent) {
        System.out.printf("%s%s: %d%n", indent, name, price);
    }
}

class Box implements Component {
    String name;
    List<Component> components = new ArrayList<>();

    public Box(String name) {
        this.name = name;
    }

    void add(Component c) {
        components.add(c);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getPrice() {
        return components.stream().mapToInt(Component::getPrice).sum();
    }

    @Override
    public void print(String indent) {
        System.out.printf("%s%s: %d%n", indent, name, getPrice());   // myself first
        for (Component c : components) {
            c.print(indent + "  ");                                  // then each child, deeper
        }
    }}

public class Composite {
    public static void main(String[] args) {
        Box small = new Box("Small box");
        small.add(new Item("Mouse", 500));
        small.add(new Item("Cable", 150));

        Box big = new Box("Big box");
        big.add(new Item("Keyboard", 1200));
        big.add(small);

        big.print("");
    }
}
