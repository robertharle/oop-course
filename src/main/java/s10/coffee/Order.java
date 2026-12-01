package s10.coffee;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * State: each status is an object that knows what may come next. Each subclass overrides only
 * the moves it allows, so {@code next()} and {@code cancel()} are dispatched on the current
 * status (Lectures 4 and 5), and no method needs a switch.
 */
abstract class Status {
    Status next()   { throw new IllegalStateException(this + " is final"); }
    Status cancel() { throw new IllegalStateException("too late"); }

    @Override public String toString() { return getClass().getSimpleName(); }
}

class Placed extends Status {
    @Override Status next()   { return new Preparing(); }
    @Override Status cancel() { return new Cancelled(); }
}

class Preparing extends Status {
    @Override Status next() { return new Ready(); }
}

class Ready extends Status {
    @Override Status next() { return new Collected(); }
}

class Collected extends Status { }

class Cancelled extends Status { }

/** Lecture 10: one customer's order. Its status is a State; anyone can observe it (Observer). */
class Order {
    private final int number;
    private final List<Item> items = new ArrayList<>();
    private final List<Consumer<Order>> listeners = new ArrayList<>();
    private Status status = new Placed();

    Order(int number) { this.number = number; }

    int number()       { return number; }
    Status status()    { return status; }
    List<Item> items() { return List.copyOf(items); }   // Lecture 3: no aliasing

    void add(Item item) { items.add(item); }

    void advance() { setStatus(status.next()); }
    void cancel()  { setStatus(status.cancel()); }

    /** Observer: subscribe, and get back a way to unsubscribe (Lecture 6: lapsed listeners). */
    Runnable onChange(Consumer<Order> listener) {
        listeners.add(listener);
        return () -> listeners.remove(listener);
    }

    private void setStatus(Status s) {
        status = s;
        for (var l : List.copyOf(listeners)) l.accept(this);   // a copy, in case one unsubscribes (Lecture 7)
    }
}
