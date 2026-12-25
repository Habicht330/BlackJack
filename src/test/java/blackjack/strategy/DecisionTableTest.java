package blackjack.strategy;

import blackjack.engine.ActionType;
import blackjack.engine.TableRules;
import blackjack.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DecisionTableTest {
    private final TableRules rules = TableRules.classic();
    private final Card up10 = new Card(Rank.TEN, Suit.SPADES);
    private final Card up3 = new Card(Rank.THREE, Suit.HEARTS);
    private final Card up9 = new Card(Rank.NINE, Suit.CLUBS);
    private final Card up6 = new Card(Rank.SIX, Suit.DIAMONDS);

    private Hand hand(Card... cards) {
        Hand h = new Hand(10);
        for (Card c : cards) h.addCard(c);
        return h;
    }

    @Test void hard16vs10surrenders() {
        Hand h = hand(new Card(Rank.TEN, Suit.SPADES), new Card(Rank.SIX, Suit.HEARTS));
        assertEquals(ActionType.SURRENDER, BasicStrategyTable.decide(h, up10, rules, true));
    }

    @Test void hard16vs10noSurrenderHits() {
        Hand h = hand(new Card(Rank.TEN, Suit.SPADES), new Card(Rank.SIX, Suit.HEARTS));
        assertEquals(ActionType.HIT, BasicStrategyTable.decide(h, up10, TableRules.noSurrender(), true));
    }

    @Test void hard11vs10doubles() {
        Hand h = hand(new Card(Rank.SIX, Suit.SPADES), new Card(Rank.FIVE, Suit.HEARTS));
        assertEquals(ActionType.DOUBLE_DOWN, BasicStrategyTable.decide(h, up10, rules, true));
    }

    @Test void hard11afterHitFallsBackToHit() {
        Hand h = hand(new Card(Rank.THREE, Suit.SPADES), new Card(Rank.THREE, Suit.HEARTS), new Card(Rank.FIVE, Suit.CLUBS));
        assertEquals(ActionType.HIT, BasicStrategyTable.decide(h, up10, rules, true));
    }

    @Test void soft18vs9hits() {
        Hand h = hand(new Card(Rank.ACE, Suit.SPADES), new Card(Rank.SEVEN, Suit.HEARTS));
        assertEquals(ActionType.HIT, BasicStrategyTable.decide(h, up9, rules, true));
    }

    @Test void soft18vs3doubleOrStand() {
        Hand h = hand(new Card(Rank.ACE, Suit.SPADES), new Card(Rank.SEVEN, Suit.HEARTS));
        assertEquals(ActionType.DOUBLE_DOWN, BasicStrategyTable.decide(h, up3, rules, true));
        h.addCard(new Card(Rank.TWO, Suit.CLUBS)); // 3 карты — дабл нельзя → DS→Stand? нет: A7+2=soft20 → S
        assertEquals(ActionType.STAND, BasicStrategyTable.decide(h, up3, rules, true));
    }

    @Test void eightsAlwaysSplit() {
        Hand h = hand(new Card(Rank.EIGHT, Suit.SPADES), new Card(Rank.EIGHT, Suit.HEARTS));
        assertEquals(ActionType.SPLIT, BasicStrategyTable.decide(h, up10, rules, true));
    }

    @Test void fivesNeverSplit() {
        Hand h = hand(new Card(Rank.FIVE, Suit.SPADES), new Card(Rank.FIVE, Suit.HEARTS));
        assertEquals(ActionType.DOUBLE_DOWN, BasicStrategyTable.decide(h, up6, rules, true));
    }

    @Test void tensStand() {
        Hand h = hand(new Card(Rank.KING, Suit.SPADES), new Card(Rank.QUEEN, Suit.HEARTS));
        assertEquals(ActionType.STAND, BasicStrategyTable.decide(h, up6, rules, true));
    }

    @Test void hard12vs4standsVs2hits() {
        Hand h = hand(new Card(Rank.TEN, Suit.SPADES), new Card(Rank.TWO, Suit.HEARTS));
        assertEquals(ActionType.STAND, BasicStrategyTable.decide(h, new Card(Rank.FOUR, Suit.CLUBS), rules, true));
        assertEquals(ActionType.HIT, BasicStrategyTable.decide(h, new Card(Rank.TWO, Suit.CLUBS), rules, true));
    }
}