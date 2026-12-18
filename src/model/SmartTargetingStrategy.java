package model;

import java.awt.Point;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;

/**
 * Stratégie intelligente : mode chasse aléatoire puis ciblage des cases adjacentes après une touche.
 */
public class SmartTargetingStrategy implements TargetingStrategy {
    private static final long serialVersionUID = 1L;
    private final Queue<Point> targetQueue = new LinkedList<>();
    private final Random random = new Random();

    @Override
    public Point chooseTarget(Board enemyBoard) {
        // Cibler en priorité les cases voisines d'une touche récente
        while (!targetQueue.isEmpty()) {
            Point p = targetQueue.poll();
            if (enemyBoard.inBounds(p.x, p.y)) {
                CellState st = enemyBoard.getCell(p.x, p.y).getState();
                if (st != CellState.HIT && st != CellState.MISS) {
                    return p;
                }
            }
        }

        // Sinon chercher une case touchée dont un voisin n'a pas encore été tiré
        int size = enemyBoard.getSize();
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (enemyBoard.getCell(r, c).getState() == CellState.HIT) {
                    for (int[] d : dirs) {
                        int nr = r + d[0];
                        int nc = c + d[1];
                        if (enemyBoard.inBounds(nr, nc)) {
                            CellState st = enemyBoard.getCell(nr, nc).getState();
                            if (st != CellState.HIT && st != CellState.MISS) {
                                targetQueue.add(new Point(nr, nc));
                            }
                        }
                    }
                }
            }
        }
        if (!targetQueue.isEmpty()) {
            return targetQueue.poll();
        }

        // Sinon tir aléatoire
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
        return "Intelligente (Chasse & Ciblage)";
    }
}
