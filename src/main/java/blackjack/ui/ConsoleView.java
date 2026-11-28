package blackjack.ui;
import blackjack.engine.GameEvent;
import java.util.List;

/**
 * Консольный слой вывода.
 * Отделён от механики: знает только о {@link GameEvent},
 * но не о {@code BlackjackEngine} или {@code GameState}.
 * Использует Pattern Matching для switch (Java 17+),
 * что гарантирует обработку всех типов событий.
 */
public class ConsoleView {

    /**
     * Выводит список событий в консоль.
     * @param events события, произошедшие за один ход
     */
    public void renderEvents(List<GameEvent> events) {
        for (GameEvent event : events) {
            switch (event) {
                case GameEvent.CardDealt e ->
                        System.out.printf("Карту получает %s (рука %d): %s%n",
                                e.playerName(), e.handIndex(), e.card());
                case GameEvent.ActionPerformed e ->
                        System.out.printf("%s выполняет: %s%n",
                                e.playerName(), e.action());
                case GameEvent.Message e ->
                        System.out.println(">> " + e.text());
                case GameEvent.RoundFinished e ->
                        System.out.printf("Итог %s (рука %d): выплата %d%n",
                                e.playerName(), e.handIndex(), e.payout());
            }
        }
    }
}