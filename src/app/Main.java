package app;
import controller.GameController;
import model.GameModel;
import view.ConsoleView;
import view.GuiView;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        GameModel model = new GameModel();
        GameController controller = new GameController(model);

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== BATAILLE NAVALE ===");
        System.out.println("1. Interface Graphique (Swing)");
        System.out.println("2. Interface Console");
        System.out.print("Votre choix : ");
        String choice = scanner.nextLine().trim();

        if ("2".equals(choice)) {
            ConsoleView consoleView = new ConsoleView(controller);
            model.addObserver(consoleView);
            model.notifyObservers("Bienvenue dans la Bataille Navale (Mode Console) !");
            consoleView.run();
        } else {
            GuiView guiView = new GuiView(controller, model);
            model.addObserver(guiView);
            model.notifyObservers("Bienvenue dans la Bataille Navale ! Cliquez sur la grille ennemie pour tirer.");
        }
        scanner.close();
    }
}