package blackjack.strategy;

import blackjack.engine.ActionType;
import blackjack.engine.TableRules;
import blackjack.model.Card;
import blackjack.model.Hand;
import blackjack.model.Rank;

import java.util.EnumMap;
import java.util.Map;

/**
 * Полная базовая стратегия таблицей решений (multi-deck, S17, DAS, LS).
 * Строки записаны как в опубликованных таблицах: столбцы — карта дилера 2..A.
 * Коллекции: EnumMap для пар. При H17 используется та же таблица
 * (консервативная оценка преимущества казино).
 */
public final class BasicStrategyTable {

    private static final Map<Rank, StrategyCell[]> PAIRS = new EnumMap<>(Rank.class);
    private static final StrategyCell[][] HARD = new StrategyCell[22][];
    private static final StrategyCell[][] SOFT = new StrategyCell[10][];

    static {
        // Hard 5..21 (столбцы: 2 3 4 5 6 7 8 9 10 A)
        for (int v = 5; v <= 8; v++) HARD[v] = row("H H H H H H H H H H");
        HARD[9]  = row("H H D D D H H H H H");
        HARD[10] = row("D D D D D D D D H H");
        HARD[11] = row("D D D D D D D D D H");
        HARD[12] = row("H H S S S H H H H H");
        HARD[13] = row("S S S S S H H H H H");
        HARD[14] = row("S S S S S H H H H H");
        HARD[15] = row("S S S S S H H H R H");
        HARD[16] = row("S S S S S H H R R R");
        for (int v = 17; v <= 21; v++) HARD[v] = row("S S S S S S S S S S");
        // Soft: индекс = kicker (A,2=2 .. A,9=9)
        SOFT[2] = row("H H H D D H H H H H");
        SOFT[3] = row("H H H D D H H H H H");
        SOFT[4] = row("H H D D D H H H H H");
        SOFT[5] = row("H H D D D H H H H H");
        SOFT[6] = row("H D D D D H H H H H");
        SOFT[7] = row("S DS DS DS DS S S H H H");
        SOFT[8] = row("S S S S S S S S S S");
        SOFT[9] = row("S S S S S S S S S S");
        // Pairs
        PAIRS.put(Rank.TWO,   row("P P P P P P H H H H"));
        PAIRS.put(Rank.THREE, row("P P P P P P H H H H"));
        PAIRS.put(Rank.FOUR,  row("H H H P P H H H H H"));
        PAIRS.put(Rank.FIVE,  row("D D D D D D D D H H"));
        PAIRS.put(Rank.SIX,   row("P P P P P H H H H H"));
        PAIRS.put(Rank.SEVEN, row("P P P P P P H H H H"));
        PAIRS.put(Rank.EIGHT, row("P P P P P P P P P P"));
        PAIRS.put(Rank.NINE,  row("P P P P P S P P S S"));
        PAIRS.put(Rank.TEN,   row("S S S S S S S S S S"));
        PAIRS.put(Rank.JACK,  row("S S S S S S S S S S"));
        PAIRS.put(Rank.QUEEN, row("S S S S S S S S S S"));
        PAIRS.put(Rank.KING,  row("S S S S S S S S S S"));
        PAIRS.put(Rank.ACE,   row("P P P P P P P P P P"));
    }

    private BasicStrategyTable() { }

    private static StrategyCell[] row(String s) {
        String[] parts = s.split(" ");
        StrategyCell[] r = new StrategyCell[10];
        for (int i = 0; i < 10; i++) r[i] = StrategyCell.valueOf(parts[i]);
        return r;
    }

    /** Индекс столбца дилера: 2..9 → 0..7, 10/J/Q/K → 8, A → 9. */
    private static int dealerIdx(Card up) {
        if (up.rank() == Rank.ACE) return 9;
        int v = up.rank().getValue();
        return v >= 10 ? 8 : v - 2;
    }

    /**
     * Выбирает действие по таблице.
     * @param hand рука
     * @param dealerUp открытая карта дилера
     * @param rules правила стола
     * @param splitAllowed разрешён ли сплит (лимит рук)
     * @return действие
     */
    public static ActionType decide(Hand hand, Card dealerUp, TableRules rules, boolean splitAllowed) {
        int idx = dealerIdx(dealerUp);
        boolean canDouble = hand.canDouble() && (rules.doubleAfterSplit() || !hand.isFromSplit());
        boolean canSplit = hand.canSplit() && splitAllowed && !hand.isSplitAces();
        boolean canSurr = rules.surrenderAllowed() && hand.getCards().size() == 2 && !hand.isFromSplit();

        if (canSplit) {
            StrategyCell cell = PAIRS.get(hand.getCards().get(0).rank())[idx];
            return cell.resolve(canDouble, true, canSurr);
        }
        int v = hand.calculateValue();
        if (hand.isSoft() && v >= 13 && v <= 20) {
            return SOFT[v - 11][idx].resolve(canDouble, false, canSurr);
        }
        int hv = Math.max(5, Math.min(21, v));
        return HARD[hv][idx].resolve(canDouble, false, canSurr);
    }
}