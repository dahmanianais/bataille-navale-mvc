package model;

import java.io.Serializable;

/**
 * Interface commune pour un navire ou une flotte entière (Patron Composite).
 */
public interface NavalComponent extends Serializable {
    String getName();
    boolean isSunk();
    int getRemainingHealth();
    String getSummary();
}