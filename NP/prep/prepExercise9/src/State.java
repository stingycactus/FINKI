class InvalidOperation extends Exception {
}

interface IPlayerState {
    void play() throws InvalidOperation;
    void pause() throws InvalidOperation;
    void stop() throws InvalidOperation;
}

class Player {
    IPlayerState state;

    public Player() {
        state = new Stopped(this);
    }

    public void play() {
        try {
            state.play();
        } catch (InvalidOperation e) {
            System.out.printf("Invalid operation play%n");
        }
    }

    public void pause() {
        try {
            state.pause();
        } catch (InvalidOperation e) {
            System.out.printf("Invalid operation pause%n");
        }
    }

    public void stop() {
        try {
            state.stop();
        } catch (InvalidOperation e) {
            System.out.printf("Invalid operation stop%n");
        }
    }
}

// ===== VERSION A: with abstract parent =====

abstract class PlayerState implements IPlayerState {
    protected Player p;

    public PlayerState(Player p) {
        this.p = p;
    }
}

class Stopped extends PlayerState {
    public Stopped(Player p) {
        super(p);
    }

    @Override
    public void play() {
        System.out.printf("Playing%n");
        p.state = new Playing(p);
    }

    @Override
    public void pause() throws InvalidOperation {
        throw new InvalidOperation();
    }

    @Override
    public void stop() throws InvalidOperation {
        throw new InvalidOperation();
    }
}

class Playing extends PlayerState {
    public Playing(Player p) {
        super(p);
    }

    @Override
    public void play() throws InvalidOperation {
        throw new InvalidOperation();
    }

    @Override
    public void pause() {
        System.out.printf("Paused%n");
        p.state = new Paused(p);
    }

    @Override
    public void stop() {
        System.out.printf("Stopped%n");
        p.state = new Stopped(p);
    }
}

class Paused extends PlayerState {
    public Paused(Player p) {
        super(p);
    }

    @Override
    public void play() {
        System.out.printf("Playing%n");
        p.state = new Playing(p);
    }

    @Override
    public void pause() throws InvalidOperation {
        throw new InvalidOperation();
    }

    @Override
    public void stop() {
        System.out.printf("Stopped%n");
        p.state = new Stopped(p);
    }
}

// ===== VERSION B: without parent (names end in 2 so both fit in one file) =====

class Stopped2 implements IPlayerState {
    private Player p;

    public Stopped2(Player p) {
        this.p = p;
    }

    @Override
    public void play() {
        System.out.printf("Playing%n");
        p.state = new Playing2(p);
    }

    @Override
    public void pause() throws InvalidOperation {
        throw new InvalidOperation();
    }

    @Override
    public void stop() throws InvalidOperation {
        throw new InvalidOperation();
    }
}

class Playing2 implements IPlayerState {
    private Player p;

    public Playing2(Player p) {
        this.p = p;
    }

    @Override
    public void play() throws InvalidOperation {
        throw new InvalidOperation();
    }

    @Override
    public void pause() {
        System.out.printf("Paused%n");
        p.state = new Paused2(p);
    }

    @Override
    public void stop() {
        System.out.printf("Stopped%n");
        p.state = new Stopped2(p);
    }
}

class Paused2 implements IPlayerState {
    private Player p;

    public Paused2(Player p) {
        this.p = p;
    }

    @Override
    public void play() {
        System.out.printf("Playing%n");
        p.state = new Playing2(p);
    }

    @Override
    public void pause() throws InvalidOperation {
        throw new InvalidOperation();
    }

    @Override
    public void stop() {
        System.out.printf("Stopped%n");
        p.state = new Stopped2(p);
    }
}

public class State {
    public static void main(String[] args) {
        Player p = new Player();           // version A: starts as Stopped
        run(p);

        Player q = new Player();
        q.state = new Stopped2(q);         // version B: swap in the other Stopped
        run(q);
    }

    static void run(Player p) {
        p.pause();   // Invalid operation pause
        p.play();    // Playing
        p.pause();   // Paused
        p.play();    // Playing
        p.stop();    // Stopped
        p.stop();    // Invalid operation stop
    }
}