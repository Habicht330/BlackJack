package blackjack.engine;

/**
 * Правила стола. Неизменяемый record — надстройка 3 этапа,
 * механика 2 этапа получает правила через GameState.
 *
 * @param decks             число колод в башмаке
 * @param dealerHitsSoft17  дилер добирает на мягких 17 (H17)
 * @param payout            выплата за блэкджек
 * @param doubleAfterSplit  разрешён дабл после сплита (DAS)
 * @param surrenderAllowed  разрешена поздняя сдача
 * @param penetration       доля башмака, играемая до перетасовки
 */
public record TableRules(int decks, boolean dealerHitsSoft17, BlackjackPayout payout,
                         boolean doubleAfterSplit, boolean surrenderAllowed, double penetration) {

    /** Порог остатка карт, при котором башмак перетасовывается. */
    public int reshuffleAt() { return (int) (decks * 52 * (1.0 - penetration)); }

    /** Классика: 6 колод, S17, 3:2, DAS, сдача, пенетрация 75%. */
    public static TableRules classic() {
        return new TableRules(6, false, BlackjackPayout.THREE_TO_TWO, true, true, 0.75);
    }
    /** Одна колода. */
    public static TableRules singleDeck() {
        return new TableRules(1, false, BlackjackPayout.THREE_TO_TWO, true, true, 0.75);
    }
    /** 6 колод, выплата 6:5. */
    public static TableRules sixToFive() {
        return new TableRules(6, false, BlackjackPayout.SIX_TO_FIVE, true, true, 0.75);
    }
    /** 6 колод, H17. */
    public static TableRules h17() {
        return new TableRules(6, true, BlackjackPayout.THREE_TO_TWO, true, true, 0.75);
    }
    /** 6 колод, без сдачи. */
    public static TableRules noSurrender() {
        return new TableRules(6, false, BlackjackPayout.THREE_TO_TWO, true, false, 0.75);
    }
    /** 8 колод. */
    public static TableRules eightDecks() {
        return new TableRules(8, false, BlackjackPayout.THREE_TO_TWO, true, true, 0.75);
    }
}