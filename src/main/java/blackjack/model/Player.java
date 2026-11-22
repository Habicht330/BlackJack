package blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Игрок за столом Блэкджека.
 * Дилер реализуется тем же классом с флагом {@code isDealer = true}.
 * Игрок может иметь несколько рук (после Split), каждая из которых
 * играется независимо со своей ставкой.
 */
public class Player {
    private final String name;
    private int bankroll;
    private final List<Hand> hands;
    private final boolean isDealer;

    /**
     * Создаёт игрока с указанным именем, банком и ролью.
     *
     * @param name     имя игрока (для логов и UI)
     * @param bankroll начальный размер банка
     * @param isDealer {@code true}, если это дилер
     */
    public Player(String name, int bankroll, boolean isDealer) {
        this.name = name;
        this.bankroll = bankroll;
        this.hands = new ArrayList<>();
        this.isDealer = isDealer;
    }

    public void addHand(Hand hand) {
        hands.add(hand);
    }

    public void clearHands() {
        hands.clear();
    }

    public void win(int amount) {
        bankroll += amount;
    }

    public void lose(int amount) {
        bankroll -= amount;
    }

    public String getName() {
        return name;
    }

    public int getBankroll() {
        return bankroll;
    }

    public List<Hand> getHands() {
        return Collections.unmodifiableList(hands);
    }

    public boolean isDealer() {
        return isDealer;
    }
}