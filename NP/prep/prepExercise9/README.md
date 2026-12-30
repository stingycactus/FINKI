# Design patterns prep

A design pattern is a well-known way to arrange classes and interfaces to solve a problem that keeps coming up. It is not new Java syntax.

## 1. Decorator

**Idea:** add behaviour to an object by wrapping it in another object of the same type.

The wrapper **is** a `Coffee` and also **holds** a `Coffee`, so wrappers can be stacked in any order.

```java
interface Coffee {
    int price();
}

class Espresso implements Coffee {
    public int price() {
        return 60;
    }
}

class Milk implements Coffee {
    private Coffee inner;   // the coffee being wrapped

    Milk(Coffee inner) {
        this.inner = inner;
    }

    public int price() {
        return inner.price() + 20;   // ask the inner one, then add mine
    }
}
```

Using it:

```java
Coffee c = new Milk(new Espresso());
System.out.printf("%d%n", c.price());   // 80
```

`c.price()` calls Milk, Milk asks Espresso (60), then adds 20.

### Exercise 1.1 (in `src/Decorator.java`)

1. Implement the class `Cream`, which implements `Coffee`:
   - `Cream(Coffee inner)`: takes the coffee to wrap and stores it.
   - `public int price()`: returns the price of the wrapped coffee plus 30.
2. In `main`, create an espresso with milk and cream and print its price. Expected output: `110`.

## 1.2 Decorator the way the aud does it

Same idea, two additions: a shared abstract parent for all wrappers, and a second method (`getDescription`).

- `Coffee` (interface): what every coffee can do.
- `Espresso` (base): a real coffee, wraps nothing.
- `CoffeeDecorator` (abstract): holds the wrapped coffee, so each wrapper doesn't repeat the field.
- `RegularMilk`, `Cream` (wrappers): add their part to what the wrapped coffee returns.

```java
interface Coffee {
    String getDescription();
    double getPrice();
}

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

abstract class CoffeeDecorator implements Coffee {
    protected Coffee coffee;

    public CoffeeDecorator(Coffee coffee) {
        this.coffee = coffee;
    }
}

class RegularMilk extends CoffeeDecorator {
    public RegularMilk(Coffee coffee) {
        super(coffee);
    }

    @Override
    public String getDescription() {
        return coffee.getDescription() + ", Regular Milk";
    }

    @Override
    public double getPrice() {
        return coffee.getPrice() + 0.30;
    }
}

class Cream extends CoffeeDecorator {
    public Cream(Coffee coffee) {
        super(coffee);
    }

    @Override
    public String getDescription() {
        return coffee.getDescription() + ", Cream";
    }

    @Override
    public double getPrice() {
        return coffee.getPrice() + 0.40;
    }
}
```

Using it:

```java
Coffee order = new Espresso();
order = new RegularMilk(order);
order = new Cream(order);
System.out.printf("%s: %.2f%n", order.getDescription(), order.getPrice());
// Espresso, Regular Milk, Cream: 2.20
```

### Exercise 1.2 (in `src/Decorator.java`)

Change your classes to the aud version above, then add:

1. Class `BrewedCoffee`, which implements `Coffee`:
   - `public String getDescription()`: returns `"Brewed Coffee"`.
   - `public double getPrice()`: returns `1.20`.
2. Class `OatMilk`, which extends `CoffeeDecorator`:
   - `public OatMilk(Coffee coffee)`: passes the coffee to the parent.
   - `public String getDescription()`: the wrapped description plus `", Oat Milk"`.
   - `public double getPrice()`: the wrapped price plus `0.50`.
3. In `main`, make a brewed coffee with oat milk and print it. Expected output: `Brewed Coffee, Oat Milk: 1.70`.

### Exercise 1.3: Coffee shop (lab style, do it both ways)

A customer picks one base coffee and adds **any number of extras, in any order**, including the same one twice. Each extra extends the description and raises the price. New extras must be addable **without changing existing classes**.

Interface `Coffee`:
- `String getDescription()`: returns what's in the cup
- `double getPrice()`: returns the total price

| Class | Description | Price |
|---|---|---|
| `Espresso` | `Espresso` | 1.50 |
| `BrewedCoffee` | `Brewed Coffee` | 1.20 |
| `RegularMilk` (extra) | adds `, Regular Milk` | +0.30 |
| `OatMilk` (extra) | adds `, Oat Milk` | +0.50 |
| `Cream` (extra) | adds `, Cream` | +0.40 |

Each extra's constructor takes the `Coffee` it's added to.

1. Solve it with an abstract `CoffeeDecorator` parent.
2. Solve it again without the parent (each extra has its own field). `main` stays the same.

```java
public class Decorator {
    public static void main(String[] args) {
        Coffee first = new Cream(new RegularMilk(new Espresso()));
        Coffee second = new OatMilk(new BrewedCoffee());
        Coffee third = new Cream(new Cream(new Espresso()));

        System.out.printf("%s: %.2f%n", first.getDescription(), first.getPrice());
        System.out.printf("%s: %.2f%n", second.getDescription(), second.getPrice());
        System.out.printf("%s: %.2f%n", third.getDescription(), third.getPrice());
    }
}
```

Expected output:

```
Espresso, Regular Milk, Cream: 2.20
Brewed Coffee, Oat Milk: 1.70
Espresso, Cream, Cream: 2.30
```

## 2. State

**Idea:** an object behaves differently depending on what mode it's in. Instead of `if (status == ...)` everywhere, each mode is its own class, and the object hands the work to whichever one it currently holds.

- `IPlayerState` (interface): every action that can be done.
- `PlayerState` (abstract): holds the `Player`, same trick as `CoffeeDecorator` holding the coffee.
- `Paused`, `Playing` (states): each says what every action does **in that state**, and switches `player.state`.
- `Player` (the object): holds the current state and passes each action to it. No `if` needed.

One state:

```java
class Paused extends PlayerState {
    Paused(Player player) {
        super(player);
    }

    @Override
    public void play() {
        System.out.printf("Playing%n");
        player.state = new Playing(player);   // switch mode
    }

    @Override
    public void pause() throws InvalidOperation {
        throw new InvalidOperation();         // already paused
    }
}
```

It has the same shape as the aud 9 phone call (`ICallState`, `CallState`, one class per state).

### Exercise 2.1: Music player (in `src/State.java`, write it from scratch, `main` is given)

A music player is always in exactly one of three states: **Stopped**, **Playing** or **Paused**. It starts as Stopped. The user can press play, pause or stop, and what happens depends on the current state. An action that isn't allowed leaves the state unchanged. Use the State pattern: no `if` checks on the current state.

Implement:
- class `InvalidOperation extends Exception`
- interface `IPlayerState`: `void play()`, `void pause()`, `void stop()`, each `throws InvalidOperation`
- abstract class `PlayerState implements IPlayerState`: holds the player, constructor `PlayerState(Player player)`
- classes `Stopped`, `Playing`, `Paused`, each extending `PlayerState`, following the table. An allowed action switches `player.state` and prints the new state's name. A forbidden one throws `InvalidOperation`.
- class `Player`: field `IPlayerState state`, methods `void play()`, `void pause()`, `void stop()`. Each passes the action to the current state, and on `InvalidOperation` prints `Invalid operation <action>`.

| State | `play()` | `pause()` | `stop()` |
|---|---|---|---|
| Stopped | Playing | invalid | invalid |
| Playing | invalid | Paused | Stopped |
| Paused | Playing | invalid | Stopped |

Expected output:

```
Invalid operation pause
Playing
Paused
Playing
Stopped
Invalid operation stop
```

## 3. Composite

**Idea:** a single thing and a group of things are used the same way, and a group can hold other groups (like files and folders).

- A shared interface for both the single thing and the group.
- The single thing answers for itself.
- The group holds a **list** of that interface and builds its answer by asking each one.

```java
@Override
public int getPrice() {                 // inside the group
    int sum = 0;
    for (Component c : children) {
        sum += c.getPrice();            // c may be a single thing or another group
    }
    return sum;
}
```

Compared to Decorator: a decorator holds **one** wrapped object, a composite holds **many**.

### Exercise 3.1: Warehouse (in `src/Composite.java`, `main` is given)

A warehouse stores **items** and **boxes**. A box can contain items and other boxes, to any depth. Both can be asked for their price and printed, without the caller caring which one it is.

Implement:
- interface `Component`: `String getName()`, `int getPrice()`, `void print(String indent)`
- class `Item implements Component`: constructor `Item(String name, int price)`
- class `Box implements Component`: constructor `Box(String name)`, and `void add(Component c)`. The price of a box is the sum of the prices of everything in it.

`print` outputs `<indent><name>: <price>` on one line. A box then prints everything inside it, in the order it was added, with two more spaces of indent.

Expected output:

```
Big box: 1850
  Keyboard: 1200
  Small box: 650
    Mouse: 500
    Cable: 150
```

### Exercise 3.2: File system, the aud version (in `src/CompositeAud.java`, `main` is given)

A file system stores regular files and folders. A folder can contain files and other folders, to any depth.

Implement:
- interface `IFile`:
  - `String getFileName()`
  - `long getFileSize()`
  - `String getFileInfo(int indent)`: **returns** the text, does not print it
  - `void sortBySize()`
  - `long findLargestFile()`: size of the largest regular file in it
- class `File implements IFile`: constructors `File(String name, long size)` and `File(String name)` (size 0). Sorting a single file does nothing.
- class `Folder extends File implements IFile`: constructor `Folder(String name)` and `void addFile(IFile file) throws FileNameExistsException`. Its size is the sum of its contents. `sortBySize()` sorts its contents by size, ascending, and does the same in every subfolder. An empty folder's largest file is `0`.
- class `FileNameExistsException extends Exception`: thrown when the folder already has something with that name. Message: `There is already a file named <file> in the folder <folder>`
- class `FileSystem`: holds one `Folder` named `root`. Methods `void addFile(IFile file) throws FileNameExistsException`, `void sortBySize()`, `long findLargestFile()`, `String toString()`.

`getFileInfo` indents by four spaces per level and ends every line with a newline:
- file: `"%sFile name: %10s File size: %10d%n"`
- folder: `"%sFolder name: %10s Folder size: %10d%n"`, followed by the info of everything in it, one level deeper

Don't let IntelliJ import `java.io.File`, you are writing your own `File`.

Expected output:

```
Folder name:       root Folder size:       1500
    File name:      movie File size:        900
    Folder name:       docs Folder size:        400
        File name:         cv File size:        300
        File name:      notes File size:        100
    File name:      photo File size:        200
Folder name:       root Folder size:       1500
    File name:      photo File size:        200
    Folder name:       docs Folder size:        400
        File name:      notes File size:        100
        File name:         cv File size:        300
    File name:      movie File size:        900
Largest: 900
There is already a file named cv in the folder docs
```

## 4. Factory

**Idea:** one method takes some input and decides which class to create, so the rest of the code never writes `new Espresso()` itself.

```java
static Coffee createBase(String name) throws UnknownItemException {
    switch (name) {
        case "espresso":
            return new Espresso();       // the caller only sees a Coffee
        case "brewed":
            return new BrewedCoffee();
        default:
            throw new UnknownItemException(name);
    }
}
```

### Exercise 4.1: Orders from text (in `src/Factory.java`, `main` is given)

The coffee shop now receives orders as lines of text such as `espresso,milk,cream`. The first word is the base coffee (`espresso` or `brewed`). Every word after it is an extra (`milk`, `oat` or `cream`), added in the order written.

Use the coffee classes you already have in `Decorator.java` (don't copy them).

Implement:
- class `UnknownItemException extends Exception`: constructor `UnknownItemException(String name)`, message `Unknown item: <name>`
- class `CoffeeFactory` with `static Coffee createCoffee(String order) throws UnknownItemException`: takes one order line, returns the finished coffee, and throws for a word it doesn't know.

Expected output:

```
Espresso: 1.50
Espresso, Regular Milk, Cream: 2.20
Brewed Coffee, Oat Milk: 1.70
Unknown item: chocolate
```
