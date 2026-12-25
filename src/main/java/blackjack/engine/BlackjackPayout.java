package blackjack.engine;

/**
 * Выплата за натуральный блэкджек. Enum с поведением:
 * каждая константа сама умеет считать прибыль.
 */
public enum BlackjackPayout {
    /** Классическая выплата 3:2. */
    THREE_TO_TWO(3, 2),
    /** Ухудшенная выплата 6:5 (повышает преимущество казино). */
    SIX_TO_FIVE(6, 5);

    private final int num;
    private final int den;

    BlackjackPayout(int num, int den) { this.num = num; this.den = den; }

    /**
     * Прибыль сверх ставки за блэкджек.
     * @param bet ставка (кратна 10, чтобы деление было точным)
     * @return выигрыш сверх ставки
     */
    public int profitOn(int bet) { return bet * num / den; }
}