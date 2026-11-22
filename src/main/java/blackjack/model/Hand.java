package blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Рука игрока — набор карт с собственной ставкой и состоянием.
 * <p>
 * Один игрок может иметь несколько рук (после действия Split).
 * Каждая рука играется независимо. Инкапсулирует всю логику
 * подсчёта очков, проверки блэкджека, перебора и допустимости действий.
 * </p>
 */
public class Hand {
    private final List<Card> cards;
    private int bet;
    private boolean isStanding;
    private boolean isDoubled;
    private boolean isSurrendered;
    private boolean isBusted;

    /**
     * Создаёт пустую руку с указанной ставкой.
     *
     * @param bet размер ставки (должен быть &gt; 0)
     */
    public Hand(int bet) {
        this.cards = new ArrayList<>();
        this.bet = bet;
    }

    public void addCard(Card card) {
        cards.add(card);
        recalculateStatus();
    }

    /**
     * Подсчитывает стоимость руки по правилам Блэкджека.
     * <p>
     * Алгоритм:
     * <ol>
     *   <li>Суммируем значения всех карт (туз = 11).</li>
     *   <li>Пока сумма &gt; 21 и есть тузы — уменьшаем на 10
     *       (превращаем туз из 11 в 1).</li>
     * </ol>
     * Использует Stream API для обработки коллекций.
     * </p>
     *
     * @return текущая стоимость руки (от 2 до 31)
     */
    public int calculateValue() {
        int value = cards.stream().mapToInt(c -> c.rank().getValue()).sum();
        long aces = cards.stream().filter(c -> c.rank().isAce()).count();
        while (value > 21 && aces > 0) {
            value -= 10;
            aces--;
        }
        return value;
    }

    private void recalculateStatus() {
        if (calculateValue() > 21) {
            isBusted = true;
        }
    }

    /**
     * Проверяет, является ли рука блэкджеком.
     * <p>
     * Блэкджек — строго из <b>двух</b> карт (туз + 10/J/Q/K).
     * 21 очко на трёх и более картах блэкджеком не считается.
     * </p>
     *
     * @return {@code true}, если это натуральный блэкджек
     */
    public boolean isBlackjack() {
        return cards.size() == 2 && calculateValue() == 21;
    }

    public boolean canHit() {
        return !isStanding && !isBusted && !isSurrendered;
    }

    public boolean canDouble() {
        return cards.size() == 2 && !isDoubled && !isSurrendered;
    }


    public boolean canSplit() {
        return cards.size() == 2
                && cards.get(0).rank() == cards.get(1).rank()
                && !isDoubled;
    }


    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int getBet() { return bet; }

    public void setBet(int bet) { this.bet = bet; }

    public void stand() { this.isStanding = true; }

    public void doubleDown() {
        this.isDoubled = true;
        this.bet *= 2;
        this.isStanding = true;
    }


    public void surrender() { this.isSurrendered = true; }

    public boolean isBusted() { return isBusted; }

    public boolean isStanding() { return isStanding; }

    public boolean isSurrendered() { return isSurrendered; }

    public boolean isDoubled() { return isDoubled; }
}