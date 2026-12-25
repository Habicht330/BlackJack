package blackjack.engine;

import blackjack.model.Card;
import blackjack.model.Hand;
import blackjack.model.Player;
import blackjack.model.Rank;
import blackjack.model.Shoe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Движок Блэкджека. Не печатает в консоль — возвращает TurnResult.
 * 3 этап: полный цикл startRound → действия → playDealer → settle.
 * Перетасовки детерминированы: seed*31 + номер тасовки (важно для JSON-реплея).
 */
public class BlackjackEngine {

    /**
     * Начинает раунд: ставки, раздача, страховка/пик дилера.
     * @param s состояние в фазе BETTING/SETTLEMENT
     * @param bets ставки по именам игроков
     * @return результат с событиями
     */
    public TurnResult startRound(GameState s, Map<String, Integer> bets) {
        if (s.getPhase() != GamePhase.BETTING && s.getPhase() != GamePhase.SETTLEMENT)
            throw new InvalidMoveException("Round can start only in BETTING/SETTLEMENT");
        List<GameEvent> ev = new ArrayList<>();
        Shoe shoe = s.getShoe();
        int shuffles = s.getShuffleCount();
        if (shoe.remainingCards() < s.getRules().reshuffleAt()) {
            shoe = new Shoe(s.getRules().decks(), new Random(s.getSeed() * 31 + shuffles));
            shuffles++;
            ev.add(new GameEvent.ShoeReshuffled(s.getRules().decks()));
        }
        for (Player p : s.getPlayers()) p.clearHands();
        for (Player p : s.getPlayers()) {
            if (p.isDealer()) { p.addHand(new Hand(0)); continue; }
            int bet = bets.getOrDefault(p.getName(), 0);
            if (bet <= 0 || bet > p.getBankroll())
                throw new InvalidMoveException("Invalid bet for " + p.getName());
            p.lose(bet);
            p.addHand(new Hand(bet));
            ev.add(new GameEvent.BetPlaced(p.getName(), bet));
        }
        Player dealer = dealer(s);
        for (Player p : s.getPlayers()) if (!p.isDealer()) deal(shoe, p, ev, false);
        deal(shoe, dealer, ev, false);
        for (Player p : s.getPlayers()) if (!p.isDealer()) deal(shoe, p, ev, false);
        deal(shoe, dealer, ev, true);
        ev.add(new GameEvent.RoundStarted(s.getRoundNumber() + 1));

        GameState st = new GameState(GamePhase.DEALING, s.getPlayers(), shoe, 0, 0,
                s.getRules(), true, new HashMap<>(), s.getRoundNumber() + 1, s.getSeed(), shuffles);
        Card up = dealer.getHands().get(0).getCards().get(0);
        if (up.rank() == Rank.ACE) return new TurnResult(st.with(GamePhase.INSURANCE, 0, 0), ev);
        return new TurnResult(afterPeek(st, ev), ev);
    }

    /** Обработка действия без суммы (совместимость со 2 этапом). */
    public TurnResult processAction(GameState state, ActionType action) {
        return processAction(state, action, 0);
    }

    /**
     * Обрабатывает действие игрока.
     * @param state состояние
     * @param action действие
     * @param amount сумма (для INSURANCE)
     * @return новое состояние + события
     * @throws InvalidMoveException если ход недопустим
     */
    public TurnResult processAction(GameState state, ActionType action, int amount) {
        if (!state.getPhase().allows(action))
            throw new InvalidMoveException("Action " + action + " not allowed in " + state.getPhase());
        List<GameEvent> ev = new ArrayList<>();
        Player p = state.getPlayers().get(state.getCurrentPlayerIndex());
        Hand h = p.getHands().get(state.getCurrentHandIndex());
        int hi = state.getCurrentHandIndex();

        switch (action) {
            case INSURANCE -> {
                int max = p.getHands().get(0).getBet() / 2;
                if (amount < 0 || amount > max || amount > p.getBankroll())
                    throw new InvalidMoveException("Insurance must be 0.." + max);
                if (amount > 0) {
                    p.lose(amount);
                    state.getInsurance().put(p.getName(), amount);
                    ev.add(new GameEvent.InsurancePlaced(p.getName(), amount));
                }
                int next = state.getCurrentPlayerIndex() + 1;
                if (next < state.getPlayers().size() - 1)
                    return new TurnResult(state.with(GamePhase.INSURANCE, next, 0), ev);
                return new TurnResult(afterPeek(state, ev), ev);
            }
            case HIT -> {
                if (!h.canHit()) throw new InvalidMoveException("Cannot hit");
                deal(state.getShoe(), p, hi, ev, false);
                if (h.isBusted()) ev.add(new GameEvent.Message(p.getName() + " busts!"));
                if (h.calculateValue() == 21) h.stand();
            }
            case STAND -> { h.stand(); ev.add(new GameEvent.ActionPerformed(p.getName(), action, hi)); }
            case DOUBLE_DOWN -> {
                boolean dasOk = state.getRules().doubleAfterSplit() || !h.isFromSplit();
                if (!h.canDouble() || !dasOk || p.getBankroll() < h.getBet())
                    throw new InvalidMoveException("Cannot double");
                p.lose(h.getBet());
                h.doubleDown();
                deal(state.getShoe(), p, hi, ev, false);
                ev.add(new GameEvent.ActionPerformed(p.getName(), action, hi));
            }
            case SPLIT -> {
                if (!h.canSplit() || p.getHands().size() >= 4 || p.getBankroll() < h.getBet())
                    throw new InvalidMoveException("Cannot split");
                boolean aces = h.getCards().get(0).rank() == Rank.ACE;
                Card moved = h.removeCard(1);
                p.lose(h.getBet());
                Hand nh = new Hand(h.getBet());
                nh.markFromSplit(aces);
                h.markFromSplit(aces);
                nh.addCard(moved);
                p.addHand(nh);
                ev.add(new GameEvent.ActionPerformed(p.getName(), action, hi));
                deal(state.getShoe(), p, hi, ev, false);
                deal(state.getShoe(), p, p.getHands().size() - 1, ev, false);
                if (aces) { h.stand(); nh.stand(); }
                else {
                    if (h.calculateValue() == 21) h.stand();
                    if (nh.calculateValue() == 21) nh.stand();
                }
            }
            case SURRENDER -> {
                if (!state.getRules().surrenderAllowed() || h.getCards().size() != 2 || h.isFromSplit())
                    throw new InvalidMoveException("Cannot surrender");
                h.surrender();
                ev.add(new GameEvent.ActionPerformed(p.getName(), action, hi));
            }
            default -> throw new InvalidMoveException("Unsupported action: " + action);
        }
        return new TurnResult(advance(state, ev), ev);
    }

    /**
     * Ход дилера: раскрытие карты, добор до 17 (H17 — добирает мягкие 17).
     * @param state состояние в DEALER_TURN
     * @return результат
     */
    public TurnResult playDealer(GameState state) {
        if (state.getPhase() != GamePhase.DEALER_TURN)
            throw new InvalidMoveException("Not dealer turn");
        List<GameEvent> ev = new ArrayList<>();
        Player dealer = dealer(state);
        Hand dh = dealer.getHands().get(0);
        ev.add(new GameEvent.HoleRevealed(dealer.getName(), dh.getCards().get(1)));
        boolean live = state.getPlayers().stream().filter(p -> !p.isDealer())
                .flatMap(p -> p.getHands().stream())
                .anyMatch(h -> !h.isBusted() && !h.isSurrendered());
        if (live) {
            while (dh.calculateValue() < 17
                    || (dh.calculateValue() == 17 && dh.isSoft() && state.getRules().dealerHitsSoft17())) {
                Card c = state.getShoe().draw();
                dh.addCard(c);
                ev.add(new GameEvent.CardDealt(dealer.getName(), 0, c, false));
            }
        }
        return new TurnResult(state.with(GamePhase.SETTLEMENT, 0, 0).withHole(false), ev);
    }

    /**
     * Расчёт выплат: блэкджек по правилам стола, пуш, перебор, сдача, страховка 2:1.
     * @param state состояние в SETTLEMENT
     * @return результат с событиями RoundFinished
     */
    public TurnResult settle(GameState state) {
        if (state.getPhase() != GamePhase.SETTLEMENT)
            throw new InvalidMoveException("Not settlement");
        List<GameEvent> ev = new ArrayList<>();
        Player dealer = dealer(state);
        Hand dh = dealer.getHands().get(0);
        boolean dealerBJ = dh.isBlackjack();
        boolean dealerBust = dh.isBusted();
        int dv = dh.calculateValue();

        for (Player p : state.getPlayers()) {
            if (p.isDealer()) continue;
            int ins = state.getInsurance().getOrDefault(p.getName(), 0);
            if (ins > 0 && dealerBJ) {
                p.win(ins * 3);
                ev.add(new GameEvent.Message(p.getName() + ": страховка выплачена 2:1"));
            }
            for (int i = 0; i < p.getHands().size(); i++) {
                Hand h = p.getHands().get(i);
                int bet = h.getBet();
                int ret;
                if (h.isSurrendered()) ret = bet / 2;
                else if (h.isBusted()) ret = 0;
                else if (h.isBlackjack()) ret = dealerBJ ? bet : bet + state.getRules().payout().profitOn(bet);
                else if (dealerBJ) ret = 0;
                else if (dealerBust || h.calculateValue() > dv) ret = bet * 2;
                else if (h.calculateValue() == dv) ret = bet;
                else ret = 0;
                p.win(ret);
                ev.add(new GameEvent.RoundFinished(p.getName(), i, ret));
            }
        }
        return new TurnResult(state.with(GamePhase.BETTING, 0, 0), ev);
    }

    // ---- приватные помощники ----

    private void deal(Shoe shoe, Player p, List<GameEvent> ev, boolean hidden) {
        deal(shoe, p, 0, ev, hidden);
    }

    private void deal(Shoe shoe, Player p, int hi, List<GameEvent> ev, boolean hidden) {
        Card c = shoe.draw();
        p.getHands().get(hi).addCard(c);
        ev.add(new GameEvent.CardDealt(p.getName(), hi, c, hidden));
    }

    private Player dealer(GameState s) {
        return s.getPlayers().stream().filter(Player::isDealer).findFirst()
                .orElseThrow(() -> new IllegalStateException("No dealer"));
    }

    /** Пик дилера: блэкджек → сразу расчёт; иначе ходы игроков. */
    private GameState afterPeek(GameState st, List<GameEvent> ev) {
        Player dealer = dealer(st);
        Hand dh = dealer.getHands().get(0);
        if (dh.isBlackjack()) {
            ev.add(new GameEvent.HoleRevealed(dealer.getName(), dh.getCards().get(1)));
            ev.add(new GameEvent.Message("Dealer blackjack!"));
            return st.with(GamePhase.SETTLEMENT, 0, 0).withHole(false);
        }
        for (Player p : st.getPlayers())
            if (!p.isDealer())
                for (Hand h : p.getHands())
                    if (h.isBlackjack()) h.stand();
        return advance(st, ev);
    }

    /** Ищет следующую незавершённую руку; если нет — ход дилера. */
    private GameState advance(GameState st, List<GameEvent> ev) {
        List<Player> ps = st.getPlayers();
        int pi = st.getCurrentPlayerIndex();
        int hi = st.getCurrentHandIndex();
        for (int i = pi; i < ps.size() - 1; i++) {
            Player p = ps.get(i);
            int start = (i == pi) ? hi : 0;
            for (int j = start; j < p.getHands().size(); j++)
                if (!p.getHands().get(j).isFinished())
                    return st.with(GamePhase.PLAYER_TURN, i, j);
        }
        return st.with(GamePhase.DEALER_TURN, 0, 0);
    }
}