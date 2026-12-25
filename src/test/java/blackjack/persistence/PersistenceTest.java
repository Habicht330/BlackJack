package blackjack.persistence;

import blackjack.engine.*;
import blackjack.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PersistenceTest {

    /** Башмак с заданным порядком раздачи (draw берёт с конца). */
    private Shoe stacked(Card... dealOrder) {
        List<Card> l = new ArrayList<>(List.of(dealOrder));
        java.util.Collections.reverse(l);
        return new Shoe(l, new Random(1));
    }

    private GameState fresh(Shoe shoe, long seed) {
        List<Player> ps = new ArrayList<>(List.of(
                new Player("Sim", 1000, false), new Player("Dealer", 0, true)));
        return new GameState(GamePhase.BETTING, ps, shoe, 0, 0,
                TableRules.classic(), true, new HashMap<>(), 0, seed, 0);
    }

    @Test
    void jsonRoundTripLossless(@TempDir Path dir) throws Exception {
        BlackjackEngine engine = new BlackjackEngine();
        GameState st = fresh(new Shoe(6, new Random(42)), 42L);
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();
        JsonStateStore store = new JsonStateStore();
        Path f = dir.resolve("state.json");
        store.save(st, f);
        GameState loaded = store.load(f);
        assertEquals(store.toCanonicalJson(st), store.toCanonicalJson(loaded));
    }

    @Test
    void loadedShoeDealsSameCards() throws Exception {
        BlackjackEngine engine = new BlackjackEngine();
        GameState st = fresh(new Shoe(6, new Random(7)), 7L);
        st = engine.startRound(st, Map.of("Sim", 10)).getNewState();
        JsonStateStore store = new JsonStateStore();
        GameState loaded = store.load(writeTemp(st, store));
        Card a = st.getShoe().draw();
        Card b = loaded.getShoe().draw();
        assertEquals(a, b); // порядок сохранён → будущие раздачи идентичны
    }

    private Path writeTemp(GameState st, JsonStateStore store) throws Exception {
        Path f = java.nio.file.Files.createTempFile("state", ".json");
        store.save(st, f);
        return f;
    }

    @Test
    void replayJournalReproducesPosition() throws Exception {
        long seed = 42L;
        TableRules rules = TableRules.classic();
        BlackjackEngine engine = new BlackjackEngine();
        // живая партия с записью журнала
        List<RoundJournal> journal = new ArrayList<>();
        GameState st = fresh(new Shoe(rules.decks(), new Random(seed)), seed);
        for (int r = 0; r < 3; r++) {
            List<RoundJournal.Step> steps = new ArrayList<>();
            st = engine.startRound(st, Map.of("Sim", 10)).getNewState();
            while (st.getPhase() == GamePhase.INSURANCE) {
                steps.add(new RoundJournal.Step("INSURANCE", 0));
                st = engine.processAction(st, ActionType.INSURANCE, 0).getNewState();
            }
            while (st.getPhase() == GamePhase.PLAYER_TURN) {
                ActionType a = st.getCurrentHandIndex() == 0 && r == 0 ? ActionType.HIT : ActionType.STAND;
                steps.add(new RoundJournal.Step(a.name(), 0));
                st = engine.processAction(st, a).getNewState();
            }
            if (st.getPhase() == GamePhase.DEALER_TURN) st = engine.playDealer(st).getNewState();
            st = engine.settle(st).getNewState();
            journal.add(new RoundJournal(Map.of("Sim", 10), steps));
        }
        GameState replayed = new ReplayService().replay(seed, rules, 1000, journal);
        JsonStateStore store = new JsonStateStore();
        assertEquals(store.toCanonicalJson(st), store.toCanonicalJson(replayed));
    }
}