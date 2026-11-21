package blackjack.model;

/**
 * Достоинство (ранг) игральной карты.
 * <p>
 * Хранит базовое значение карты для подсчёта очков.
 * Туз хранится как 11 (максимальное значение); логика
 * "сжатия" туза до 1 при переборе находится в
 * {@link Hand#calculateValue()}.
 * </p>
 */
public enum Rank {
    TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7),
    EIGHT(8), NINE(9), TEN(10),
    JACK(10), QUEEN(10), KING(10), ACE(11);

    private final int value;

    Rank(int value) {
        this.value = value;
    }

    /**
     * Возвращает базовое значение карты.
     *
     * @return числовое значение (2–11)
     */
    public int getValue() {
        return value;
    }

    /**
     * Проверяет, является ли ранг тузом.
     *
     * @return {@code true}, если это {@link #ACE}
     */
    public boolean isAce() {
        return this == ACE;
    }
}