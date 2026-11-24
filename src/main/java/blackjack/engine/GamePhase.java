package blackjack.engine;

/**
 * Машина состояний игры (паттерн State через enum с поведением).
 * <p>
 * Каждая фаза инкапсулирует два аспекта:
 * <ul>
 *   <li>какая фаза будет следующей ({@link #next()});</li>
 *   <li>какие действия в ней допустимы ({@link #allows(ActionType)}).</li>
 * </ul>
 * Такой подход реализует принцип Open/Closed: добавление новой фазы
 * не требует изменения кода движка.
 * </p>
 */
public enum GamePhase {
    /** Фаза ставок. Допустимы PLACE_BET и INSURANCE. */
    BETTING {
        @Override public GamePhase next() { return DEALING; }
        @Override public boolean allows(ActionType a) {
            return a == ActionType.PLACE_BET || a == ActionType.INSURANCE;
        }
    },
    /** Раздача карт. Действия игроков запрещены. */
    DEALING {
        @Override public GamePhase next() { return PLAYER_TURN; }
        @Override public boolean allows(ActionType a) { return false; }
    },
    /** Ход игроков. Допустимы все игровые действия. */
    PLAYER_TURN {
        @Override public GamePhase next() { return DEALER_TURN; }
        @Override public boolean allows(ActionType a) {
            return a == ActionType.HIT
                    || a == ActionType.STAND
                    || a == ActionType.DOUBLE_DOWN
                    || a == ActionType.SPLIT
                    || a == ActionType.SURRENDER;
        }
    },
    /** Ход дилера (автоматический, добор до 17). */
    DEALER_TURN {
        @Override public GamePhase next() { return SETTLEMENT; }
        @Override public boolean allows(ActionType a) { return false; }
    },
    /** Подсчёт выплат и переход к новому раунду. */
    SETTLEMENT {
        @Override public GamePhase next() { return BETTING; }
        @Override public boolean allows(ActionType a) { return false; }
    };

    /**
     * Возвращает следующую фазу игры.
     *
     * @return следующая фаза
     */
    public abstract GamePhase next();

    /**
     * Проверяет, разрешено ли указанное действие в текущей фазе.
     *
     * @param action проверяемое действие
     * @return {@code true}, если действие допустимо
     */
    public abstract boolean allows(ActionType action);
}