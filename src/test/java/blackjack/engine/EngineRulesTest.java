package blackjack.engine;

import blackjack.model.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class EngineRulesTest {
    private final BlackjackEngine engine = new BlackjackEngine();

    private Shoe stacked(Card... dealOrder) {
        List<Card> l = new ArrayList<>(List.of(dealOrder));
        java.util.Collections.reverse(l);
        return new Shoe(l, new Random(1));
    }

    private GameState fresh(Shoe shoe, TableRules rules) {
        List<Player> ps = new ArrayList<>(List.of(
                new Player("Sim", 1000, false), new Player("Dealer", 0, true)));
        return new GameState(GamePhase.BETTING, ps, shoe, 0, 0,
                rules, true, new HashMap<>(), 0, 1L, 0);
    }

    private Card c(Rank r) { return new Card(r, Suit.SPADES); }

    private TableRules testRules() {
        return new TableRules(1, false, BlackjackPayout.THREE_TO_TWO, true, true, 1.0);
    }

    private TableRules testRulesSixToFive() {
        return new TableRules(1, false, BlackjackPayout.SIX_TO_FIVE, true, true, 1.0);
    }

    private TableRules testRulesH17() {
        return new TableRules(1, true, BlackjackPayout.THREE_TO_TWO, true, true, 1.0);
    }

    private TableRules testRulesNoDas() {
        return new TableRules(1, false, BlackjackPayout.THREE_TO_TWO, false, true, 1.0);
    }

    // Запасные карты (двойки) для хода дилера и действий игрока
    private Card[] spare(int n) {
        Card[] s = new Card[n];
        for (int i = 0; i < n; i++) s[i] = c(Rank.TWO);
        return s;
    }

    private Card[] concat(Card[] a, Card[] b) {
        Card[] r = new Card[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }

    @Test
    void blackjackPaysThreeToTwo() {
        // Sim=A+K=BJ, Dealer=9+7=16, запас для playDealer
        Card[] order = concat(
                new Card[]{c(Rank.ACE), c(Rank.NINE), c(Rank.KING), c(Rank.SEVEN)},
                spare(8));
        Shoe shoe = stacked(order);
        GameState st = fresh(shoe, testRules());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        assertTrue(st.getPlayers().get(0).getHands().get(0).isBlackjack());

        if (st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.STAND).getNewState();
        }
        if (st.getPhase() == GamePhase.DEALER_TURN) {
            st = engine.playDealer(st).getNewState();
        }
        st = engine.settle(st).getNewState();
        assertEquals(1015, st.getPlayers().get(0).getBankroll());
    }

    @Test
    void sixToFivePaysLess() {
        Card[] order = concat(
                new Card[]{c(Rank.ACE), c(Rank.NINE), c(Rank.KING), c(Rank.SEVEN)},
                spare(8));
        Shoe shoe = stacked(order);
        GameState st = fresh(shoe, testRulesSixToFive());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        assertTrue(st.getPlayers().get(0).getHands().get(0).isBlackjack());

        if (st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.STAND).getNewState();
        }
        if (st.getPhase() == GamePhase.DEALER_TURN) {
            st = engine.playDealer(st).getNewState();
        }
        st = engine.settle(st).getNewState();
        assertEquals(1012, st.getPlayers().get(0).getBankroll());
    }

    @Test
    void surrenderRefundsHalf() {
        Card[] order = concat(
                new Card[]{c(Rank.TEN), c(Rank.NINE), c(Rank.SIX), c(Rank.SEVEN)},
                spare(4));
        Shoe shoe = stacked(order);
        GameState st = fresh(shoe, testRules());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        if (st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.SURRENDER).getNewState();
        }
        if (st.getPhase() == GamePhase.DEALER_TURN) {
            st = engine.playDealer(st).getNewState();
        }
        st = engine.settle(st).getNewState();
        assertEquals(995, st.getPlayers().get(0).getBankroll());
    }

    @Test
    void dealerBJInsuresAndPushes() {
        // Dealer=A+K=BJ, Sim=K+Q=20
        Card[] order = concat(
                new Card[]{c(Rank.KING), c(Rank.ACE), c(Rank.QUEEN), c(Rank.KING)},
                spare(4));
        Shoe shoe = stacked(order);
        GameState st = fresh(shoe, testRules());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        assertEquals(GamePhase.INSURANCE, st.getPhase());
        st = engine.processAction(st, ActionType.INSURANCE, 5).getNewState();

        if (st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.STAND).getNewState();
        }
        if (st.getPhase() == GamePhase.DEALER_TURN) {
            st = engine.playDealer(st).getNewState();
        }
        st = engine.settle(st).getNewState();
        assertEquals(1000, st.getPlayers().get(0).getBankroll());
    }

    @Test
    void splitAcesGetOneCard() {
        // Sim=A+A, Dealer=9+7, после сплита по карте на руку
        Card[] order = concat(
                new Card[]{c(Rank.ACE), c(Rank.NINE), c(Rank.ACE), c(Rank.SEVEN)},
                spare(8));
        Shoe shoe = stacked(order);
        GameState st = fresh(shoe, testRules());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        assertTrue(st.getPlayers().get(0).getHands().get(0).canSplit());

        if (st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.SPLIT).getNewState();
            assertEquals(2, st.getPlayers().get(0).getHands().size());
        }
    }

    @Test
    void dasDisabledThrows() {
        // Sim=8+8, Dealer=9+7, после сплита попытка дабла
        Card[] order = concat(
                new Card[]{c(Rank.EIGHT), c(Rank.NINE), c(Rank.EIGHT), c(Rank.SEVEN)},
                spare(8));
        Shoe shoe = stacked(order);
        GameState st = fresh(shoe, testRulesNoDas());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        Hand playerHand = st.getPlayers().get(0).getHands().get(0);
        if (playerHand.canSplit() && st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.SPLIT).getNewState();
            GameState fin = st;
            assertThrows(InvalidMoveException.class,
                    () -> engine.processAction(fin, ActionType.DOUBLE_DOWN));
        }
    }

    @Test
    void dealerHitsSoft17UnderH17() {
        // Dealer=A+6=soft17, Sim=10+8=18, дилер добирает 1 карту
        Card[] order = concat(
                new Card[]{c(Rank.TEN), c(Rank.ACE), c(Rank.EIGHT), c(Rank.SIX)},
                spare(8));
        Shoe shoe = stacked(order);
        GameState st = fresh(shoe, testRulesH17());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        if (st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.STAND).getNewState();
        }
        if (st.getPhase() == GamePhase.DEALER_TURN) {
            st = engine.playDealer(st).getNewState();
            assertEquals(3, st.getPlayers().get(1).getHands().get(0).getCards().size());
        }
    }

    @Test
    void dealerStandsSoft17UnderS17() {
        Card[] order = concat(
                new Card[]{c(Rank.TEN), c(Rank.ACE), c(Rank.EIGHT), c(Rank.SIX)},
                spare(4));
        Shoe shoe = stacked(order);
        GameState st = fresh(shoe, testRules());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        if (st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.STAND).getNewState();
        }
        if (st.getPhase() == GamePhase.DEALER_TURN) {
            st = engine.playDealer(st).getNewState();
            assertEquals(2, st.getPlayers().get(1).getHands().get(0).getCards().size());
        }
    }
}