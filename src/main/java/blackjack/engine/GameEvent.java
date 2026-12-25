package blackjack.engine;

import blackjack.model.Card;

/**
 * Запечатанный интерфейс событий. Новые события 3 этапа добавлены в permits —
 * компилятор заставит ConsoleView обработать их (exhaustiveness).
 */
public sealed interface GameEvent permits
        GameEvent.CardDealt, GameEvent.ActionPerformed, GameEvent.RoundFinished,
        GameEvent.Message, GameEvent.BetPlaced, GameEvent.ShoeReshuffled,
        GameEvent.InsurancePlaced, GameEvent.HoleRevealed, GameEvent.RoundStarted {

    /** Раздача карты. @param isHidden рубашкой вверх */
    record CardDealt(String playerName, int handIndex, Card card, boolean isHidden) implements GameEvent {}
    /** Действие игрока. */
    record ActionPerformed(String playerName, ActionType action, int handIndex) implements GameEvent {}
    /** Расчёт руки: payout — сколько вернулось игроку. */
    record RoundFinished(String playerName, int handIndex, int payout) implements GameEvent {}
    /** Текстовое сообщение. */
    record Message(String text) implements GameEvent {}
    /** Ставка принята. */
    record BetPlaced(String playerName, int amount) implements GameEvent {}
    /** Башмак перетасован — счётчик Хай-Лоу сбрасывается по этому событию. */
    record ShoeReshuffled(int decks) implements GameEvent {}
    /** Страховка принята. */
    record InsurancePlaced(String playerName, int amount) implements GameEvent {}
    /** Закрытая карта дилера раскрыта. */
    record HoleRevealed(String playerName, Card card) implements GameEvent {}
    /** Начало раунда. */
    record RoundStarted(int number) implements GameEvent {}
}