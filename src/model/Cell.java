package model;

import java.io.Serializable;

public class Cell implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int row;
    private final int col;
    private CellState state = CellState.EMPTY;
    private Ship ship;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public CellState getState() { return state; }
    public void setState(CellState state) { this.state = state; }
    public Ship getShip() { return ship; }

    public void placeShip(Ship ship) {
        this.ship = ship;
        this.state = CellState.SHIP;
        ship.addPosition(row, col);
    }
}
