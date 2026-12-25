package blackjack.persistence;

import java.util.List;
import java.util.Map;

/** DTO состояния для Jackson (records поддерживаются нативно). */
public record StateDto(String phase, List<PlayerDto> players, ShoeDto shoe, int pi, int hi,
                       boolean holeHidden, Map<String, Integer> insurance, int roundNumber,
                       long seed, int shuffleCount, RulesDto rules) {
    /** Карта. */ public record CardDto(String rank, String suit) { }
    /** Рука. */ public record HandDto(List<CardDto> cards, int bet, boolean standing, boolean doubled,
                                       boolean surrendered, boolean fromSplit, boolean splitAces) { }
    /** Игрок. */ public record PlayerDto(String name, int bankroll, boolean dealer, List<HandDto> hands) { }
    /** Башмак: порядок карт сохранён — будущие раздачи идентичны. */
    public record ShoeDto(int decks, List<CardDto> remaining) { }
    /** Правила. */ public record RulesDto(int decks, boolean h17, String payout, boolean das,
                                           boolean surrender, double penetration) { }
}