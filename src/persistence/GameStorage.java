package persistence;

import model.GameModel;
import java.io.*;

/**
 * Gère la sauvegarde et le chargement d'une partie sur fichier.
 */
public class GameStorage {
    private static final String DEFAULT_FILE = "bataille_navale_save.ser";

    public static void save(GameModel model) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DEFAULT_FILE))) {
            oos.writeObject(model);
        }
    }

    public static GameModel load() throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DEFAULT_FILE))) {
            return (GameModel) ois.readObject();
        }
    }
}
