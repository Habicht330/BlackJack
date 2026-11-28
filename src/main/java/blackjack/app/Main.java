package blackjack.app;

import blackjack.engine.ActionType;
import blackjack.engine.BlackjackEngine;
import blackjack.engine.GameEvent;
import blackjack.engine.GamePhase;
import blackjack.engine.GameState;
import blackjack.engine.TurnResult;
import blackjack.model.Card;
import blackjack.model.Hand;
import blackjack.model.Player;
import blackjack.model.Rank;
import blackjack.model.Shoe;
import blackjack.model.Suit;
import blackjack.ui.ConsoleView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Точка входа в приложение.
 * Демонстрирует воспроизводимую симуляцию: фиксированный seed
 * гарантирует, что каждый запуск даёт одинаковую партию.
 */
public class Main {

    /**
     * Запускает демонстрационную партию Блэкджека.
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        Random random = new Random(12345);
        Shoe shoe = new Shoe(6, random);

        List<Player> players = new ArrayList<>();
        Player p1 = new Player("Alice", 1000, false);
        Hand h1 = new Hand(100);
        h1.addCard(new Card(Rank.ACE, Suit.SPADES));
        h1.addCard(new Card(Rank.KING, Suit.HEARTS));
        p1.addHand(h1);
        players.add(p1);

        GameState state = new GameState(GamePhase.PLAYER_TURN, players, shoe, 0, 0);
        BlackjackEngine engine = new BlackjackEngine();
        ConsoleView view = new ConsoleView();

        TurnResult result = engine.processAction(state, ActionType.STAND);
        view.renderEvents(result.getEvents());
    }
}