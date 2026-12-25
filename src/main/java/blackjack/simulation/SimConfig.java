package blackjack.simulation;

import blackjack.engine.TableRules;

/**
 * Конфигурация симуляции.
 * @param totalHands всего раздач
 * @param threads размер пула
 * @param seed мастер-зерно
 * @param batchHands раздач в одной задаче
 * @param rules правила стола
 * @param counting включать счёт Хай-Лоу и разброс ставок
 * @param baseBet базовый юнит ставки (кратен 10)
 */
public record SimConfig(int totalHands, int threads, long seed, int batchHands,
                        TableRules rules, boolean counting, int baseBet) {

    /** Число батчей. */
    public int batchCount() { return (totalHands + batchHands - 1) / batchHands; }

    /**
     * Зерно батча i — детерминированно от мастер-зерна.
     * @param i индекс батча
     * @return независимый seed
     */
    public long batchSeed(int i) { return seed * 1_000_003L + i; }
}