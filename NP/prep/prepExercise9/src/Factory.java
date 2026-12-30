class UnknownItemException extends Exception {
    public UnknownItemException(String name) {
        super(String.format("Unknown item: %s", name));
    }
}

class CoffeeFactory {
    static Coffee createCoffee(String order) throws UnknownItemException {
        String[] parts = order.split(",");
        Coffee coffee;

        // first word: the base coffee
        if (parts[0].equals("espresso")) {
            coffee = new Espresso();
        } else if (parts[0].equals("brewed")) {
            coffee = new BrewedCoffee();
        } else {
            throw new UnknownItemException(parts[0]);
        }

        // every other word: wrap the coffee once more (start at 1)
        for (int i = 1; i < parts.length; i++) {
            if (parts[i].equals("milk")) {
                coffee = new RegularMilk(coffee);
            } else if (parts[i].equals("oat")) {
                coffee = new OatMilk(coffee);
            } else if (parts[i].equals("cream")) {
                coffee = new Cream(coffee);
            } else {
                throw new UnknownItemException(parts[i]);
            }
        }

        return coffee;
    }
}

public class Factory {
    public static void main(String[] args) {
        String[] orders = {"espresso", "espresso,milk,cream", "brewed,oat", "espresso,chocolate"};

        for (String order : orders) {
            try {
                Coffee c = CoffeeFactory.createCoffee(order);
                System.out.printf("%s: %.2f%n", c.getDescription(), c.getPrice());
            } catch (UnknownItemException e) {
                System.out.printf("%s%n", e.getMessage());
            }
        }
    }
}