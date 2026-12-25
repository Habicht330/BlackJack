package blackjack.strategy;

import blackjack.engine.ActionType;
import blackjack.engine.TableRules;
import blackjack.model.Card;
import blackjack.model.Hand;

import java.util.Random;

/**
 * Базовая стратегия таблицей как реализация PlayerStrategy (паттерн Strategy).
 * Random не используется — решения детерминированы.
 */
public class TableStrategy implements PlayerStrategy {
    private final TableRules rules;

    /** @param rules правила стола для fallback-ов ячеек */
    public TableStrategy(TableRules rules) { this.rules = rules; }

    @Override
    public ActionType decide(Hand hand, Card dealerUpCard, Random random) {
        return BasicStrategyTable.decide(hand, dealerUpCard, rules, true);
    }
}