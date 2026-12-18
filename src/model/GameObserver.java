package model;

/**
 * Interface d'observation des changements du modèle (Patron Observateur).
 */
public interface GameObserver {
    void onGameUpdated(String message, GameModel model);
}