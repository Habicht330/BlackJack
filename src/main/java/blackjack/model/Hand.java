package blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Рука игрока: карты, ставка, состояние. После Split у игрока
 * несколько рук. Расширена в 3 этапе: мягкость руки и split-флаги.
 */
public class Hand {
    private final List<Card> cards;
    private int bet;
    private boolean isStanding;
    private boolean isDoubled;
    private boolean isSurrendered;
    private boolean isBusted;
    private boolean fromSplit;
    private boolean splitAces;

    /** Создаёт пустую руку со ставкой. @param bet размер ставки */
    public Hand(int bet) {
        this.cards = new ArrayList<>();
        this.bet = bet;
    }

    /** Добавляет карту и пересчитывает перебор. @param card карта */
    public void addCard(Card card) { cards.add(card); recalculateStatus(); }

    /** Извлекает карту по индексу (для Split). @param index индекс @return карта */
    public Card removeCard(int index) {
        Card c = cards.remove(index);
        recalculateStatus();
        return c;
    }

    /** Стоимость руки: тузы 11, при переборе туз становится 1 (Stream API). */
    public int calculateValue() {
        int value = cards.stream().mapToInt(c -> c.rank().getValue()).sum();
        long aces = cards.stream().filter(c -> c.rank().isAce()).count();
        while (value > 21 && aces > 0) { value -= 10; aces--; }
        return value;
    }

    /** Мягкая рука: есть туз, считающийся за 11. */
    public boolean isSoft() {
        int base = cards.stream().mapToInt(c -> c.rank().isAce() ? 1 : c.rank().getValue()).sum();
        boolean hasAce = cards.stream().anyMatch(c -> c.rank().isAce());
        return hasAce && base + 10 <= 21;
    }

    private void recalculateStatus() { isBusted = calculateValue() > 21; }

    /** Натуральный блэкджек: две карты 21, не после сплита. */
    public boolean isBlackjack() { return cards.size() == 2 && calculateValue() == 21 && !fromSplit; }

    /** Рука закончила ход. */
    public boolean isFinished() { return isStanding || isBusted || isSurrendered; }

    /** Можно ли брать карту. */
    public boolean canHit() { return !isFinished(); }

    /** Дабл только на первых двух картах. */
    public boolean canDouble() { return cards.size() == 2 && !isDoubled && !isFinished(); }

    /** Сплит только на паре одинаковых рангов. */
    public boolean canSplit() {
        return cards.size() == 2 && cards.get(0).rank() == cards.get(1).rank() && !isFinished();
    }

    /** Помечает руку как созданную сплитом. @param aces сплит тузов */
    public void markFromSplit(boolean aces) { this.fromSplit = true; this.splitAces = aces; }

    /** @return неизменяемый список карт */
    public List<Card> getCards() { return Collections.unmodifiableList(cards); }
    /** @return ставка */ public int getBet() { return bet; }
    /** @param bet новая ставка */ public void setBet(int bet) { this.bet = bet; }
    /** Останавливает руку. */ public void stand() { isStanding = true; }
    /** Удваивает ставку и завершает ход. */
    public void doubleDown() { isDoubled = true; bet *= 2; isStanding = true; }
    /** Сдача: теряется половина ставки. */ public void surrender() { isSurrendered = true; }
    /** @return перебор */ public boolean isBusted() { return isBusted; }
    /** @return остановлена */ public boolean isStanding() { return isStanding; }
    /** @return сдана */ public boolean isSurrendered() { return isSurrendered; }
    /** @return удвоена */ public boolean isDoubled() { return isDoubled; }
    /** @return создана сплитом */ public boolean isFromSplit() { return fromSplit; }
    /** @return сплит тузов (одна карта) */ public boolean isSplitAces() { return splitAces; }
}