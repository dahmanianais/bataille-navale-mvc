package model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * Représente un navire individuel (Feuille du patron Composite).
 */
public class Ship implements NavalComponent {
    private static final long serialVersionUID = 1L;
    private final String name;
    private final int size;
    private int hits = 0;
    private final List<Point> positions = new ArrayList<>();

    public Ship(String name, int size) {
        this.name = name;
        this.size = size;
    }

    public void addPosition(int row, int col) {
        positions.add(new Point(row, col));
    }

    public List<Point> getPositions() {
        return positions;
    }

    public int getSize() {
        return size;
    }

    public void registerHit() {
        if (hits < size) {
            hits++;
        }
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isSunk() {
        return hits >= size;
    }

    @Override
    public int getRemainingHealth() {
        return Math.max(0, size - hits);
    }

    @Override
    public String getSummary() {
        return name + " (PV: " + getRemainingHealth() + "/" + size + (isSunk() ? " - COULÉ" : "") + ")";
    }
}