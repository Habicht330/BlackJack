package blackjack.strategy;

import blackjack.engine.ActionType;
import blackjack.model.Card;
import blackjack.model.Hand;

import java.util.Random;

/**
 * Случайный бот — принимает решения случайно.
 * Используется для:
 * <ul>
 *   <li> тестирования механики при различных последовательностях действий;</li>
 *   <li> симуляций, где нужно проверить устойчивость системы.</li>
 * </ul>
 * Благодаря внедрённому {@link Random} поведение детерминировано
 * при фиксированном seed.
 */
public class RandomBotStrategy implements PlayerStrategy {
    @Override
    public ActionType decide(Hand hand, Card dealerUpCard, Random random) {
        if (random.nextBoolean() && hand.canHit()) {
            return ActionType.HIT;
        }
        return ActionType.STAND;
    }
}