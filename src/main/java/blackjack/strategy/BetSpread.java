package blackjack.strategy;

/**
 * Разброс ставок 1–8 юнитов по истинному счёту.
 * При TC &lt; 2 играем минимум, иначе floor(TC) с потолком 8.
 */
public final class BetSpread {
    private BetSpread() { }

    /**
     * Число юнитов ставки.
     * @param trueCount истинный счёт
     * @return юниты 1..8
     */
    public static int unitsFor(double trueCount) {
        if (trueCount < 2) return 1;
        return Math.min(8, (int) Math.floor(trueCount));
    }
}