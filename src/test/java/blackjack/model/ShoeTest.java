package blackjack.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ShoeTest {

    @Test
    void testShoeSize() {
        Shoe shoe = new Shoe(1, new Random(1));
        assertEquals(52, shoe.remainingCards());
    }

    @Test
    void testShoeReproducibility() {
        Shoe s1 = new Shoe(1, new Random(123));
        Shoe s2 = new Shoe(1, new Random(123));
        for (int i = 0; i < 10; i++) {
            assertEquals(s1.draw(), s2.draw());
        }
    }

    @Test
    void testDrawReducesCount() {
        Shoe shoe = new Shoe(1, new Random(1));
        int before = shoe.remainingCards();
        shoe.draw();
        assertEquals(before - 1, shoe.remainingCards());
    }

    @Test
    void testEmptyShoeThrows() {
        Shoe shoe = new Shoe(1, new Random(1));
        for (int i = 0; i < 52; i++) shoe.draw();
        assertThrows(IllegalStateException.class, shoe::draw);
    }
}