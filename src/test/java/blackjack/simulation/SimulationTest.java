package blackjack.simulation;

import blackjack.engine.TableRules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {

    @Test void parallelEqualsSequential() throws Exception {
        SimConfig cfg = new SimConfig(20_000, 4, 42L, 5_000, TableRules.classic(), false, 10);
        ParallelSimulator sim = new ParallelSimulator();
        var par = sim.runParallel(cfg);
        var seq = sim.runSequential(cfg);
        assertEquals(seq.stats(), par.stats()); // тот же seed → та же партия
    }

    @Test void differentSeedsDiffer() throws Exception {
        ParallelSimulator sim = new ParallelSimulator();
        var a = sim.runParallel(new SimConfig(10_000, 2, 1L, 5_000, TableRules.classic(), false, 10));
        var b = sim.runParallel(new SimConfig(10_000, 2, 2L, 5_000, TableRules.classic(), false, 10));
        assertNotEquals(a.stats(), b.stats());
    }

    @Test void statsMergeAndEdge() {
        HandStats a = new HandStats(10, 1000, 990, 5, 4, 1, 1, 2, 0);
        HandStats b = new HandStats(10, 1000, 1010, 6, 3, 1, 1, 1, 0);
        HandStats m = a.plus(b);
        assertEquals(20, m.hands());
        assertEquals(2000, m.wagered());
        assertEquals(2000, m.returned());
        assertEquals(0.0, m.houseEdge(), 1e-9);
        assertEquals(0.01, a.houseEdge(), 1e-9);
    }

    @Test void countingChangesResults() throws Exception {
        ParallelSimulator sim = new ParallelSimulator();
        var flat = sim.runParallel(new SimConfig(20_000, 2, 42L, 5_000, TableRules.classic(), false, 10));
        var cnt = sim.runParallel(new SimConfig(20_000, 2, 42L, 5_000, TableRules.classic(), true, 10));
        assertNotEquals(flat.stats().wagered(), cnt.stats().wagered()); // разброс ставок меняет оборот
    }

    @Test void sixToFiveWorseForPlayer() throws Exception {
        ParallelSimulator sim = new ParallelSimulator();
        var classic = sim.runParallel(new SimConfig(50_000, 4, 42L, 10_000, TableRules.classic(), false, 10));
        var sixFive = sim.runParallel(new SimConfig(50_000, 4, 42L, 10_000, TableRules.sixToFive(), false, 10));
        assertTrue(sixFive.stats().houseEdge() > classic.stats().houseEdge());
    }
}