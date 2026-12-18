package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente une flotte regroupant plusieurs NavalComponent (Composite).
 */
public class Fleet implements NavalComponent {
    private static final long serialVersionUID = 1L;
    private final String name;
    private final List<NavalComponent> components = new ArrayList<>();

    public Fleet(String name) {
        this.name = name;
    }

    public void add(NavalComponent component) {
        components.add(component);
    }

    public void remove(NavalComponent component) {
        components.remove(component);
    }

    public List<NavalComponent> getComponents() {
        return components;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean isSunk() {
        if (components.isEmpty()) return false;
        for (NavalComponent c : components) {
            if (!c.isSunk()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int getRemainingHealth() {
        int total = 0;
        for (NavalComponent c : components) {
            total += c.getRemainingHealth();
        }
        return total;
    }

    @Override
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Flotte ").append(name).append(" (PV totaux: ").append(getRemainingHealth()).append(")\n");
        for (NavalComponent c : components) {
            sb.append("  - ").append(c.getSummary()).append("\n");
        }
        return sb.toString();
    }
}