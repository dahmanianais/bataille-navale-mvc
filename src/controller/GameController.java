package controller;

import model.GameConfig;
import model.GameModel;
import model.RandomTargetingStrategy;
import model.SmartTargetingStrategy;
import persistence.GameStorage;

/**
 * Contrôleur MVC : reçoit les actions de la vue et pilote le modèle.
 */
public class GameController {
    private final GameModel model;

    public GameController(GameModel model) {
        this.model = model;
    }
    public void changeGridSize(int size) {
    	GameConfig.getInstance().setGridSize(size);
    	model.newGame();
    }

    public void handleShot(int row, int col) {
        model.playTurn(row, col);
    }

    public void startNewGame() {
        model.newGame();
    }

    public void switchStrategy(boolean smart) {
        if (smart) {
            model.setAiStrategy(new SmartTargetingStrategy());
        } else {
            model.setAiStrategy(new RandomTargetingStrategy());
        }
    }

    public void saveGame() {
        try {
            GameStorage.save(model);
            model.notifyObservers("Partie sauvegardée avec succès.");
        } catch (Exception e) {
            model.notifyObservers("Erreur de sauvegarde : " + e.getMessage());
        }
    }

    public void loadGame() {
        try {
            GameModel loaded = GameStorage.load();
            model.loadFrom(loaded);
        } catch (Exception e) {
            model.notifyObservers("Impossible de charger la sauvegarde : " + e.getMessage());
        }
    }
}
