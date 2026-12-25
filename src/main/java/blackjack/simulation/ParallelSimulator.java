package blackjack.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

/**
 * Параллельный и однопоточный прогоны одних и тех же батчей.
 * Результат идентичен: батчи независимы (свой seed), а plus —
 * ассоциативно-коммутативная свёртка через Stream API.
 */
public class ParallelSimulator {

    /** Отчёт прогона. @param stats агрегат @param millis время @param threads потоки */
    public record Report(HandStats stats, long millis, int threads) { }

    private List<Callable<HandStats>> batches(SimConfig cfg) {
        List<Callable<HandStats>> tasks = new ArrayList<>();
        int left = cfg.totalHands();
        for (int i = 0; i < cfg.batchCount(); i++) {
            int n = Math.min(cfg.batchHands(), left);
            tasks.add(new BatchSimulator(cfg, i, n));
            left -= n;
        }
        return tasks;
    }

    /**
     * Прогон на пуле потоков.
     * @param cfg конфигурация
     * @return отчёт
     */
    public Report runParallel(SimConfig cfg) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(cfg.threads());
        long t0 = System.nanoTime();
        List<Future<HandStats>> futures = pool.invokeAll(batches(cfg));
        HandStats total = futures.stream()          // Stream API для агрегации
                .map(f -> {
                    try { return f.get(); }
                    catch (Exception e) { throw new RuntimeException(e); }
                })
                .reduce(HandStats.ZERO, HandStats::plus);
        pool.shutdown();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        return new Report(total, ms, cfg.threads());
    }

    /**
     * Однопоточный прогон тех же батчей (те же seed).
     * @param cfg конфигурация
     * @return отчёт
     */
    public Report runSequential(SimConfig cfg) {
        List<Callable<HandStats>> tasks = batches(cfg);
        long t0 = System.nanoTime();
        HandStats total = IntStream.range(0, tasks.size())
                .mapToObj(i -> {
                    try { return tasks.get(i).call(); }
                    catch (Exception e) { throw new RuntimeException(e); }
                })
                .reduce(HandStats.ZERO, HandStats::plus);
        long ms = (System.nanoTime() - t0) / 1_000_000;
        return new Report(total, ms, 1);
    }
}