package s10.coffee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Lecture 10: the tests from the slides. They all pass; read them alongside the code. */
class CoffeeShopTest {
    Item flatWhite = new Drink("Flat white", 300);
    Item croissant = new Food("Croissant", 250);

    @Test
    void extrasWrapADrink() {                                         // Decorator
        Item mine = new Extra(new Extra(flatWhite, "oat milk", 40), "extra shot", 50);
        assertEquals(390, mine.price());
        assertEquals("Flat white + oat milk + extra shot", mine.name());
    }

    @Test
    void aMealDealIsAnItemMadeOfItems() {                             // Composite
        Item deal = new MealDeal(List.of(flatWhite, croissant));
        assertEquals(440, deal.price());                              // 550 less 20%
    }

    @Test
    void theTillUsesWhicheverPricingItHas() {                         // Strategy
        var till = new Till();
        assertEquals(300, till.charge(flatWhite));
        till.setPricing(Till.HAPPY_HOUR);
        assertEquals(240, till.charge(flatWhite));
        till.setPricing(p -> Math.max(0, p - 50));                    // loyalty card: 50p off
        assertEquals(250, till.charge(flatWhite));
    }

    @Test
    void anOrderMovesThroughItsStates() {                             // State
        var order = new Till().newOrder();
        order.advance();
        order.advance();
        assertInstanceOf(Ready.class, order.status());
    }

    @Test
    void aReadyOrderCannotBeCancelled() {                             // State
        var order = new Till().newOrder();
        order.advance();
        order.advance();
        assertThrows(IllegalStateException.class, order::cancel);
    }

    @Test
    void thePickupScreenHearsEveryChange() {                          // Observer
        var order = new Till().newOrder();
        List<String> screen = new ArrayList<>();
        Runnable unsubscribe = order.onChange(o -> screen.add(o.status().toString()));
        order.advance();
        order.advance();
        unsubscribe.run();
        order.advance();
        assertEquals(List.of("Preparing", "Ready"), screen);
    }

    @Test
    void visitorAndSwitchCountTheSameCups() {                         // Visitor
        Item deal = new MealDeal(List.of(new Extra(flatWhite, "oat milk", 40), croissant,
                new MealDeal(List.of(flatWhite, flatWhite))));
        assertEquals(3, deal.accept(new CupCounter()));
        assertEquals(3, Cups.cups(deal));
    }

    @Test
    void eachTillNumbersItsOwnOrders() {                              // no Singleton needed
        var till = new Till();
        till.newOrder();
        assertEquals(2, till.newOrder().number());
        assertEquals(1, new Till().newOrder().number());
    }
}
