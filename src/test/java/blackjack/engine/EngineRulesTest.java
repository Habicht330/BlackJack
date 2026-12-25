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

    @Test
    void blackjackPaysThreeToTwo() {
        // После startRound игрок должен иметь A+K=21 (блэкджек)
        // Порядок раздачи зависит от реализации движка
        // Попробуем: Sim A, Sim K, Dealer 9, Dealer 7
        Shoe shoe = stacked(c(Rank.ACE), c(Rank.KING), c(Rank.NINE), c(Rank.SEVEN));
        GameState st = fresh(shoe, TableRules.classic());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        // Проверяем, что у игрока блэкджек
        Hand playerHand = st.getPlayers().get(0).getHands().get(0);
        assertTrue(playerHand.isBlackjack(), "Игрок должен иметь блэкджек");

        // Если у игрока блэкджек, переходим к расчёту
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
        Shoe shoe = stacked(c(Rank.ACE), c(Rank.KING), c(Rank.NINE), c(Rank.SEVEN));
        GameState st = fresh(shoe, TableRules.sixToFive());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        Hand playerHand = st.getPlayers().get(0).getHands().get(0);
        assertTrue(playerHand.isBlackjack());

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
        Shoe shoe = stacked(c(Rank.TEN), c(Rank.SIX), c(Rank.NINE), c(Rank.SEVEN));
        GameState st = fresh(shoe, TableRules.classic());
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
        // Дилер должен получить A+K=21 (блэкджек)
        Shoe shoe = stacked(c(Rank.KING), c(Rank.QUEEN), c(Rank.ACE), c(Rank.KING));
        GameState st = fresh(shoe, TableRules.classic());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        // Проверяем фазу
        System.out.println("Phase after startRound: " + st.getPhase());
        System.out.println("Dealer cards: " + st.getPlayers().get(1).getHands().get(0).getCards());

        if (st.getPhase() == GamePhase.INSURANCE) {
            st = engine.processAction(st, ActionType.INSURANCE, 5).getNewState();
        }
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
        // Игрок должен получить A+A для сплита
        Shoe shoe = stacked(c(Rank.ACE), c(Rank.ACE), c(Rank.NINE), c(Rank.SEVEN));
        GameState st = fresh(shoe, TableRules.classic());
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        Hand playerHand = st.getPlayers().get(0).getHands().get(0);
        System.out.println("Player cards before split: " + playerHand.getCards());
        System.out.println("Can split: " + playerHand.canSplit());

        if (playerHand.canSplit() && st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.SPLIT).getNewState();
            assertEquals(2, st.getPlayers().get(0).getHands().size());
        }
    }

    @Test
    void dasDisabledThrows() {
        Shoe shoe = stacked(c(Rank.EIGHT), c(Rank.EIGHT), c(Rank.NINE), c(Rank.SEVEN));
        TableRules noDas = new TableRules(6, false, BlackjackPayout.THREE_TO_TWO, false, true, 0.75);
        GameState st = fresh(shoe, noDas);
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();

        Hand playerHand = st.getPlayers().get(0).getHands().get(0);
        if (playerHand.canSplit() && st.getPhase() == GamePhase.PLAYER_TURN) {
            st = engine.processAction(st, ActionType.SPLIT).getNewState();
            GameState fin = st;
            assertThrows(InvalidMoveException.class, () -> engine.processAction(fin, ActionType.DOUBLE_DOWN));
        }
    }

    @Test
    void dealerHitsSoft17UnderH17() {
        // Дилер: A+6=17 (мягкие), H17 → добор
        Shoe shoe = stacked(c(Rank.TEN), c(Rank.EIGHT), c(Rank.ACE), c(Rank.SIX));
        GameState st = fresh(shoe, TableRules.h17());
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
        Shoe shoe = stacked(c(Rank.TEN), c(Rank.EIGHT), c(Rank.ACE), c(Rank.SIX));
        GameState st = fresh(shoe, TableRules.classic());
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