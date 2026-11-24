package blackjack.engine;

import blackjack.model.Card;

/**
 * Запечатанный (sealed) интерфейс событий игры.
 * <p>
 * Благодаря {@code sealed} компилятор знает все возможные типы
 * событий и требует обработать их все в {@code switch} (exhaustiveness).
 * Это предотвращает ошибки, когда новое событие "забыли" отобразить в UI.
 * </p>
 * <p>
 * Все реализации — неизменяемые records, что упрощает тестирование
 * и делает события потокобезопасными.
 * </p>
 */
public sealed interface GameEvent permits
        GameEvent.CardDealt,
        GameEvent.ActionPerformed,
        GameEvent.RoundFinished,
        GameEvent.Message {

    /**
     * Событие раздачи карты.
     *
     * @param playerName имя получателя
     * @param handIndex  индекс руки (0 для первой)
     * @param card       розданная карта
     * @param isHidden   {@code true}, если карта скрыта (рубашкой вверх)
     */
    record CardDealt(String playerName, int handIndex, Card card, boolean isHidden)
            implements GameEvent {}

    /**
     * Событие выполнения действия игроком.
     *
     * @param playerName имя игрока
     * @param action     выполненное действие
     * @param handIndex  индекс руки
     */
    record ActionPerformed(String playerName, ActionType action, int handIndex)
            implements GameEvent {}

    /**
     * Событие завершения раунда для руки.
     *
     * @param playerName имя игрока
     * @param handIndex  индекс руки
     * @param payout     выплата (отрицательная при проигрыше)
     */
    record RoundFinished(String playerName, int handIndex, int payout)
            implements GameEvent {}

    /**
     * Текстовое сообщение (для отладки и UI).
     *
     * @param text текст сообщения
     */
    record Message(String text) implements GameEvent {}
}