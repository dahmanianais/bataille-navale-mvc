package view;

import controller.GameController;
import model.*;

import java.util.Scanner;

/**
 * Interface console implémentant GameObserver.
 */
public class ConsoleView implements GameObserver {
    private final GameController controller;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleView(GameController controller) {
        this.controller = controller;
    }

    @Override
    public void onGameUpdated(String message, GameModel model) {
        System.out.println("\n========================================");
        System.out.println(message);
        System.out.println("========================================");
        printBoard("VOTRE GRILLE", model.getPlayerBoard(), true);
        printBoard("GRILLE ENNEMIE (IA)", model.getAiBoard(), false);
        System.out.println(model.getPlayerBoard().getFleet().getSummary());
    }

    private void printBoard(String title, Board board, boolean showShips) {
        int size = board.getSize();
        System.out.println("\n--- " + title + " ---");
        System.out.print("   ");
        for (int c = 0; c < size; c++) System.out.print(c + " ");
        System.out.println();
        for (int r = 0; r < size; r++) {
            System.out.print(r + "  ");
            for (int c = 0; c < size; c++) {
                CellState st = board.getCell(r, c).getState();
                char symbol = '.';
                if (st == CellState.HIT) symbol = 'X';
                else if (st == CellState.MISS) symbol = 'O';
                else if (st == CellState.SHIP && showShips) symbol = 'N';
                System.out.print(symbol + " ");
            }
            System.out.println();
        }
    }

    public void run() {
        System.out.println("Commandes : 'ligne col' (ex: 3 4), 'new', 'save', 'load', 'ia smart', 'ia rand', 'quit'");
        while (true) {
            System.out.print("\n> ");
            String line = scanner.nextLine().trim().toLowerCase();
            if (line.equals("quit")) break;
            if (line.equals("new")) controller.startNewGame();
            else if (line.equals("save")) controller.saveGame();
            else if (line.equals("load")) controller.loadGame();
            else if (line.equals("ia smart")) controller.switchStrategy(true);
            else if (line.equals("ia rand")) controller.switchStrategy(false);
            else {
                String[] parts = line.split("\\s+");
                if (parts.length == 2) {
                    try {
                        int r = Integer.parseInt(parts[0]);
                        int c = Integer.parseInt(parts[1]);
                        controller.handleShot(r, c);
                    } catch (NumberFormatException e) {
                        System.out.println("Coordonnées invalides.");
                    }
                } else {
                    System.out.println("Commande inconnue.");
                }
            }
        }
    }
}
