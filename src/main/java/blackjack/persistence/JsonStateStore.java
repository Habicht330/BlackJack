package blackjack.persistence;

import blackjack.engine.BlackjackPayout;
import blackjack.engine.GamePhase;
import blackjack.engine.GameState;
import blackjack.engine.TableRules;
import blackjack.model.Card;
import blackjack.model.Hand;
import blackjack.model.Player;
import blackjack.model.Rank;
import blackjack.model.Shoe;
import blackjack.model.Suit;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON-хранилище состояния (Gson). Без потерь: порядок карт башмака,
 * флаги рук, страховки, seed и счётчик тасовок сохраняются полностью.
 * Перетасовки детерминированы (seed*31+номер), поэтому RNG восстанавливать не нужно.
 */
public class JsonStateStore {
    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .serializeNulls()
            .create();

    /** Сохраняет состояние в файл. @param state состояние @param file путь */
    public void save(GameState state, Path file) throws IOException {
        Files.writeString(file, gson.toJson(toDto(state)));
    }

    /** Загружает состояние из файла. @param file путь @return состояние */
    public GameState load(Path file) throws IOException {
        String json = Files.readString(file);
        return fromDto(gson.fromJson(json, StateDto.class));
    }

    /** Канонический JSON для сравнения в тестах. @param state состояние @return json */
    public String toCanonicalJson(GameState state) {
        return gson.toJson(toDto(state));
    }

    private StateDto toDto(GameState s) {
        List<StateDto.PlayerDto> players = s.getPlayers().stream().map(p ->
                new StateDto.PlayerDto(p.getName(), p.getBankroll(), p.isDealer(),
                        p.getHands().stream().map(h -> new StateDto.HandDto(
                                h.getCards().stream().map(this::cardDto).toList(),
                                h.getBet(), h.isStanding(), h.isDoubled(), h.isSurrendered(),
                                h.isFromSplit(), h.isSplitAces())).toList())).toList();
        List<StateDto.CardDto> shoe = s.getShoe().remainingView().stream().map(this::cardDto).toList();
        TableRules r = s.getRules();
        return new StateDto(s.getPhase().name(), players, new StateDto.ShoeDto(r.decks(), shoe),
                s.getCurrentPlayerIndex(), s.getCurrentHandIndex(), s.isHoleHidden(),
                new HashMap<>(s.getInsurance()), s.getRoundNumber(), s.getSeed(), s.getShuffleCount(),
                new StateDto.RulesDto(r.decks(), r.dealerHitsSoft17(), r.payout().name(),
                        r.doubleAfterSplit(), r.surrenderAllowed(), r.penetration()));
    }

    private GameState fromDto(StateDto d) {
        List<Player> players = new ArrayList<>();
        for (StateDto.PlayerDto pd : d.players()) {
            Player p = new Player(pd.name(), pd.bankroll(), pd.dealer());
            for (StateDto.HandDto hd : pd.hands()) {
                Hand h = new Hand(hd.bet());
                hd.cards().forEach(c -> h.addCard(card(c)));
                if (hd.fromSplit()) h.markFromSplit(hd.splitAces());
                if (hd.surrendered()) h.surrender();
                if (hd.standing()) h.stand();
                p.addHand(h);
            }
            players.add(p);
        }
        List<Card> shoeCards = d.shoe().remaining().stream().map(this::card).toList();
        Shoe shoe = new Shoe(shoeCards, new java.util.Random(d.seed()));
        StateDto.RulesDto rd = d.rules();
        TableRules rules = new TableRules(rd.decks(), rd.h17(), BlackjackPayout.valueOf(rd.payout()),
                rd.das(), rd.surrender(), rd.penetration());
        return new GameState(GamePhase.valueOf(d.phase()), players, shoe, d.pi(), d.hi(),
                rules, d.holeHidden(), new HashMap<>(d.insurance()), d.roundNumber(), d.seed(), d.shuffleCount());
    }

    private StateDto.CardDto cardDto(Card c) { return new StateDto.CardDto(c.rank().name(), c.suit().name()); }
    private Card card(StateDto.CardDto d) { return new Card(Rank.valueOf(d.rank()), Suit.valueOf(d.suit())); }
}