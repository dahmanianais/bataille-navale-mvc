package model;

import java.io.Serializable;
import java.util.Random;

/**
 * Plateau de jeu contenant la grille de cases et la flotte (Composite).
 */
public class Board implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int size;
    private final Cell[][] grid;
    private final Fleet fleet;

    public Board(String ownerName, int size) {
        this.size = size;
        this.grid = new Cell[size][size];
        this.fleet = new Fleet(ownerName);
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                grid[r][c] = new Cell(r, c);
            }
        }
    }

    public int getSize() { return size; }
    public Cell getCell(int row, int col) { return grid[row][col]; }
    public Fleet getFleet() { return fleet; }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public boolean canPlaceShip(int row, int col, int length, boolean horizontal) {
        for (int i = 0; i < length; i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;
            if (!inBounds(r, c) || grid[r][c].getState() != CellState.EMPTY) {
                return false;
            }
        }
        return true;
    }

    public boolean placeShip(Ship ship, int row, int col, boolean horizontal) {
        if (!canPlaceShip(row, col, ship.getSize(), horizontal)) {
            return false;
        }
        for (int i = 0; i < ship.getSize(); i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;
            grid[r][c].placeShip(ship);
        }
        fleet.add(ship);
        return true;
    }

    public void placeFleetRandomly(int[] shipSizes) {
        String[] names = {"Porte-avions", "Croiseur", "Contre-torpilleur", "Sous-marin", "Torpilleur"};
        Random rand = new Random();
        for (int i = 0; i < shipSizes.length; i++) {
            String name = i < names.length ? names[i] : "Navire-" + (i + 1);
            Ship ship = new Ship(name, shipSizes[i]);
            boolean placed = false;
            while (!placed) {
                int r = rand.nextInt(size);
                int c = rand.nextInt(size);
                boolean horizontal = rand.nextBoolean();
                placed = placeShip(ship, r, c, horizontal);
            }
        }
    }

    public ShotResult shoot(int row, int col) {
        if (!inBounds(row, col)) return ShotResult.INVALID;
        Cell cell = grid[row][col];
        if (cell.getState() == CellState.HIT || cell.getState() == CellState.MISS) {
            return ShotResult.ALREADY_SHOT;
        }
        if (cell.getState() == CellState.SHIP) {
            cell.setState(CellState.HIT);
            Ship ship = cell.getShip();
            ship.registerHit();
            return ship.isSunk() ? ShotResult.SUNK : ShotResult.HIT;
        } else {
            cell.setState(CellState.MISS);
            return ShotResult.MISS;
        }
    }

    public boolean isAllSunk() {
        return fleet.isSunk();
    }
}
