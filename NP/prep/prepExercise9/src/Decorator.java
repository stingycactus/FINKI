// what every coffee can do
interface Coffee {
    String getDescription();
    double getPrice();
}

// base coffees: exist on their own
class Espresso implements Coffee {
    @Override
    public String getDescription() {
        return "Espresso";
    }

    @Override
    public double getPrice() {
        return 1.50;
    }
}

class BrewedCoffee implements Coffee {
    @Override
    public String getDescription() {
        return "Brewed Coffee";
    }

    @Override
    public double getPrice() {
        return 1.20;
    }
}

// parent of all extras: holds the wrapped coffee
abstract class CoffeeDecorator implements Coffee {
    protected Coffee coffee;

    public CoffeeDecorator(Coffee coffee) {
        this.coffee = coffee;
    }
}

// extras: ask the wrapped coffee, then add their part
class RegularMilk extends CoffeeDecorator {
    public RegularMilk(Coffee coffee) {
        super(coffee);
    }

    @Override
    public String getDescription() {
        return String.format("%s, Regular Milk", coffee.getDescription());
    }

    @Override
    public double getPrice() {
        return coffee.getPrice() + 0.30;
    }
}

class OatMilk extends CoffeeDecorator {
    public OatMilk(Coffee coffee) {
        super(coffee);
    }

    @Override
    public String getDescription() {
        return String.format("%s, Oat Milk", coffee.getDescription());
    }

    @Override
    public double getPrice() {
        return coffee.getPrice() + 0.50;
    }
}

class Cream extends CoffeeDecorator {
    public Cream(Coffee coffee) {
        super(coffee);
    }

    @Override
    public String getDescription() {
        return String.format("%s, Cream", coffee.getDescription());
    }

    @Override
    public double getPrice() {
        return coffee.getPrice() + 0.40;
    }
}

public class Decorator {
    public static void main(String[] args) {
        Coffee first = new Cream(new RegularMilk(new Espresso()));
        Coffee second = new OatMilk(new BrewedCoffee());
        Coffee third = new Cream(new Cream(new Espresso()));

        System.out.printf("%s: %.2f%n", first.getDescription(), first.getPrice());    // Espresso, Regular Milk, Cream: 2.20
        System.out.printf("%s: %.2f%n", second.getDescription(), second.getPrice());  // Brewed Coffee, Oat Milk: 1.70
        System.out.printf("%s: %.2f%n", third.getDescription(), third.getPrice());    // Espresso, Cream, Cream: 2.30
    }
}