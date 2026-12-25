package blackjack.simulation;

/**
 * Неизменяемая статистика раздачи. plus — ассоциативная и коммутативная
 * свёртка: именно поэтому порядок потоков не влияет на результат.
 */
public record HandStats(long hands, long wagered, long returned, long wins, long losses,
                        long pushes, long blackjacks, long busts, long surrenders) {

    /** Нейтральный элемент свёртки. */
    public static final HandStats ZERO = new HandStats(0, 0, 0, 0, 0, 0, 0, 0, 0);

    /**
     * Слияние статистик (для reduce).
     * @param o другая статистика
     * @return сумма
     */
    public HandStats plus(HandStats o) {
        return new HandStats(hands + o.hands, wagered + o.wagered, returned + o.returned,
                wins + o.wins, losses + o.losses, pushes + o.pushes,
                blackjacks + o.blackjacks, busts + o.busts, surrenders + o.surrenders);
    }

    /** @return преимущество казино: (поставлено − возвращено) / поставлено */
    public double houseEdge() {
        return wagered == 0 ? 0 : (wagered - returned) / (double) wagered;
    }
}