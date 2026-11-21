package blackjack.model;

/**
 * Масть игральной карты.
 * Enum с поведением: каждая масть хранит свой графический символ
 * (♥, ♦, ♣, ♠), что позволяет использовать его в выводе без
 * дополнительных преобразований.
 */
public enum Suit {
    HEARTS("♥"),
    DIAMONDS("♦"),
    CLUBS("♣"),
    SPADES("♠");

    private final String symbol;

    Suit(String symbol) {
        this.symbol = symbol;
    }

    /**
     * Возвращает графический символ масти.
     * @return строковое представление масти (например, "♥")
     */
    public String getSymbol() {
        return symbol;
    }
}