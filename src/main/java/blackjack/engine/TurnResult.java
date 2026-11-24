package blackjack.engine;

import java.util.Collections;
import java.util.List;

/**
 * Результат обработки одного действия.
 * <p>
 * Ключевой класс для разделения механики и UI: движок не печатает
 * в консоль, а возвращает новое состояние и список произошедших
 * событий. UI самостоятельно решает, как их отобразить.
 * </p>
 */
public class TurnResult {
    private final GameState newState;
    private final List<GameEvent> events;

    /**
     * Создаёт результат хода.
     *
     * @param newState новое состояние игры
     * @param events   список произошедших событий
     */
    public TurnResult(GameState newState, List<GameEvent> events) {
        this.newState = newState;
        this.events = events;
    }

    /** @return обновлённое состояние */
    public GameState getNewState() { return newState; }

    /** @return неизменяемый список событий */
    public List<GameEvent> getEvents() { return Collections.unmodifiableList(events); }
}