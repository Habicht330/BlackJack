package blackjack.simulation;

import blackjack.engine.TableRules;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Турнир правил: один и тот же seed и стратегия, разные правила стола.
 * Сортировка по преимуществу казино (Comparator).
 */
public class RulesTournament {

    /** Строка результата. @param name правила @param stats статистика */
    public record Entry(String name, HandStats stats) { }

    /**
     * Прогоняет пресеты правил.
     * @param handsPerRule раздач на пресет
     * @param threads потоки
     * @param seed мастер-зерно
     * @return отсортированный список (лучше для игрока — выше)
     */
    public List<Entry> run(int handsPerRule, int threads, long seed) throws Exception {
        Map<String, TableRules> presets = Map.of(
                "1 колода, S17, 3:2", TableRules.singleDeck(),
                "6 колод, S17, 3:2 (классика)", TableRules.classic(),
                "8 колод, S17, 3:2", TableRules.eightDecks(),
                "6 колод, H17, 3:2", TableRules.h17(),
                "6 колод, S17, без сдачи", TableRules.noSurrender(),
                "6 колод, S17, 6:5", TableRules.sixToFive());
        ParallelSimulator sim = new ParallelSimulator();
        return presets.entrySet().stream()
                .map(e -> {
                    try {
                        SimConfig cfg = new SimConfig(handsPerRule, threads, seed, 50_000,
                                e.getValue(), false, 10);
                        return new Entry(e.getKey(), sim.runParallel(cfg).stats());
                    } catch (Exception ex) { throw new RuntimeException(ex); }
                })
                .sorted(Comparator.comparingDouble(en -> en.stats().houseEdge()))
                .toList();
    }
}