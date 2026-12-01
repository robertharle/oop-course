package s10.coffee;

/** Strategy: how the till turns a full price into what the customer pays. */
interface Pricing {
    int apply(int pence);
}

/**
 * Lecture 10: the till. It holds a {@link Pricing} strategy, which can change during the day,
 * and it hands out order numbers.
 *
 * <p>There is no {@code Till.INSTANCE}: whoever needs a till is given one (Lecture 5).
 */
class Till {
    static final Pricing NORMAL = p -> p;
    static final Pricing HAPPY_HOUR = p -> p * 80 / 100;

    private Pricing pricing = NORMAL;
    private int nextNumber = 1;

    void setPricing(Pricing pricing) { this.pricing = pricing; }

    int charge(Item item) { return pricing.apply(item.price()); }

    Order newOrder() { return new Order(nextNumber++); }
}
