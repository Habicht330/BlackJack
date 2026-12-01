package blackjack.engine;

import org.junit.jupiter.api.Test;
import blackjack.model.Card;
import blackjack.model.Rank;
import blackjack.model.Suit;

import static org.junit.jupiter.api.Assertions.*;

class GameEventTest {

    @Test
    void testCardDealtEquality() {
        GameEvent e1 = new GameEvent.CardDealt("Alice", 0,
                new Card(Rank.ACE, Suit.SPADES), false);
        GameEvent e2 = new GameEvent.CardDealt("Alice", 0,
                new Card(Rank.ACE, Suit.SPADES), false);
        assertEquals(e1, e2);
    }

    @Test
    void testMessageEquality() {
        GameEvent e1 = new GameEvent.Message("Bust!");
        GameEvent e2 = new GameEvent.Message("Bust!");
        assertEquals(e1, e2);
    }

    @Test
    void testDifferentEventsNotEqual() {
        GameEvent e1 = new GameEvent.Message("Hi");
        GameEvent e2 = new GameEvent.Message("Hello");
        assertNotEquals(e1, e2);
    }
}
