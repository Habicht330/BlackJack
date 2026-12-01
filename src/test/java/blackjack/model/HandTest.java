package blackjack.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HandTest {

    @Test
    void testHandValueWithAces() {
        Hand hand = new Hand(10);
        hand.addCard(new Card(Rank.ACE, Suit.SPADES));
        hand.addCard(new Card(Rank.EIGHT, Suit.HEARTS));
        assertEquals(19, hand.calculateValue());

        hand.addCard(new Card(Rank.FIVE, Suit.DIAMONDS));
        assertEquals(14, hand.calculateValue());
    }

    @Test
    void testBlackjackDetection() {
        Hand hand = new Hand(10);
        hand.addCard(new Card(Rank.ACE, Suit.SPADES));
        hand.addCard(new Card(Rank.KING, Suit.HEARTS));
        assertTrue(hand.isBlackjack());
    }

    @Test
    void testNotBlackjackWithThreeCards() {
        Hand hand = new Hand(10);
        hand.addCard(new Card(Rank.ACE, Suit.SPADES));
        hand.addCard(new Card(Rank.SEVEN, Suit.HEARTS));
        hand.addCard(new Card(Rank.THREE, Suit.DIAMONDS));
        assertFalse(hand.isBlackjack());
        assertEquals(21, hand.calculateValue());
    }

    @Test
    void testBustDetection() {
        Hand hand = new Hand(10);
        hand.addCard(new Card(Rank.KING, Suit.SPADES));
        hand.addCard(new Card(Rank.QUEEN, Suit.HEARTS));
        hand.addCard(new Card(Rank.TWO, Suit.DIAMONDS));
        assertTrue(hand.isBusted());
    }

    @Test
    void testDoubleDownBetMultiplication() {
        Hand hand = new Hand(10);
        hand.addCard(new Card(Rank.FIVE, Suit.SPADES));
        hand.addCard(new Card(Rank.FIVE, Suit.HEARTS));
        hand.doubleDown();
        assertEquals(20, hand.getBet());
        assertTrue(hand.isStanding());
    }

    @Test
    void testCanSplitOnlyOnPair() {
        Hand hand = new Hand(10);
        hand.addCard(new Card(Rank.EIGHT, Suit.SPADES));
        hand.addCard(new Card(Rank.EIGHT, Suit.HEARTS));
        assertTrue(hand.canSplit());

        Hand hand2 = new Hand(10);
        hand2.addCard(new Card(Rank.EIGHT, Suit.SPADES));
        hand2.addCard(new Card(Rank.NINE, Suit.HEARTS));
        assertFalse(hand2.canSplit());
    }

    @Test
    void testSurrender() {
        Hand hand = new Hand(10);
        hand.addCard(new Card(Rank.FIVE, Suit.SPADES));
        hand.addCard(new Card(Rank.SIX, Suit.HEARTS));
        hand.surrender();
        assertTrue(hand.isSurrendered());
        assertFalse(hand.canHit());
    }

    @Test
    void testMultipleAces() {
        Hand hand = new Hand(10);
        hand.addCard(new Card(Rank.ACE, Suit.SPADES));
        hand.addCard(new Card(Rank.ACE, Suit.HEARTS));
        hand.addCard(new Card(Rank.ACE, Suit.DIAMONDS));
        hand.addCard(new Card(Rank.EIGHT, Suit.CLUBS));
        assertEquals(21, hand.calculateValue());
    }
}