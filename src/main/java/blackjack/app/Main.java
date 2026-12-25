package blackjack.app;

import blackjack.engine.TableRules;
import blackjack.simulation.ParallelSimulator;
import blackjack.simulation.RulesTournament;
import blackjack.simulation.SimConfig;

import java.util.Scanner;

/**
 * Точка входа: демо, миллион раздач (parallel vs sequential),
 * турнир правил, счёт Хай-Лоу.
 */
public class Main {

    /** @param args аргументы (не используются) */
    public static void main(String[] args) throws Exception {
        Scanner in = new Scanner(System.in);
        int threads = Runtime.getRuntime().availableProcessors();
        System.out.println("Доступно ядер: " + threads);
        while (true) {
            System.out.println("""
                    
                    1) Миллион раздач: пул потоков vs однопоточно
                    2) Турнир правил стола (преимущество казино)
                    3) Счёт Хай-Лоу: разброс ставок vs плоская ставка
                    0) Выход""");
            String c = in.nextLine().trim();
            switch (c) {
                case "1" -> million(threads);
                case "2" -> tournament(threads);
                case "3" -> counting(threads);
                case "0" -> { return; }
                default -> System.out.println("Неизвестный пункт");
            }
        }
    }

    private static void million(int threads) throws Exception {
        SimConfig cfg = new SimConfig(1_000_000, threads, 42L, 50_000, TableRules.classic(), false, 10);
        ParallelSimulator sim = new ParallelSimulator();
        var par = sim.runParallel(cfg);
        var seq = sim.runSequential(cfg);
        System.out.printf("Параллельно (%d потоков): %d мс, edge=%.4f%%%n",
                threads, par.millis(), par.stats().houseEdge() * 100);
        System.out.printf("Однопоточно:            %d мс, edge=%.4f%%%n",
                seq.millis(), seq.stats().houseEdge() * 100);
        System.out.println("Статистики идентичны: " + par.stats().equals(seq.stats()));
        System.out.printf("Ускорение: %.2fx%n", seq.millis() / (double) Math.max(1, par.millis()));
    }

    private static void tournament(int threads) throws Exception {
        var results = new RulesTournament().run(250_000, threads, 42L);
        System.out.printf("%-32s %12s %10s%n", "Правила", "Раздач", "Edge казино");
        for (var e : results)
            System.out.printf("%-32s %12d %9.4f%%%n",
                    e.name(), e.stats().hands(), e.stats().houseEdge() * 100);
    }

    private static void counting(int threads) throws Exception {
        ParallelSimulator sim = new ParallelSimulator();
        var flat = sim.runParallel(new SimConfig(1_000_000, threads, 42L, 50_000, TableRules.classic(), false, 10));
        var count = sim.runParallel(new SimConfig(1_000_000, threads, 42L, 50_000, TableRules.classic(), true, 10));
        System.out.printf("Плоская ставка: edge казино %.4f%%%n", flat.stats().houseEdge() * 100);
        System.out.printf("Хай-Лоу 1-8:    edge казино %.4f%% (отрицательный = преимущество игрока)%n",
                count.stats().houseEdge() * 100);
    }
}