package blackjack.model;

/**
 * Игральная карта — неизменяемый объект (immutable record).
 * <p>
 * Реализует {@link Comparable} для возможности сортировки:
 * сначала по масти, затем по рангу. Благодаря record автоматически
 * имеет корректные {@link #equals(Object)} и {@link #hashCode()}.
 * </p>
 *
 * @param rank достоинство карты
 * @param suit масть карты
 */
public record Card(Rank rank, Suit suit) implements Comparable<Card> {

    /**
     * Возвращает строковое представление карты в формате "RANK♠".
     *
     * @return человекочитаемая строка
     */
    @Override
    public String toString() {
        return rank + suit.getSymbol();
    }

    /**
     * Сравнивает карты: сначала по масти, затем по рангу.
     * Используется для детерминированной сортировки руки.
     *
     * @param other карта для сравнения
     * @return отрицательное число, 0 или положительное число
     */
    @Override
    public int compareTo(Card other) {
        int suitComp = this.suit.compareTo(other.suit);
        return suitComp != 0 ? suitComp : this.rank.compareTo(other.rank);
    }
}