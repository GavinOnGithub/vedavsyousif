import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class VedaVsYousif extends JFrame {
    private static final int BOARD_SIZE = 8;
    private static final String[] PLAYER_NAMES = {
        "Corbet", "Aaron", "Gavin", "Hakon", "Colin"
    };

    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    private final List<Unit> units = new ArrayList<Unit>();
    private final BoardPanel board = new BoardPanel();
    private final JLabel statusLabel = new JLabel("Choose your side.", SwingConstants.CENTER);
    private final JLabel turnLabel = new JLabel(" ");
    private Side humanSide;
    private Side currentSide;
    private Unit selectedUnit;
    private Timer computerTimer;
    private int turnNumber;
    private boolean gameOver;

    private enum Side {
        VEDA("Veda", new Color(50, 115, 220)),
        YOUSIF("Yousif", new Color(220, 65, 65));

        private final String displayName;
        private final Color color;

        Side(String displayName, Color color) {
            this.displayName = displayName;
            this.color = color;
        }

        private Side opponent() {
            return this == VEDA ? YOUSIF : VEDA;
        }
    }

    private static class Unit {
        private final String name;
        private final Side side;
        private int row;
        private int col;
        private int health = 2;

        Unit(String name, Side side, int row, int col) {
            this.name = name;
            this.side = side;
            this.row = row;
            this.col = col;
        }
    }

    public VedaVsYousif() {
        super("Veda vs Yousif");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        screens.add(createWelcomeScreen(), "welcome");
        screens.add(createGameScreen(), "game");
        setContentPane(screens);
        cards.show(screens, "welcome");
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createWelcomeScreen() {
        JPanel welcome = new JPanel(new BorderLayout(12, 12));
        welcome.setBorder(BorderFactory.createEmptyBorder(48, 64, 48, 64));
        welcome.setBackground(new Color(245, 247, 252));

        JLabel title = new JLabel("Veda vs Yousif", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 34));
        JLabel subtitle = new JLabel(
            "Choose a side to begin the battle", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 18));

        JPanel heading = new JPanel(new BorderLayout(8, 8));
        heading.setOpaque(false);
        heading.add(title, BorderLayout.CENTER);
        heading.add(subtitle, BorderLayout.SOUTH);
        welcome.add(heading, BorderLayout.NORTH);

        JPanel choices = new JPanel();
        choices.setOpaque(false);
        JButton vedaButton = sideButton(Side.VEDA);
        JButton yousifButton = sideButton(Side.YOUSIF);
        choices.add(vedaButton);
        choices.add(yousifButton);
        welcome.add(choices, BorderLayout.CENTER);

        JLabel instructions = new JLabel(
            "<html><center>Move one square at a time. Click an adjacent opponent "
            + "to attack.<br>Each player can take two hits. Defeat all five to win.</center></html>",
            SwingConstants.CENTER);
        instructions.setFont(new Font("SansSerif", Font.PLAIN, 14));
        welcome.add(instructions, BorderLayout.SOUTH);
        return welcome;
    }

    private JButton sideButton(final Side side) {
        JButton button = new JButton("Play as " + side.displayName);
        button.setFont(new Font("SansSerif", Font.BOLD, 18));
        button.setForeground(Color.WHITE);
        button.setBackground(side.color);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(190, 62));
        button.addActionListener(event -> startGame(side));
        return button;
    }

    private JPanel createGameScreen() {
        JPanel game = new JPanel(new BorderLayout(16, 8));
        game.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        game.setBackground(new Color(245, 247, 252));

        board.setPreferredSize(new Dimension(624, 624));
        game.add(board, BorderLayout.CENTER);

        JPanel sidePanel = new JPanel(new BorderLayout(8, 16));
        sidePanel.setPreferredSize(new Dimension(250, 624));
        sidePanel.setBorder(BorderFactory.createEmptyBorder(14, 8, 8, 8));
        sidePanel.setBackground(new Color(245, 247, 252));

        JPanel messages = new JPanel(new BorderLayout(6, 12));
        messages.setOpaque(false);
        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        statusLabel.setVerticalAlignment(SwingConstants.TOP);
        messages.add(turnLabel, BorderLayout.NORTH);
        messages.add(statusLabel, BorderLayout.CENTER);
        sidePanel.add(messages, BorderLayout.NORTH);

        JLabel roster = new JLabel(
            "<html><b>Your team</b><br>Corbet<br>Aaron<br>Gavin<br>Hakon<br>Colin"
            + "<br><br><b>How to play</b><br>Click one of your squares, then an "
            + "empty neighboring square to move.<br><br>Click an adjacent enemy "
            + "square to attack. Each unit has 2 health.</html>");
        roster.setFont(new Font("SansSerif", Font.PLAIN, 14));
        roster.setVerticalAlignment(SwingConstants.TOP);
        sidePanel.add(roster, BorderLayout.CENTER);

        JButton chooseAgain = new JButton("Choose side again");
        chooseAgain.addActionListener(event -> {
            gameOver = true;
            if (computerTimer != null) {
                computerTimer.stop();
                computerTimer = null;
            }
            cards.show(screens, "welcome");
        });
        sidePanel.add(chooseAgain, BorderLayout.SOUTH);
        game.add(sidePanel, BorderLayout.EAST);
        return game;
    }

    private void startGame(Side chosenSide) {
        if (computerTimer != null) {
            computerTimer.stop();
            computerTimer = null;
        }
        humanSide = chosenSide;
        currentSide = Side.VEDA;
        selectedUnit = null;
        turnNumber = 1;
        gameOver = false;
        units.clear();

        int[] columns = {1, 2, 3, 4, 5};
        for (int i = 0; i < PLAYER_NAMES.length; i++) {
            units.add(new Unit(PLAYER_NAMES[i], Side.VEDA, 0, columns[i]));
            units.add(new Unit(PLAYER_NAMES[i], Side.YOUSIF, BOARD_SIZE - 1, columns[i]));
        }

        cards.show(screens, "game");
        updateStatus("Select one of your players.");
        board.repaint();
        if (currentSide != humanSide) {
            scheduleComputerTurn();
        }
    }

    private void handleBoardClick(int row, int col) {
        if (gameOver || currentSide != humanSide) {
            return;
        }

        Unit clicked = unitAt(row, col);
        if (selectedUnit == null) {
            if (clicked != null && clicked.side == humanSide) {
                selectedUnit = clicked;
                updateStatus("Selected " + clicked.name + ". Choose a neighboring square.");
            } else {
                updateStatus("Select one of your players first.");
            }
            board.repaint();
            return;
        }

        if (clicked == selectedUnit) {
            selectedUnit = null;
            updateStatus("Selection cleared.");
        } else if (clicked != null && clicked.side == humanSide) {
            selectedUnit = clicked;
            updateStatus("Selected " + clicked.name + ". Choose a neighboring square.");
        } else if (distance(selectedUnit, row, col) == 1) {
            if (clicked == null) {
                selectedUnit.row = row;
                selectedUnit.col = col;
                finishAction(selectedUnit.name + " moved.");
            } else {
                clicked.health--;
                String result = selectedUnit.name + " attacked " + clicked.name + ".";
                if (clicked.health == 0) {
                    units.remove(clicked);
                    result += " " + clicked.name + " is out.";
                }
                finishAction(result);
            }
        } else {
            updateStatus("Choose an empty neighboring square or an adjacent opponent.");
        }
        board.repaint();
    }

    private void finishAction(String message) {
        selectedUnit = null;
        Side winner = remainingWinner();
        if (winner != null) {
            gameOver = true;
            updateStatus(message + " " + winner.displayName + " wins!");
            return;
        }

        currentSide = currentSide.opponent();
        if (currentSide == Side.VEDA) {
            turnNumber++;
        }
        updateStatus(message);
        if (currentSide != humanSide) {
            scheduleComputerTurn();
        }
    }

    private void scheduleComputerTurn() {
        updateTurnLabel();
        computerTimer = new Timer(650, event -> {
            computerTimer = null;
            makeComputerMove();
        });
        computerTimer.setRepeats(false);
        computerTimer.start();
    }

    private void makeComputerMove() {
        if (gameOver) {
            return;
        }

        Side computerSide = humanSide.opponent();
        Unit attacker = null;
        Unit target = null;
        for (Unit computerUnit : units) {
            if (computerUnit.side != computerSide) {
                continue;
            }
            for (Unit humanUnit : units) {
                if (humanUnit.side == humanSide
                    && distance(computerUnit, humanUnit.row, humanUnit.col) == 1) {
                    attacker = computerUnit;
                    target = humanUnit;
                    break;
                }
            }
            if (attacker != null) {
                break;
            }
        }

        if (attacker != null) {
            target.health--;
            String message = attacker.name + " attacked your " + target.name + ".";
            if (target.health == 0) {
                units.remove(target);
                message += " Your " + target.name + " is out.";
            }
            finishComputerAction(message);
            return;
        }

        Unit mover = null;
        int moveRow = -1;
        int moveCol = -1;
        int bestDistance = Integer.MAX_VALUE;
        for (Unit computerUnit : units) {
            if (computerUnit.side != computerSide) {
                continue;
            }
            for (int[] step : new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                int nextRow = computerUnit.row + step[0];
                int nextCol = computerUnit.col + step[1];
                if (!insideBoard(nextRow, nextCol) || unitAt(nextRow, nextCol) != null) {
                    continue;
                }
                int nearest = nearestHumanDistance(nextRow, nextCol);
                if (nearest < bestDistance) {
                    bestDistance = nearest;
                    mover = computerUnit;
                    moveRow = nextRow;
                    moveCol = nextCol;
                }
            }
        }

        if (mover == null) {
            finishComputerAction("The other team has no legal move.");
            return;
        }
        mover.row = moveRow;
        mover.col = moveCol;
        finishComputerAction(mover.name + " moved.");
    }

    private void finishComputerAction(String message) {
        Side winner = remainingWinner();
        if (winner != null) {
            gameOver = true;
            updateStatus(message + " " + winner.displayName + " wins!");
        } else {
            currentSide = humanSide;
            updateStatus(message + " Your turn.");
        }
        board.repaint();
    }

    private int nearestHumanDistance(int row, int col) {
        int nearest = Integer.MAX_VALUE;
        for (Unit unit : units) {
            if (unit.side == humanSide) {
                nearest = Math.min(nearest, Math.abs(row - unit.row) + Math.abs(col - unit.col));
            }
        }
        return nearest;
    }

    private Side remainingWinner() {
        boolean vedaAlive = false;
        boolean yousifAlive = false;
        for (Unit unit : units) {
            if (unit.side == Side.VEDA) {
                vedaAlive = true;
            } else {
                yousifAlive = true;
            }
        }
        if (!vedaAlive) {
            return Side.YOUSIF;
        }
        if (!yousifAlive) {
            return Side.VEDA;
        }
        return null;
    }

    private Unit unitAt(int row, int col) {
        for (Unit unit : units) {
            if (unit.row == row && unit.col == col) {
                return unit;
            }
        }
        return null;
    }

    private static int distance(Unit unit, int row, int col) {
        return Math.abs(unit.row - row) + Math.abs(unit.col - col);
    }

    private static boolean insideBoard(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }

    private void updateStatus(String message) {
        statusLabel.setText("<html><div style='text-align:center'>" + message + "</div></html>");
        updateTurnLabel();
    }

    private void updateTurnLabel() {
        if (humanSide == null) {
            turnLabel.setText(" ");
            return;
        }
        String actingSide = currentSide == humanSide ? "Your turn" : "Computer turn";
        turnLabel.setText("Turn " + turnNumber + " - " + actingSide);
        turnLabel.setForeground(currentSide.color);
    }

    private class BoardPanel extends JPanel {
        BoardPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(75, 82, 98), 2));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    int cell = Math.min(getWidth(), getHeight()) / BOARD_SIZE;
                    int offsetX = (getWidth() - cell * BOARD_SIZE) / 2;
                    int offsetY = (getHeight() - cell * BOARD_SIZE) / 2;
                    int col = (event.getX() - offsetX) / cell;
                    int row = (event.getY() - offsetY) / cell;
                    if (event.getX() >= offsetX && event.getY() >= offsetY
                        && insideBoard(row, col)) {
                        handleBoardClick(row, col);
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cell = Math.min(getWidth(), getHeight()) / BOARD_SIZE;
            int offsetX = (getWidth() - cell * BOARD_SIZE) / 2;
            int offsetY = (getHeight() - cell * BOARD_SIZE) / 2;
            for (int row = 0; row < BOARD_SIZE; row++) {
                for (int col = 0; col < BOARD_SIZE; col++) {
                    int x = offsetX + col * cell;
                    int y = offsetY + row * cell;
                    g.setColor((row + col) % 2 == 0
                        ? new Color(231, 238, 226) : new Color(205, 220, 198));
                    g.fillRect(x, y, cell, cell);
                    g.setColor(new Color(170, 182, 166));
                    g.drawRect(x, y, cell, cell);

                    Unit unit = unitAt(row, col);
                    if (unit != null) {
                        int size = cell - 18;
                        int unitX = x + (cell - size) / 2;
                        int unitY = y + 5;
                        g.setColor(unit.side.color);
                        g.fillRect(unitX, unitY, size, size);
                        g.setStroke(new BasicStroke(3));
                        g.setColor(unit == selectedUnit ? new Color(255, 205, 55) : Color.WHITE);
                        g.drawRect(unitX, unitY, size, size);

                        g.setFont(new Font("SansSerif", Font.BOLD, 11));
                        g.setColor(Color.WHITE);
                        String name = unit.name;
                        int textWidth = g.getFontMetrics().stringWidth(name);
                        g.drawString(name, x + (cell - textWidth) / 2, y + cell - 8);
                        g.setFont(new Font("SansSerif", Font.BOLD, 13));
                        String health = unit.health + " HP";
                        int healthWidth = g.getFontMetrics().stringWidth(health);
                        g.drawString(health, x + (cell - healthWidth) / 2, unitY + size / 2 + 5);
                    }
                }
            }
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VedaVsYousif().setVisible(true));
    }
}
