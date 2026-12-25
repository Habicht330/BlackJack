package blackjack.strategy;

import blackjack.engine.ActionType;

/**
 * Ячейка таблицы базовой стратегии. Enum с поведением:
 * сама разрешает себя в конкретное действие с учётом правил стола.
 */
public enum StrategyCell {
    /** Hit. */ H,
    /** Stand. */ S,
    /** Double, иначе Hit. */ D,
    /** Double, иначе Stand. */ DS,
    /** Split. */ P,
    /** Surrender, иначе Hit. */ R;

    /**
     * Разрешает ячейку в действие.
     * @param canDouble доступен ли дабл (DAS/карты)
     * @param canSplit доступен ли сплит
     * @param canSurrender доступна ли сдача
     * @return конкретное действие
     */
    public ActionType resolve(boolean canDouble, boolean canSplit, boolean canSurrender) {
        return switch (this) {
            case H -> ActionType.HIT;
            case S -> ActionType.STAND;
            case D -> canDouble ? ActionType.DOUBLE_DOWN : ActionType.HIT;
            case DS -> canDouble ? ActionType.DOUBLE_DOWN : ActionType.STAND;
            case P -> canSplit ? ActionType.SPLIT : ActionType.HIT;
            case R -> canSurrender ? ActionType.SURRENDER : ActionType.HIT;
        };
    }
}