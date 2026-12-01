package s10.coffee;

import java.util.List;

/**
 * Lecture 10: anything the coffee shop sells. Prices are in pence (Lecture 2).
 *
 * <p>The lecture grows this file one pattern at a time: the interface and the first two records
 * are the starting point; {@link Extra} is the Decorator; {@link MealDeal} is the Composite.
 * {@code sealed} and {@code accept} arrive with the Visitor (see {@link Cups}).
 */
sealed interface Item {
    int price();
    String name();

    /** Visitor: let the visitor pick the right overload for this item's class. */
    <R> R accept(ItemVisitor<R> v);
}

/** The starting point: a drink. */
record Drink(String name, int price) implements Item {
    public <R> R accept(ItemVisitor<R> v) { return v.visit(this); }
}

/** The starting point: something to eat. */
record Food(String name, int price) implements Item {
    public <R> R accept(ItemVisitor<R> v) { return v.visit(this); }
}

/** Decorator: wraps any item, adding to its price and its name. Wrap again for more extras. */
record Extra(Item base, String what, int cost) implements Item {
    public int price()   { return base.price() + cost; }
    public String name() { return base.name() + " + " + what; }
    public <R> R accept(ItemVisitor<R> v) { return v.visit(this); }
}

/** Composite: an item made of items, with 20% off. A meal deal can hold a meal deal. */
record MealDeal(List<Item> items) implements Item {
    MealDeal {
        items = List.copyOf(items);   // Lecture 3: don't share the caller's mutable list
    }
    public int price() {
        int sum = 0;
        for (Item i : items) sum += i.price();
        return sum * 80 / 100;
    }
    public String name() { return "Meal deal"; }
    public <R> R accept(ItemVisitor<R> v) { return v.visit(this); }
}
