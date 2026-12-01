package s10.coffee;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Lecture 10 pull, fix, push. Remove {@code @Disabled} from one test at a time, make it pass,
 * then commit and push.
 */
class ExerciseTest {
    Item flatWhite = new Drink("Flat white", 300);

    /*
     * 1. Decorator. Add a record Large to Item.java that wraps any item, adds 20% to its price
     *    and puts "Large " in front of its name. Then uncomment the test. The compiler will
     *    show you two more places to change. Why does it know about them?
     */
    @Disabled("Exercise 1")
    @Test
    void largeIsADecorator() {
        // Item big = new Large(new Extra(flatWhite, "oat milk", 40));
        // assertEquals(408, big.price());
        // assertEquals("Large Flat white + oat milk", big.name());
        // assertEquals(1, Cups.cups(big));
    }

    /*
     * 2. State. The shop now lets you cancel while your drink is being made, but not once it
     *    is ready. Add one method to one class in Order.java.
     */
    @Disabled("Exercise 2")
    @Test
    void canCancelWhilePreparingButNotWhenReady() {
        var preparing = new Till().newOrder();
        preparing.advance();
        preparing.cancel();
        assertInstanceOf(Cancelled.class, preparing.status());

        var ready = new Till().newOrder();
        ready.advance();
        ready.advance();
        assertThrows(IllegalStateException.class, ready::cancel);
    }

    /*
     * 3. Stretch: Visitor or switch. Write static String receipt(Item item) in a new class
     *    Receipt: one line per item, "name price", with a meal deal's contents indented by two
     *    spaces under it. Prices as pence for now.
     */
    @Disabled("Exercise 3")
    @Test
    void receiptListsAMealDealsContents() {
        Item deal = new MealDeal(List.of(flatWhite, new Food("Croissant", 250)));
        // assertEquals("""
        //         Meal deal 440
        //           Flat white 300
        //           Croissant 250
        //         """, Receipt.receipt(deal));
    }
}
