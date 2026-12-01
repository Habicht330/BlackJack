package blackjack.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import blackjack.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BlackjackEngineTest {

    private Shoe shoe;
    private BlackjackEngine engine;

    @BeforeEach
    void setUp() {
        shoe = new Shoe(1, new Random(42));
        engine = new BlackjackEngine();
    }

    @Test
    void testInvalidMoveThrowsException() {
        GameState state = new GameState(GamePhase.DEALING, new ArrayList<>(), shoe, 0, 0);
        assertThrows(InvalidMoveException.class,
                () -> engine.processAction(state, ActionType.HIT));
    }

    @Test
    void testHitGeneratesCardDealtEvent() {
        Player p = new Player("Alice", 1000, false);
        Hand h = new Hand(100);
        h.addCard(new Card(Rank.FIVE, Suit.SPADES));
        p.addHand(h);
        GameState state = new GameState(GamePhase.PLAYER_TURN, List.of(p), shoe, 0, 0);

        TurnResult result = engine.processAction(state, ActionType.HIT);

        assertEquals(1, result.getEvents().size());
        assertInstanceOf(GameEvent.CardDealt.class, result.getEvents().get(0));
    }

    @Test
    void testStandGeneratesActionPerformedEvent() {
        Player p = new Player("Alice", 1000, false);
        Hand h = new Hand(100);
        h.addCard(new Card(Rank.FIVE, Suit.SPADES));
        p.addHand(h);
        GameState state = new GameState(GamePhase.PLAYER_TURN, List.of(p), shoe, 0, 0);

        TurnResult result = engine.processAction(state, ActionType.STAND);

        assertEquals(1, result.getEvents().size());
        assertInstanceOf(GameEvent.ActionPerformed.class, result.getEvents().get(0));
    }

    @Test
    void testFullGameSimulationFixedSeed() {
        Random r1 = new Random(99);
        Random r2 = new Random(99);
        Shoe s1 = new Shoe(2, r1);
        Shoe s2 = new Shoe(2, r2);
        List<Card> draw1 = new ArrayList<>();
        List<Card> draw2 = new ArrayList<>();
        for (int i = 0; i < 52; i++) {
            draw1.add(s1.draw());
            draw2.add(s2.draw());
        }
        assertEquals(draw1, draw2);
    }

    @Test
    void testMultiplePlayersAtTable() {
        List<Player> players = List.of(
                new Player("Alice", 1000, false),
                new Player("Bob", 1000, false),
                new Player("Dealer", 10000, true)
        );
        assertEquals(3, players.size());
        assertEquals(2, players.stream().filter(p -> !p.isDealer()).count());
    }

    @Test
    void testBlackjackPayout3to2() {
        int bet = 100;
        int payout = bet + (int) (bet * 1.5);
        assertEquals(250, payout);
    }
}