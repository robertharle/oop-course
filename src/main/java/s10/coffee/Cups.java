package s10.coffee;

/**
 * Visitor: an operation on the item tree, written outside the item classes.
 *
 * <p>Two dispatches pick the code that runs. {@code item.accept(v)} is dispatched on the item's
 * class (overriding, chosen at run time). Inside each {@code accept}, {@code v.visit(this)} has
 * {@code this} at its exact type, so the compiler picks the right overload (Lecture 5).
 */
interface ItemVisitor<R> {
    R visit(Drink d);
    R visit(Food f);
    R visit(Extra e);
    R visit(MealDeal m);
}

/** How many cups does the barista need for this item? */
class CupCounter implements ItemVisitor<Integer> {
    public Integer visit(Drink d)  { return 1; }
    public Integer visit(Food f)   { return 0; }
    public Integer visit(Extra e)  { return e.base().accept(this); }
    public Integer visit(MealDeal m) {
        int sum = 0;
        for (Item i : m.items()) sum += i.accept(this);
        return sum;
    }
}

/** The same operation in Java 21: a sealed interface and a pattern-matching switch (Lecture 5). */
class Cups {
    static int cups(Item item) {
        return switch (item) {
            case Drink d    -> 1;
            case Food f     -> 0;
            case Extra e    -> cups(e.base());
            case MealDeal m -> m.items().stream().mapToInt(Cups::cups).sum();
        };
    }
}
