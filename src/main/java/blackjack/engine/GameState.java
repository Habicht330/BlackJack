package blackjack.engine;

import blackjack.model.Player;
import blackjack.model.Shoe;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Снимок состояния. Расширен в 3 этапе: правила стола, страховки,
 * скрытая карта, номер раунда, seed и счётчик тасовок — всё, что нужно
 * для JSON и детерминированных перетасовок.
 */
public class GameState {
    private final GamePhase phase;
    private final List<Player> players;
    private final Shoe shoe;
    private final int currentPlayerIndex;
    private final int currentHandIndex;
    private final TableRules rules;
    private final boolean holeHidden;
    private final Map<String, Integer> insurance;
    private final int roundNumber;
    private final long seed;
    private final int shuffleCount;

    /** Полный конструктор (3 этап). */
    public GameState(GamePhase phase, List<Player> players, Shoe shoe, int pi, int hi,
                     TableRules rules, boolean holeHidden, Map<String, Integer> insurance,
                     int roundNumber, long seed, int shuffleCount) {
        this.phase = phase; this.players = players; this.shoe = shoe;
        this.currentPlayerIndex = pi; this.currentHandIndex = hi;
        this.rules = rules; this.holeHidden = holeHidden;
        this.insurance = insurance; this.roundNumber = roundNumber;
        this.seed = seed; this.shuffleCount = shuffleCount;
    }

    /** Совместимый конструктор 2 этапа (правила по умолчанию). */
    public GameState(GamePhase phase, List<Player> players, Shoe shoe, int pi, int hi) {
        this(phase, players, shoe, pi, hi, TableRules.classic(), true, new HashMap<>(), 0, 0L, 0);
    }

    /** Копия с новой фазой/индексами (разделяет мутабельные части). */
    public GameState with(GamePhase p, int pi, int hi) {
        return new GameState(p, players, shoe, pi, hi, rules, holeHidden, insurance, roundNumber, seed, shuffleCount);
    }
    /** Копия с новым башмаком (детерминированная перетасовка). */
    public GameState withShoe(Shoe s, int shuffles) {
        return new GameState(phase, players, s, currentPlayerIndex, currentHandIndex, rules, holeHidden, insurance, roundNumber, seed, shuffles);
    }
    /** Копия с раскрытой/скрытой картой дилера. */
    public GameState withHole(boolean hidden) {
        return new GameState(phase, players, shoe, currentPlayerIndex, currentHandIndex, rules, hidden, insurance, roundNumber, seed, shuffleCount);
    }

    /** @return фаза */ public GamePhase getPhase() { return phase; }
    /** @return игроки (последний — дилер) */ public List<Player> getPlayers() { return Collections.unmodifiableList(players); }
    /** @return башмак */ public Shoe getShoe() { return shoe; }
    /** @return индекс активного игрока */ public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    /** @return индекс активной руки */ public int getCurrentHandIndex() { return currentHandIndex; }
    /** @return правила стола */ public TableRules getRules() { return rules; }
    /** @return скрыта ли карта дилера */ public boolean isHoleHidden() { return holeHidden; }
    /** @return страховки по именам */ public Map<String, Integer> getInsurance() { return insurance; }
    /** @return номер раунда */ public int getRoundNumber() { return roundNumber; }
    /** @return seed партии */ public long getSeed() { return seed; }
    /** @return сколько перетасовок сделано */ public int getShuffleCount() { return shuffleCount; }
}