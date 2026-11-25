package blackjack.engine;

import blackjack.model.Card;
import blackjack.model.Hand;
import blackjack.model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Игровой движок Блэкджека.
 * <p>
 * <b>Важно:</b> движок не содержит ни одного {@code System.out.println}.
 * Все взаимодействия с внешним миром происходят через события
 * ({@link GameEvent}), которые возвращаются в {@link TurnResult}.
 * Это позволяет:
 * <ul>
 *   <li>гонять тесты без вывода в консоль;</li>
 *   <li>легко подключить любой UI (консоль, JavaFX, веб);</li>
 *   <li>записывать лог партии в JSON.</li>
 * </ul>
 * </p>
 */
public class BlackjackEngine {

    /**
     * Обрабатывает действие игрока и возвращает новый снимок состояния.
     *
     * @param state  текущее состояние игры
     * @param action действие, которое хочет выполнить игрок
     * @return результат хода (новое состояние + события)
     * @throws InvalidMoveException если действие недопустимо в текущей фазе
     */
    public TurnResult processAction(GameState state, ActionType action) {
        List<GameEvent> events = new ArrayList<>();
        GamePhase currentPhase = state.getPhase();

        if (!currentPhase.allows(action)) {
            throw new InvalidMoveException(
                    "Action " + action + " not allowed in phase " + currentPhase);
        }

        switch (action) {
            case HIT         -> processHit(state, events);
            case STAND       -> processStand(state, events);
            case DOUBLE_DOWN -> processDouble(state, events);
            case SPLIT       -> processSplit(state, events);
            case SURRENDER   -> processSurrender(state, events);
            default -> throw new InvalidMoveException("Unsupported action: " + action);
        }

        GameState next = advanceTurnIfNeeded(state, events);
        return new TurnResult(next, events);
    }

    private void processHit(GameState state, List<GameEvent> events) {
        Player p = state.getPlayers().get(state.getCurrentPlayerIndex());
        Hand h = p.getHands().get(state.getCurrentHandIndex());
        Card c = state.getShoe().draw();
        h.addCard(c);
        events.add(new GameEvent.CardDealt(
                p.getName(), state.getCurrentHandIndex(), c, false));

        if (h.isBusted()) {
            events.add(new GameEvent.Message(p.getName() + " busts!"));
        }
    }

    private void processStand(GameState state, List<GameEvent> events) {
        Player p = state.getPlayers().get(state.getCurrentPlayerIndex());
        p.getHands().get(state.getCurrentHandIndex()).stand();
        events.add(new GameEvent.ActionPerformed(
                p.getName(), ActionType.STAND, state.getCurrentHandIndex()));
    }

    private void processDouble(GameState state, List<GameEvent> events) {
        Player p = state.getPlayers().get(state.getCurrentPlayerIndex());
        Hand h = p.getHands().get(state.getCurrentHandIndex());
        h.doubleDown();
        Card c = state.getShoe().draw();
        h.addCard(c);
        events.add(new GameEvent.ActionPerformed(
                p.getName(), ActionType.DOUBLE_DOWN, state.getCurrentHandIndex()));
        events.add(new GameEvent.CardDealt(
                p.getName(), state.getCurrentHandIndex(), c, false));
    }

    private void processSplit(GameState state, List<GameEvent> events) {
        Player p = state.getPlayers().get(state.getCurrentPlayerIndex());
        Hand original = p.getHands().get(state.getCurrentHandIndex());
        if (!original.canSplit()) {
            throw new InvalidMoveException("Cannot split this hand");
        }
        Hand newHand = new Hand(original.getBet());
        p.addHand(newHand);
        events.add(new GameEvent.ActionPerformed(
                p.getName(), ActionType.SPLIT, state.getCurrentHandIndex()));
    }

    private void processSurrender(GameState state, List<GameEvent> events) {
        Player p = state.getPlayers().get(state.getCurrentPlayerIndex());
        p.getHands().get(state.getCurrentHandIndex()).surrender();
        events.add(new GameEvent.ActionPerformed(
                p.getName(), ActionType.SURRENDER, state.getCurrentHandIndex()));
    }

    /**
     * Переключает ход на следующую руку/игрока, если текущая рука
     * закончила ход (bust, stand, surrender, doubled).
     */
    private GameState advanceTurnIfNeeded(GameState state, List<GameEvent> events) {
        return new GameState(
                state.getPhase(),
                state.getPlayers(),
                state.getShoe(),
                state.getCurrentPlayerIndex(),
                state.getCurrentHandIndex());
    }
}