package blackjack.strategy;

import org.junit.jupiter.api.Test;
import blackjack.engine.ActionType;
import blackjack.model.*;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BasicStrategyTest {

    private final BasicStrategy strategy = new BasicStrategy();
    private final Random random = new Random(42);

    @Test
    void testShouldDoubleOn11() {
        Hand hand = new Hand(100);
        hand.addCard(new Card(Rank.FIVE, Suit.SPADES));
        hand.addCard(new Card(Rank.SIX, Suit.HEARTS));
        Card dealerUp = new Card(Rank.TEN, Suit.CLUBS);
        assertEquals(ActionType.DOUBLE_DOWN, strategy.decide(hand, dealerUp, random));
    }

    @Test
    void testShouldHitOn16() {
        Hand hand = new Hand(100);
        hand.addCard(new Card(Rank.TEN, Suit.SPADES));
        hand.addCard(new Card(Rank.SIX, Suit.HEARTS));
        Card dealerUp = new Card(Rank.TEN, Suit.CLUBS);
        assertEquals(ActionType.HIT, strategy.decide(hand, dealerUp, random));
    }

    @Test
    void testShouldStandOn17() {
        Hand hand = new Hand(100);
        hand.addCard(new Card(Rank.TEN, Suit.SPADES));
        hand.addCard(new Card(Rank.SEVEN, Suit.HEARTS));
        Card dealerUp = new Card(Rank.TEN, Suit.CLUBS);
        assertEquals(ActionType.STAND, strategy.decide(hand, dealerUp, random));
    }
}