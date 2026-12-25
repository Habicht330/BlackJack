package blackjack.simulation;

import blackjack.engine.ActionType;
import blackjack.engine.BlackjackEngine;
import blackjack.engine.GameEvent;
import blackjack.engine.GamePhase;
import blackjack.engine.GameState;
import blackjack.engine.TableRules;
import blackjack.engine.TurnResult;
import blackjack.model.Player;
import blackjack.model.Shoe;
import blackjack.strategy.BasicStrategyTable;
import blackjack.strategy.BetSpread;
import blackjack.strategy.HiLoCounter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;

/**
 * Один батч раздач: свой Random, свой башмак, свой движок.
 * Полностью независим — ключ к воспроизводимости параллельного прогона.
 */
public class BatchSimulator implements Callable<HandStats> {
    private final SimConfig cfg;
    private final int batchIndex;
    private final int hands;

    /**
     * @param cfg конфигурация
     * @param batchIndex индекс батча (определяет seed)
     * @param hands сколько раздач играть
     */
    public BatchSimulator(SimConfig cfg, int batchIndex, int hands) {
        this.cfg = cfg; this.batchIndex = batchIndex; this.hands = hands;
    }

    @Override
    public HandStats call() {
        long seed = cfg.batchSeed(batchIndex);
        Random rng = new Random(seed);                      // независимый генератор!
        TableRules rules = cfg.rules();
        Shoe shoe = new Shoe(rules.decks(), rng);
        BlackjackEngine engine = new BlackjackEngine();
        HiLoCounter counter = cfg.counting() ? new HiLoCounter() : null;

        Player p = new Player("Sim", 1_000_000_000, false);
        Player dealer = new Player("Dealer", 0, true);
        List<Player> players = new ArrayList<>(List.of(p, dealer));
        GameState st = new GameState(GamePhase.BETTING, players, shoe, 0, 0,
                rules, true, new HashMap<>(), 0, seed, 0);

        long wagered = 0, returned = 0, wins = 0, losses = 0, pushes = 0, bjs = 0, busts = 0, surrs = 0;

        for (int i = 0; i < hands; i++) {
            int bet = cfg.baseBet();
            if (counter != null) bet *= BetSpread.unitsFor(counter.trueCount(st.getShoe().remainingCards()));
            int before = p.getBankroll();

            TurnResult r = engine.startRound(st, Map.of("Sim", bet));
            observe(r, counter); st = r.getNewState();

            while (st.getPhase() == GamePhase.INSURANCE) {
                int ins = counter != null && counter.trueCount(st.getShoe().remainingCards()) >= 3
                        ? bet / 2 : 0;
                r = engine.processAction(st, ActionType.INSURANCE, ins);
                observe(r, counter); st = r.getNewState();
            }
            while (st.getPhase() == GamePhase.PLAYER_TURN) {
                var hand = p.getHands().get(st.getCurrentHandIndex());
                var up = dealer.getHands().get(0).getCards().get(0);
                ActionType a = BasicStrategyTable.decide(hand, up, rules, p.getHands().size() < 4);
                r = engine.processAction(st, a);
                observe(r, counter); st = r.getNewState();
            }
            if (st.getPhase() == GamePhase.DEALER_TURN) {
                r = engine.playDealer(st); observe(r, counter); st = r.getNewState();
            }
            int ins = st.getInsurance().getOrDefault("Sim", 0);
            long roundWager = p.getHands().stream().mapToLong(h -> h.getBet()).sum() + ins;
            r = engine.settle(st); st = r.getNewState();
            long roundReturned = roundWager + (p.getBankroll() - before);
            wagered += roundWager; returned += roundReturned;

            for (GameEvent e : r.getEvents()) {
                if (e instanceof GameEvent.RoundFinished rf) {
                    var h = p.getHands().get(rf.handIndex());
                    if (rf.payout() > h.getBet()) wins++;
                    else if (rf.payout() == h.getBet()) pushes++;
                    else losses++;
                    if (h.isBlackjack() && rf.payout() > h.getBet()) bjs++;
                    if (h.isBusted()) busts++;
                    if (h.isSurrendered()) surrs++;
                }
            }
        }
        return new HandStats(hands, wagered, returned, wins, losses, pushes, bjs, busts, surrs);
    }

    /** Счётчик слушает события: механика о нём не знает. */
    private void observe(TurnResult r, HiLoCounter counter) {
        if (counter == null) return;
        for (GameEvent e : r.getEvents()) {
            if (e instanceof GameEvent.CardDealt cd && !cd.isHidden()) counter.observe(cd.card());
            else if (e instanceof GameEvent.HoleRevealed hr) counter.observe(hr.card());
            else if (e instanceof GameEvent.ShoeReshuffled) counter.reset();
        }
    }
}