package model;

import java.io.Serializable;

/**
 * Configuration globale de la partie (Patron Singleton).
 */
public class GameConfig implements Serializable {
    private static final long serialVersionUID = 1L;
    private static GameConfig instance;

    private int gridSize = 10;
    private int[] shipSizes = {5, 4, 3, 3, 2}; // Porte-avions, Croiseur, Contre-torpilleurs, Torpilleur

    private GameConfig() {}

    public static synchronized GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }

    public int getGridSize() {
        return gridSize;
    }

    public void setGridSize(int gridSize) { 
    	if (gridSize == 8) { 
    		this.gridSize = 8;
    		this.shipSizes = new int[]{4, 3, 3, 2}; 
    		} // 4 navires, rythme plus rapide }
    		else {
    			this.gridSize = 10;
    			this.shipSizes = new int[]{5, 4, 3, 3, 2}; // 5 navires classiques } }
    		}
    	
    }

    public int[] getShipSizes() {
        return shipSizes;
    }
}
