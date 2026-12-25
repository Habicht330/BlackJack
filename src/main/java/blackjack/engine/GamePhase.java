package blackjack.engine;

/**
 * Машина состояний (State через enum с поведением).
 * В 3 этапе добавлена фаза INSURANCE — старые тесты не ломаются.
 */
public enum GamePhase {
    BETTING {
        @Override public GamePhase next() { return DEALING; }
        @Override public boolean allows(ActionType a) {
            return a == ActionType.PLACE_BET || a == ActionType.INSURANCE;
        }
    },
    DEALING {
        @Override public GamePhase next() { return PLAYER_TURN; }
        @Override public boolean allows(ActionType a) { return false; }
    },
    /** Предложение страховки при тузе дилера. */
    INSURANCE {
        @Override public GamePhase next() { return PLAYER_TURN; }
        @Override public boolean allows(ActionType a) { return a == ActionType.INSURANCE; }
    },
    PLAYER_TURN {
        @Override public GamePhase next() { return DEALER_TURN; }
        @Override public boolean allows(ActionType a) {
            return a == ActionType.HIT || a == ActionType.STAND || a == ActionType.DOUBLE_DOWN
                    || a == ActionType.SPLIT || a == ActionType.SURRENDER;
        }
    },
    DEALER_TURN {
        @Override public GamePhase next() { return SETTLEMENT; }
        @Override public boolean allows(ActionType a) { return false; }
    },
    SETTLEMENT {
        @Override public GamePhase next() { return BETTING; }
        @Override public boolean allows(ActionType a) { return false; }
    };

    /** @return следующая фаза */
    public abstract GamePhase next();
    /** @param action действие @return допустимо ли в этой фазе */
    public abstract boolean allows(ActionType action);
}