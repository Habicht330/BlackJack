package blackjack.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CardTest {

    @Test
    void testCardValue() {
        assertEquals(10, new Card(Rank.KING, Suit.SPADES).rank().getValue());
        assertEquals(11, new Card(Rank.ACE, Suit.HEARTS).rank().getValue());
        assertEquals(2, new Card(Rank.TWO, Suit.CLUBS).rank().getValue());
    }

    @Test
    void testCardToString() {
        assertEquals("KING♠", new Card(Rank.KING, Suit.SPADES).toString());
    }

    @Test
    void testCardComparator() {
        List<Card> cards = new ArrayList<>(List.of(
                new Card(Rank.ACE, Suit.HEARTS),
                new Card(Rank.KING, Suit.SPADES),
                new Card(Rank.TWO, Suit.HEARTS)
        ));
        cards.sort(null);
        assertEquals(Suit.HEARTS, cards.get(0).suit());
        assertEquals(Rank.TWO, cards.get(0).rank());
    }

    @Test
    void testCardEquality() {
        Card c1 = new Card(Rank.ACE, Suit.SPADES);
        Card c2 = new Card(Rank.ACE, Suit.SPADES);
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());
    }
}