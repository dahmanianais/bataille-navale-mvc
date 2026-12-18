package view;
import controller.GameController;
import model.*;
import javax.swing.*;
import java.awt.*;
/**
Interface graphique Swing implémentant GameObserver.
*/
public class GuiView extends JFrame implements GameObserver {
private static final long serialVersionUID = 1L;
private final GameController controller;
private int size;
private JButton[][] playerButtons;
private JButton[][] aiButtons;
private final JPanel gridsPanel;
private final JLabel shipsLabel = new JLabel("Cases rouges restantes — Vous : - | IA : -");
private final JLabel statusLabel = new JLabel("Prêt à jouer !");
private final JLabel legendLabel = new JLabel("Légende : [X Rouge] Touché | [O Gris] Raté | [Bleu foncé] Votre flotte");
public GuiView(GameController controller, GameModel model) {
this.controller = controller;
this.size = GameConfig.getInstance().getGridSize();
this.playerButtons = new JButton[size][size];
this.aiButtons = new JButton[size][size];
 setTitle("Bataille Navale - MVC & Design Patterns");
 setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
 setLayout(new BorderLayout(10, 10));

 // Barre supérieure (Actions)
 JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
 JButton newBtn = new JButton("Nouvelle partie");
 JButton saveBtn = new JButton("Sauvegarder");
 JButton loadBtn = new JButton("Charger");
 JComboBox<String> strategyBox = new JComboBox<>(new String[]{"IA Intelligente", "IA Aléatoire"});
 JComboBox<String> sizeBox = new JComboBox<>(new String[]{"10x10", "8x8"});

 newBtn.addActionListener(e -> controller.startNewGame());
 saveBtn.addActionListener(e -> controller.saveGame());
 loadBtn.addActionListener(e -> controller.loadGame());
 strategyBox.addActionListener(e -> controller.switchStrategy(strategyBox.getSelectedIndex() == 0));
 sizeBox.addActionListener(e -> {
     int selectedSize = sizeBox.getSelectedIndex() == 1 ? 8 : 10;
     controller.changeGridSize(selectedSize);
     rebuildGrids(model);
 });

 topPanel.add(newBtn);
 topPanel.add(saveBtn);
 topPanel.add(loadBtn);
 topPanel.add(new JLabel("Stratégie :"));
 topPanel.add(strategyBox);
 topPanel.add(new JLabel("Grille :"));
 topPanel.add(sizeBox);
 add(topPanel, BorderLayout.NORTH);

 // Grilles côte à côte
 gridsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
 gridsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
 gridsPanel.add(createGridPanel("Votre Flotte", playerButtons, false, size));
 gridsPanel.add(createGridPanel("Flotte Ennemie (Cliquez pour tirer)", aiButtons, true, size));
 add(gridsPanel, BorderLayout.CENTER);

 // Barre d'état + compteur + légende
 JPanel bottomPanel = new JPanel(new BorderLayout(5, 3));
 bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
 statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
 bottomPanel.add(shipsLabel, BorderLayout.NORTH);
 bottomPanel.add(statusLabel, BorderLayout.CENTER);
 bottomPanel.add(legendLabel, BorderLayout.SOUTH);
 add(bottomPanel, BorderLayout.SOUTH);

 pack();
 setLocationRelativeTo(null);
 onGameUpdated("Prêt à jouer !", model);
 setVisible(true);
}
private int countRemainingShipCells(Board board) {
return board.getFleet().getRemainingHealth();
}
private int countTotalShipCells(Board board) {
int total = 0;
for (NavalComponent c : board.getFleet().getComponents()) {
if (c instanceof Ship) {
total += ((Ship) c).getSize();
}
}
return total;
}
private int countHitCells(Board board) {
int hits = 0;
int boardSize = board.getSize();
for (int r = 0; r < boardSize; r++) {
for (int c = 0; c < boardSize; c++) {
if (board.getCell(r, c).getState() == CellState.HIT) {
hits++;
}
}
}
return hits;
}
private JPanel createGridPanel(String title, JButton[][] buttons, boolean clickable, int gridSize) {
JPanel container = new JPanel(new BorderLayout(5, 5));
container.add(new JLabel(title, SwingConstants.CENTER), BorderLayout.NORTH);
 JPanel grid = new JPanel(new GridLayout(gridSize, gridSize, 2, 2));
 for (int r = 0; r < gridSize; r++) {
     for (int c = 0; c < gridSize; c++) {
         JButton btn = new JButton();
         btn.setPreferredSize(new Dimension(46, 46));
         btn.setMinimumSize(new Dimension(46, 46));
         btn.setMargin(new Insets(0, 0, 0, 0));
         btn.setFont(new Font("SansSerif", Font.BOLD, 13));
         btn.setFocusPainted(false);
         btn.setBackground(new Color(200, 225, 245));
         btn.setOpaque(true);
         btn.setBorderPainted(true);
         if (clickable) {
             int row = r, col = c;
             btn.addActionListener(e -> controller.handleShot(row, col));
         } else {
             btn.setEnabled(false);
         }
         buttons[r][c] = btn;
         grid.add(btn);
     }
 }
 container.add(grid, BorderLayout.CENTER);
 return container;
}
public void rebuildGrids(GameModel model) {
int newSize = model.getPlayerBoard().getSize();
this.size = newSize;
playerButtons = new JButton[newSize][newSize];
aiButtons = new JButton[newSize][newSize];
 gridsPanel.removeAll();
 gridsPanel.setLayout(new GridLayout(1, 2, 20, 0));
 gridsPanel.add(createGridPanel("Votre Flotte", playerButtons, false, newSize));
 gridsPanel.add(createGridPanel("Flotte Ennemie (Cliquez pour tirer)", aiButtons, true, newSize));

 gridsPanel.revalidate();
 gridsPanel.repaint();
 pack();
 refreshBoards(model);
}
@Override
public void onGameUpdated(String message, GameModel model) {
SwingUtilities.invokeLater(() -> {
if (playerButtons.length != model.getPlayerBoard().getSize()) {
rebuildGrids(model);
}
int playerLeft = countRemainingShipCells(model.getPlayerBoard());
int playerTotal = countTotalShipCells(model.getPlayerBoard());

     int aiLeft = countRemainingShipCells(model.getAiBoard());
     int aiTotal = countTotalShipCells(model.getAiBoard());
     int aiHits = aiTotal - aiLeft;

     shipsLabel.setText(
         "A couler chez l'IA : " + aiLeft + "/" + aiTotal + " cases restantes (touchées : " + aiHits + ")"
         + " | vos cases restantes : " + playerLeft + "/" + playerTotal + " (touchées : " + aiHits + ")"
     );
     statusLabel.setText(message.replace("\n", " | "));
     refreshBoards(model);
 });
}
private void refreshBoards(GameModel model) {
updateGrid(playerButtons, model.getPlayerBoard(), false, true, model.isGameOver());
updateGrid(aiButtons, model.getAiBoard(), true, false, model.isGameOver());
}
private void updateGrid(JButton[][] buttons, Board board, boolean clickable, boolean showShips, boolean gameOver) {
int gridSize = board.getSize();
for (int r = 0; r < gridSize; r++) {
for (int c = 0; c < gridSize; c++) {
CellState st = board.getCell(r, c).getState();
JButton btn = buttons[r][c];
switch (st) {
case HIT:
btn.setBackground(new Color(220, 60, 60));
btn.setForeground(Color.WHITE);
btn.setText("X");
btn.setEnabled(false);
break;
case MISS:
btn.setBackground(new Color(180, 190, 200));
btn.setForeground(Color.DARK_GRAY);
btn.setText("O");
btn.setEnabled(false);
break;
case SHIP:
btn.setBackground(showShips ? new Color(80, 110, 140) : new Color(200, 225, 245));
btn.setForeground(Color.WHITE);
btn.setText("");
btn.setEnabled(clickable && !gameOver);
break;
default:
btn.setBackground(new Color(200, 225, 245));
btn.setForeground(Color.BLACK);
btn.setText("");
btn.setEnabled(clickable && !gameOver);
break;
}
}
}
}
}