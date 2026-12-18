package model;

import java.awt.Point;
import java.util.Random;

/**
 * Stratégie aléatoire simple.
 */
public class RandomTargetingStrategy implements TargetingStrategy {
    private static final long serialVersionUID = 1L;
    private final Random random = new Random();

    @Override
    public Point chooseTarget(Board enemyBoard) {
        int size = enemyBoard.getSize();
        int r, c;
        do {
            r = random.nextInt(size);
            c = random.nextInt(size);
        } while (enemyBoard.getCell(r, c).getState() == CellState.HIT
              || enemyBoard.getCell(r, c).getState() == CellState.MISS);
        return new Point(r, c);
    }

    @Override
    public String getStrategyName() {
        return "Aléatoire";
    }
}