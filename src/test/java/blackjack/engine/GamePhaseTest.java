package blackjack.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GamePhaseTest {

    @Test
    void testBettingAllowsPlaceBet() {
        assertTrue(GamePhase.BETTING.allows(ActionType.PLACE_BET));
        assertTrue(GamePhase.BETTING.allows(ActionType.INSURANCE));
        assertFalse(GamePhase.BETTING.allows(ActionType.HIT));
    }

    @Test
    void testPlayerTurnAllowsPlayerActions() {
        assertTrue(GamePhase.PLAYER_TURN.allows(ActionType.HIT));
        assertTrue(GamePhase.PLAYER_TURN.allows(ActionType.STAND));
        assertTrue(GamePhase.PLAYER_TURN.allows(ActionType.DOUBLE_DOWN));
        assertTrue(GamePhase.PLAYER_TURN.allows(ActionType.SPLIT));
        assertTrue(GamePhase.PLAYER_TURN.allows(ActionType.SURRENDER));
        assertFalse(GamePhase.PLAYER_TURN.allows(ActionType.PLACE_BET));
    }

    @Test
    void testDealerTurnAllowsNoActions() {
        assertFalse(GamePhase.DEALER_TURN.allows(ActionType.HIT));
        assertFalse(GamePhase.DEALER_TURN.allows(ActionType.STAND));
    }

    @Test
    void testPhaseTransitions() {
        assertEquals(GamePhase.DEALING, GamePhase.BETTING.next());
        assertEquals(GamePhase.PLAYER_TURN, GamePhase.DEALING.next());
        assertEquals(GamePhase.DEALER_TURN, GamePhase.PLAYER_TURN.next());
        assertEquals(GamePhase.SETTLEMENT, GamePhase.DEALER_TURN.next());
        assertEquals(GamePhase.BETTING, GamePhase.SETTLEMENT.next());
    }
}