package s10.coffee;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * State: each status knows what may come next. A constant with a body is an object of its own
 * anonymous subclass of {@code Status}, so {@code next()} and {@code cancel()} are dispatched on
 * the current status (Lectures 4 and 5), and no method needs a switch.
 */
enum Status {
    PLACED    { Status next()   { return PREPARING; }
                Status cancel() { return CANCELLED; } },
    PREPARING { Status next()   { return READY; } },
    READY     { Status next()   { return COLLECTED; } },
    COLLECTED,
    CANCELLED;

    Status next()   { throw new IllegalStateException(this + " is final"); }
    Status cancel() { throw new IllegalStateException("too late"); }
}

/** Lecture 10: one customer's order. Its status is a State; anyone can observe it (Observer). */
class Order {
    private final int number;
    private final List<Item> items = new ArrayList<>();
    private final List<Consumer<Order>> listeners = new ArrayList<>();
    private Status status = Status.PLACED;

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
