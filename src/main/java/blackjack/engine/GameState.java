package blackjack.engine;

import blackjack.model.Player;
import blackjack.model.Shoe;

import java.util.Collections;
import java.util.List;

/**
 * Снимок (snapshot) состояния игры.
 * <p>
 * Хранит всю информацию, необходимую для продолжения партии,
 * в том числе для сохранения в JSON (третий этап).
 * Неизменяем снаружи — движок создаёт новый объект при каждом изменении.
 * </p>
 */
public class GameState {
    private final GamePhase phase;
    private final List<Player> players;
    private final Shoe shoe;
    private final int currentPlayerIndex;
    private final int currentHandIndex;

    /**
     * Создаёт снимок состояния.
     *
     * @param phase              текущая фаза игры
     * @param players            список игроков
     * @param shoe               башмак с картами
     * @param currentPlayerIndex индекс игрока, чей сейчас ход
     * @param currentHandIndex   индекс активной руки этого игрока
     */
    public GameState(GamePhase phase, List<Player> players, Shoe shoe,
                     int currentPlayerIndex, int currentHandIndex) {
        this.phase = phase;
        this.players = players;
        this.shoe = shoe;
        this.currentPlayerIndex = currentPlayerIndex;
        this.currentHandIndex = currentHandIndex;
    }

    /** @return текущая фаза игры */
    public GamePhase getPhase() { return phase; }

    /** @return неизменяемый список игроков */
    public List<Player> getPlayers() { return Collections.unmodifiableList(players); }

    /** @return башмак */
    public Shoe getShoe() { return shoe; }

    /** @return индекс активного игрока */
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }

    /** @return индекс активной руки */
    public int getCurrentHandIndex() { return currentHandIndex; }
}