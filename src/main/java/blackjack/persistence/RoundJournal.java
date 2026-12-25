package blackjack.persistence;

import java.util.List;
import java.util.Map;

/**
 * Журнал раунда: ставки + последовательность шагов.
 * @param bets ставки по именам
 * @param steps шаги (действие + сумма для страховки)
 */
public record RoundJournal(Map<String, Integer> bets, List<Step> steps) {
    /** Шаг журнала. @param action имя ActionType @param amount сумма */
    public record Step(String action, int amount) { }
}