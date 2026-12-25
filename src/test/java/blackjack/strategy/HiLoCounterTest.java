package blackjack.strategy;

import blackjack.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HiLoCounterTest {

    @Test void lowCardsPlusOne() {
        HiLoCounter c = new HiLoCounter();
        c.observe(new Card(Rank.TWO, Suit.SPADES));
        c.observe(new Card(Rank.SIX, Suit.HEARTS));
        assertEquals(2, c.runningCount());
    }

    @Test void highCardsMinusOne() {
        HiLoCounter c = new HiLoCounter();
        c.observe(new Card(Rank.KING, Suit.SPADES));
        c.observe(new Card(Rank.ACE, Suit.HEARTS));
        assertEquals(-2, c.runningCount());
    }

    @Test void middleCardsZero() {
        HiLoCounter c = new HiLoCounter();
        c.observe(new Card(Rank.SEVEN, Suit.SPADES));
        c.observe(new Card(Rank.NINE, Suit.HEARTS));
        assertEquals(0, c.runningCount());
    }

    @Test void trueCountDividesByDecks() {
        HiLoCounter c = new HiLoCounter();
        for (int i = 0; i < 6; i++) c.observe(new Card(Rank.TWO, Suit.SPADES));
        assertEquals(3.0, c.trueCount(104), 1e-9); // RC=6, 2 колоды
    }

    @Test void resetOnShuffle() {
        HiLoCounter c = new HiLoCounter();
        c.observe(new Card(Rank.TWO, Suit.SPADES));
        c.reset();
        assertEquals(0, c.runningCount());
    }

    @Test void betSpreadBounds() {
        assertEquals(1, BetSpread.unitsFor(0.5));
        assertEquals(1, BetSpread.unitsFor(1.9));
        assertEquals(4, BetSpread.unitsFor(4.2));
        assertEquals(8, BetSpread.unitsFor(12.0)); // потолок
    }
}