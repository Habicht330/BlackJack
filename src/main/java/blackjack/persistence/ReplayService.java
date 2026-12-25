package blackjack.persistence;

import blackjack.engine.ActionType;
import blackjack.engine.BlackjackEngine;
import blackjack.engine.GamePhase;
import blackjack.engine.GameState;
import blackjack.engine.TableRules;
import blackjack.model.Player;
import blackjack.model.Shoe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Повтор партии из журнала: тот же seed + те же шаги → та же позиция.
 * Дилер и расчёт запускаются автоматически, как в симуляции.
 */
public class ReplayService {

    /**
     * Воспроизводит партию.
     * @param seed мастер-зерно
     * @param rules правила
     * @param bankroll стартовый банк игрока
     * @param journals журналы раундов
     * @return финальное состояние
     */
    public GameState replay(long seed, TableRules rules, int bankroll, List<RoundJournal> journals) {
        BlackjackEngine engine = new BlackjackEngine();
        List<Player> players = new ArrayList<>(List.of(
                new Player("Sim", bankroll, false), new Player("Dealer", 0, true)));
        GameState st = new GameState(GamePhase.BETTING, players,
                new Shoe(rules.decks(), new Random(seed)), 0, 0,
                rules, true, new HashMap<>(), 0, seed, 0);
        for (RoundJournal j : journals) {
            st = engine.startRound(st, j.bets()).getNewState();
            for (RoundJournal.Step step : j.steps()) {
                ActionType a = ActionType.valueOf(step.action());
                if (st.getPhase() == GamePhase.INSURANCE && a != ActionType.INSURANCE)
                    st = engine.processAction(st, ActionType.INSURANCE, 0).getNewState();
                if (st.getPhase().allows(a))
                    st = engine.processAction(st, a, step.amount()).getNewState();
            }
            while (st.getPhase() == GamePhase.INSURANCE)
                st = engine.processAction(st, ActionType.INSURANCE, 0).getNewState();
            if (st.getPhase() == GamePhase.DEALER_TURN)
                st = engine.playDealer(st).getNewState();
            if (st.getPhase() == GamePhase.SETTLEMENT)
                st = engine.settle(st).getNewState();
        }
        return st;
    }
}