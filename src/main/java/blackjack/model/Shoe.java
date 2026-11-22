package blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * Башмак — контейнер для нескольких стандартных колод (52 карты).
 * <p>
 * В казино используется башмак из 6–8 колод, чтобы замедлить
 * подсчёт карт. Генератор случайных чисел <b>внедряется снаружи</b>
 * (Dependency Injection), что гарантирует воспроизводимость:
 * один и тот же seed даёт одну и ту же последовательность карт.
 * </p>
 */
public class Shoe {
    private final List<Card> cards;
    private final Random random;

    /**
     * Создаёт башмак из указанного количества колод и перемешивает его.
     *
     * @param decksCount количество колод (обычно 1, 6 или 8)
     * @param random     внешний генератор случайных чисел
     * @throws IllegalArgumentException если decksCount &lt;= 0
     */
    public Shoe(int decksCount, Random random) {
        if (decksCount <= 0) {
            throw new IllegalArgumentException("decksCount must be positive");
        }
        this.random = random;
        this.cards = new ArrayList<>();
        IntStream.range(0, decksCount).forEach(i -> {
            for (Suit s : Suit.values()) {
                for (Rank r : Rank.values()) {
                    cards.add(new Card(r, s));
                }
            }
        });
        shuffle();
    }

    /**
     * Перемешивает карты алгоритмом Fisher-Yates через
     * {@link Collections#shuffle(List, Random)}.
     */
    public void shuffle() {
        Collections.shuffle(cards, random);
    }

    /**
     * Извлекает последнюю карту из башмака.
     * <p>
     * Берём именно последнюю, потому что
     * {@link ArrayList#remove(int)} для индекса {@code size-1}
     * имеет сложность O(1), в отличие от {@code remove(0)} — O(n).
     * </p>
     *
     * @return извлечённая карта
     * @throws IllegalStateException если башмак пуст
     */
    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Shoe is empty");
        }
        return cards.remove(cards.size() - 1);
    }

    /**
     * Возвращает количество оставшихся карт.
     *
     * @return число карт в башмаке
     */
    public int remainingCards() {
        return cards.size();
    }
}