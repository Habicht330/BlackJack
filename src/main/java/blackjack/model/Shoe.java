package blackjack.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * Башмак из нескольких колод. Random внедряется снаружи (воспроизводимость).
 * В 3 этапе добавлен конструктор восстановления из сохранённого порядка карт —
 * это даёт загрузку из JSON без потерь: будущие раздачи идентичны.
 */
public class Shoe {
    private final List<Card> cards;
    private final Random random;

    /**
     * Создаёт и тасует башмак.
     * @param decksCount число колод
     * @param random внешний генератор
     */
    public Shoe(int decksCount, Random random) {
        if (decksCount <= 0) throw new IllegalArgumentException("decksCount must be positive");
        this.random = random;
        this.cards = new ArrayList<>();
        IntStream.range(0, decksCount).forEach(i -> {
            for (Suit s : Suit.values())
                for (Rank r : Rank.values())
                    cards.add(new Card(r, s));
        });
        shuffle();
    }

    /**
     * Восстанавливает башмак из сохранённого порядка (без перетасовки).
     * @param ordered карты во внутреннем порядке (draw берёт с конца)
     * @param random генератор для будущих операций
     */
    public Shoe(List<Card> ordered, Random random) {
        this.cards = new ArrayList<>(ordered);
        this.random = random;
    }

    /** Тасование Фишера-Йетса через Collections.shuffle. */
    public void shuffle() { Collections.shuffle(cards, random); }

    /**
     * Берёт последнюю карту — O(1).
     * @return карта
     * @throws IllegalStateException если башмак пуст
     */
    public Card draw() {
        if (cards.isEmpty()) throw new IllegalStateException("Shoe is empty");
        return cards.remove(cards.size() - 1);
    }

    /** @return остаток карт */
    public int remainingCards() { return cards.size(); }

    /** @return копия оставшихся карт во внутреннем порядке (для JSON) */
    public List<Card> remainingView() { return Collections.unmodifiableList(new ArrayList<>(cards)); }
}