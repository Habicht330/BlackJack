package blackjack.engine;

/**
 * Перечисление всех возможных действий в игре.
 * Используется как параметр в {@link BlackjackEngine#processAction}.
 */
public enum ActionType {
    HIT,
    STAND,
    DOUBLE_DOWN,
    SPLIT,
    SURRENDER,
    INSURANCE,
    PLACE_BET
}