package blackjack.strategy;

import blackjack.engine.ActionType;
import blackjack.model.Card;
import blackjack.model.Hand;

import java.util.Random;

/**
 * Упрощённая базовая стратегия Блэкджека.
 * Правила:
 * <ul>
 *   <li>На 11 или меньше — удвоить (математически выгодно).</li>
 *   <li>Меньше 17 — взять.</li>
 *   <li>17 и больше — остановиться.</li>
 * </ul>
 * Полная базовая стратегия содержит ~200 правил с учётом карты дилера,
 * но для демонстрации паттерна Strategy этой упрощённой версии достаточно.
 */
public class BasicStrategy implements PlayerStrategy {
    @Override
    public ActionType decide(Hand hand, Card dealerUpCard, Random random) {
        int value = hand.calculateValue();
        if (value <= 11 && hand.canDouble()) {
            return ActionType.DOUBLE_DOWN;
        }
        if (value < 17 && hand.canHit()) {
            return ActionType.HIT;
        }
        return ActionType.STAND;
    }
}