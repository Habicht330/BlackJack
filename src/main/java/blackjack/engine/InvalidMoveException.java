package blackjack.engine;

/**
 * Непроверяемое исключение для недопустимых ходов.
 * Означает баг в логике, а не ожидаемую ситуацию.
 */
public class InvalidMoveException extends RuntimeException {
    public InvalidMoveException(String message) {
        super(message);
    }
}