package model;

import java.awt.Point ;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Modèle principal de la bataille navale.
 */
public class GameModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private Board playerBoard;
    private Board aiBoard;
    private TargetingStrategy aiStrategy;
    private boolean gameOver;
    private String winner;
    private int turnCount;

    private transient List<GameObserver> observers = new ArrayList<>();

    public GameModel() {
        this.aiStrategy = new SmartTargetingStrategy();
        newGame();
    }

    public void addObserver(GameObserver observer) {
        if (observers == null) {
            observers = new ArrayList<>();
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void notifyObservers(String message) {
        if (observers == null) return;
        for (GameObserver obs : observers) {
            obs.onGameUpdated(message, this);
        }
    }

    public void newGame() {
        GameConfig config = GameConfig.getInstance();
        playerBoard = new Board("Joueur", config.getGridSize());
        aiBoard = new Board("IA", config.getGridSize());
        playerBoard.placeFleetRandomly(config.getShipSizes());
        aiBoard.placeFleetRandomly(config.getShipSizes());
        gameOver = false;
        winner = null;
        turnCount = 0;
        notifyObservers("Nouvelle partie lancée ! Stratégie IA : " + aiStrategy.getStrategyName());
    }

    public void setAiStrategy(TargetingStrategy strategy) {
        this.aiStrategy = strategy;
        notifyObservers("Stratégie IA changée : " + strategy.getStrategyName());
    }

    public TargetingStrategy getAiStrategy() { return aiStrategy; }
    public Board getPlayerBoard() { return playerBoard; }
    public Board getAiBoard() { return aiBoard; }
    public boolean isGameOver() { return gameOver; }
    public String getWinner() { return winner; }
    public int getTurnCount() { return turnCount; }

    /**
     * Effectue un tour complet : tir du joueur puis riposte de l'IA.
     */
    public void playTurn(int row, int col) {
        if (gameOver) {
            notifyObservers("La partie est terminée. Vainqueur : " + winner);
            return;
        }

        ShotResult playerShot = aiBoard.shoot(row, col);
        if (playerShot == ShotResult.INVALID || playerShot == ShotResult.ALREADY_SHOT) {
            notifyObservers("Tir invalide ou case déjà jouée (" + row + ", " + col + ").");
            return;
        }

        turnCount++;
        StringBuilder log = new StringBuilder();
        log.append("Tour ").append(turnCount).append(" - Vous tirez en (").append(row).append(",").append(col).append(") : ");
        log.append(formatResult(playerShot));

        if (aiBoard.isAllSunk()) {
            gameOver = true;
            winner = "Joueur";
            log.append("\nVICTOIRE ! Vous avez coulé toute la flotte ennemie !");
            notifyObservers(log.toString());
            return;
        }

        // Riposte de l'IA selon sa stratégie active
        Point aiTarget = aiStrategy.chooseTarget(playerBoard);
        ShotResult aiShot = playerBoard.shoot(aiTarget.x, aiTarget.y);
        log.append(" | IA tire en (").append(aiTarget.x).append(",").append(aiTarget.y).append(") : ");
        log.append(formatResult(aiShot));

        if (playerBoard.isAllSunk()) {
            gameOver = true;
            winner = "IA";
            log.append("\nDÉFAITE ! L'IA a coulé toute votre flotte !");
        }

        notifyObservers(log.toString());
    }

    private String formatResult(ShotResult result) {
        switch (result) {
            case HIT: return "TOUCHÉ !";
            case SUNK: return "TOUCHÉ ET COULÉ !";
            case MISS: return "Dans l'eau.";
            default: return result.name();
        }
    }

    /**
     * Restaure l'état d'une partie chargée depuis un fichier.
     */
    public void loadFrom(GameModel loaded) {
        this.playerBoard = loaded.playerBoard;
        this.aiBoard = loaded.aiBoard;
        this.aiStrategy = loaded.aiStrategy;
        this.gameOver = loaded.gameOver;
        this.winner = loaded.winner;
        this.turnCount = loaded.turnCount;
        notifyObservers("Partie chargée depuis la sauvegarde (Tour " + turnCount + ").");
    }
}
