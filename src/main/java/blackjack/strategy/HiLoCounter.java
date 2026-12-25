package blackjack.strategy;

import blackjack.model.Card;
import blackjack.model.Rank;

import java.util.EnumMap;
import java.util.Map;

/**
 * Счёт Хай-Лоу: 2-6 = +1, 7-9 = 0, 10/J/Q/K/A = -1.
 * Подписан на события раздачи (механику не трогает).
 * True count = running count / остаток колод.
 */
public class HiLoCounter {
    private static final Map<Rank, Integer> VALUES = new EnumMap<>(Rank.class);
    static {
        for (Rank r : Rank.values()) {
            int v = r.getValue();
            VALUES.put(r, r == Rank.ACE || v == 10 ? -1 : v <= 6 ? 1 : 0);
        }
    }
    private int runningCount;

    /** Учитывает вышедшую карту. @param card карта */
    public void observe(Card card) { runningCount += VALUES.get(card.rank()); }

    /**
     * Истинный счёт.
     * @param remainingCards остаток карт в башмаке
     * @return running count / колоды
     */
    public double trueCount(int remainingCards) {
        double decks = Math.max(remainingCards, 1) / 52.0;
        return runningCount / decks;
    }

    /** Сброс при перетасовке. */
    public void reset() { runningCount = 0; }

    /** @return текущий running count */
    public int runningCount() { return runningCount; }
}