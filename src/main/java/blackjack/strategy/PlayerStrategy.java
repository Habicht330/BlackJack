package blackjack.strategy;

import blackjack.engine.ActionType;
import blackjack.model.Card;
import blackjack.model.Hand;

import java.util.Random;

/**
 * Интерфейс стратегии принятия решений ботом.
 * Реализует паттерн <b>Strategy</b>: алгоритм выбора действия
 * вынесен в отдельный объект, что позволяет:
 * <ul>
 *   <li> добавлять новые стратегии без изменения ядра игры;</li>
 *   <li> подменять стратегии в тестах (мок);</li>
 *   <li> соблюдать принцип единственной ответственности (SRP).</li>
 * </ul>
 */

public interface PlayerStrategy {
    /**
     * Принимает решение о действии на основе состояния руки
     * и открытой карты дилера.
     * @param hand         текущая рука игрока
     * @param dealerUpCard открытая карта дилера
     * @param random       генератор случайных чисел (для воспроизводимости)
     * @return выбранное действие
     */
    ActionType decide(Hand hand, Card dealerUpCard, Random random);
}