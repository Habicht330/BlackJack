package blackjack.ui;

import blackjack.engine.GameEvent;

import java.util.List;

/**
 * Консольный вывод. Sealed-интерфейс событий гарантирует,
 * что новые события 3 этапа обработаны (иначе ошибка компиляции).
 */
public class ConsoleView {

    /** Выводит события хода. @param events события */
    public void renderEvents(List<GameEvent> events) {
        for (GameEvent event : events) {
            switch (event) {
                case GameEvent.CardDealt e -> System.out.printf("Карта %s (рука %d): %s%s%n",
                        e.playerName(), e.handIndex(), e.isHidden() ? "[скрыта]" : e.card(), "");
                case GameEvent.ActionPerformed e -> System.out.printf("%s: %s (рука %d)%n",
                        e.playerName(), e.action(), e.handIndex());
                case GameEvent.RoundFinished e -> System.out.printf("Итог %s (рука %d): возврат %d%n",
                        e.playerName(), e.handIndex(), e.payout());
                case GameEvent.Message e -> System.out.println(">> " + e.text());
                case GameEvent.BetPlaced e -> System.out.printf("Ставка %s: %d%n", e.playerName(), e.amount());
                case GameEvent.ShoeReshuffled e -> System.out.printf("== Перетасовка (%d колод), счёт сброшен ==%n", e.decks());
                case GameEvent.InsurancePlaced e -> System.out.printf("Страховка %s: %d%n", e.playerName(), e.amount());
                case GameEvent.HoleRevealed e -> System.out.printf("Дилер открывает: %s%n", e.card());
                case GameEvent.RoundStarted e -> System.out.printf("%n=== Раунд %d ===%n", e.number());
            }
        }
    }
}