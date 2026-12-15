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
        "Corbet", "Aaron", "Gavin", "Hakon", "Colin", "Milo"
    };

    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    private final List<Unit> units = new ArrayList<Unit>();
    private final BoardPanel board = new BoardPanel();
    private final JLabel statusLabel = new JLabel("Choose your side.", SwingConstants.CENTER);
    private final JLabel turnLabel = new JLabel(" ");
    private JButton chargeButton;
    private JButton ramButton;
    private JButton challengeButton;
    private Side humanSide;
    private Side currentSide;
    private Unit selectedUnit;
    private Timer computerTimer;
    private int turnNumber;
    private int vedaTurnNumber;
    private int vedaChargeTurns;
    private int makaniSummonedTurn;
    private int makaniTurnsRemaining;
    private Unit makani;
    private boolean makaniSummoned;
    private boolean makaniChallengeUsed;
    private boolean ramMode;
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
        private final boolean leader;
        private int row;
        private int col;
        private int health;

        Unit(String name, Side side, int row, int col, int health, boolean leader) {
            this.name = name;
            this.side = side;
            this.row = row;
            this.col = col;
            this.health = health;
            this.leader = leader;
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
            "<html><center>Each team has a leader and six players. "
            + "Defeat the opposing leader or team to win.<br>"
            + "Veda can charge to summon Makani; Yousif can ram.</center></html>",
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
            "<html><b>Team members: 10 HP</b><br>Corbet<br>Aaron<br>Gavin<br>Hakon<br>Colin<br>Milo"
            + "<br><b>Leaders: 25 HP</b><br>Veda (blue)<br>Yousif (red)"
            + "<br><br><b>How to play</b><br>Select a square, then click a neighboring "
            + "empty square to move or an enemy to attack. Defeat the opposing leader "
            + "or all opponents to win.<br><br>Yousif can ram up to 2 squares and deal "
            + "5 damage. Veda spends 2 turns charging to summon Makani for 3 turns. "
            + "Makani can challenge Yousif: he moves 2 squares toward Makani or takes "
            + "5 damage if blocked.</html>");
        roster.setFont(new Font("SansSerif", Font.PLAIN, 14));
        roster.setVerticalAlignment(SwingConstants.TOP);
        sidePanel.add(roster, BorderLayout.CENTER);

        JPanel abilities = new JPanel(new java.awt.GridLayout(0, 1, 4, 4));
        abilities.setOpaque(false);
        chargeButton = new JButton("Charge Makani (0/2)");
        chargeButton.setVisible(false);
        chargeButton.addActionListener(event -> chargeForMakani());
        ramButton = new JButton("Yousif: Ram");
        ramButton.setVisible(false);
        ramButton.addActionListener(event -> beginRam());
        challengeButton = new JButton("Makani: Challenge Yousif");
        challengeButton.setVisible(false);
        challengeButton.addActionListener(event -> challengeYousif());
        abilities.add(chargeButton);
        abilities.add(ramButton);
        abilities.add(challengeButton);

        JButton chooseAgain = new JButton("Choose side again");
        chooseAgain.addActionListener(event -> {
            gameOver = true;
            ramMode = false;
            if (computerTimer != null) {
                computerTimer.stop();
                computerTimer = null;
            }
            cards.show(screens, "welcome");
        });
        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.setOpaque(false);
        bottom.add(abilities, BorderLayout.CENTER);
        bottom.add(chooseAgain, BorderLayout.SOUTH);
        sidePanel.add(bottom, BorderLayout.SOUTH);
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
        ramMode = false;
        turnNumber = 1;
        vedaTurnNumber = 1;
        vedaChargeTurns = 0;
        makaniSummonedTurn = 0;
        makaniTurnsRemaining = 0;
        makani = null;
        makaniSummoned = false;
        makaniChallengeUsed = false;
        gameOver = false;
        units.clear();

        int[] columns = {1, 2, 3, 4, 5, 6};
        for (int i = 0; i < PLAYER_NAMES.length; i++) {
            units.add(new Unit(PLAYER_NAMES[i], Side.VEDA, 1, columns[i], 10, false));
            units.add(new Unit(PLAYER_NAMES[i], Side.YOUSIF,
                BOARD_SIZE - 2, columns[i], 10, false));
        }
        units.add(new Unit("Veda", Side.VEDA, 0, 3, 25, true));
        units.add(new Unit("Yousif", Side.YOUSIF, BOARD_SIZE - 1, 3, 25, true));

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
        if (ramMode) {
            handleRamClick(row, col);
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
                if (clicked.health <= 0) {
                    removeUnit(clicked);
                    result += " " + clicked.name + " is out.";
                }
                finishAction(result);
            }
        } else {
            updateStatus("Choose an empty neighboring square or an adjacent opponent.");
        }
        board.repaint();
    }

    private void chargeForMakani() {
        if (gameOver || currentSide != humanSide || humanSide != Side.VEDA
            || makaniSummoned) {
            return;
        }
        vedaChargeTurns++;
        if (vedaChargeTurns >= 2) {
            int[] spawn = findAdjacentEmpty(unitByName(Side.VEDA, "Veda"));
            if (spawn != null) {
                makani = new Unit("Makani", Side.VEDA, spawn[0], spawn[1], 10, false);
                units.add(makani);
                makaniSummoned = true;
                makaniSummonedTurn = vedaTurnNumber;
                makaniTurnsRemaining = 3;
                finishAction("Makani joined the battlefield for 3 Veda turns!");
                return;
            }
            finishAction("Charge complete, but there is no space beside Veda for Makani.");
            return;
        } else {
            finishAction("Veda spent a turn charging (" + vedaChargeTurns + "/2).");
            return;
        }
    }

    private int[] findAdjacentEmpty(Unit unit) {
        if (unit == null) {
            return null;
        }
        int[][] steps = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] step : steps) {
            int row = unit.row + step[0];
            int col = unit.col + step[1];
            if (insideBoard(row, col) && unitAt(row, col) == null) {
                return new int[]{row, col};
            }
        }
        return null;
    }

    private void beginRam() {
        if (gameOver || currentSide != humanSide || humanSide != Side.YOUSIF) {
            return;
        }
        ramMode = true;
        selectedUnit = unitByName(Side.YOUSIF, "Yousif");
        updateStatus("Click a square 1 or 2 tiles straight from Yousif to ram.");
        board.repaint();
    }

    private void handleRamClick(int row, int col) {
        Unit yousif = unitByName(Side.YOUSIF, "Yousif");
        int rowChange = row - yousif.row;
        int colChange = col - yousif.col;
        int distance = Math.abs(rowChange) + Math.abs(colChange);
        if (distance < 1 || distance > 2 || (rowChange != 0 && colChange != 0)) {
            updateStatus("Choose a square 1 or 2 tiles straight from Yousif.");
            return;
        }

        int stepRow = Integer.signum(rowChange);
        int stepCol = Integer.signum(colChange);
        for (int step = 1; step <= distance; step++) {
            int targetRow = yousif.row + stepRow * step;
            int targetCol = yousif.col + stepCol * step;
            Unit target = unitAt(targetRow, targetCol);
            if (target != null) {
                if (target.side == Side.YOUSIF) {
                    ramMode = false;
                    selectedUnit = null;
                    updateStatus("Yousif cannot ram through a teammate.");
                    board.repaint();
                    return;
                }
                target.health -= 5;
                if (step > 1) {
                    yousif.row = targetRow - stepRow;
                    yousif.col = targetCol - stepCol;
                }
                String message = "Yousif rammed " + target.name + " for 5 damage.";
                if (target.health <= 0) {
                    removeUnit(target);
                    message += " " + target.name + " is out.";
                }
                ramMode = false;
                finishAction(message);
                board.repaint();
                return;
            }
        }
        yousif.row = row;
        yousif.col = col;
        ramMode = false;
        finishAction("Yousif charged forward " + distance + " squares.");
        board.repaint();
    }

    private void challengeYousif() {
        if (gameOver || currentSide != humanSide || humanSide != Side.VEDA
            || makani == null || makaniChallengeUsed) {
            return;
        }
        String result = performChallenge();
        finishAction(result);
        board.repaint();
    }

    private String performChallenge() {
        Unit yousif = unitByName(Side.YOUSIF, "Yousif");
        if (yousif == null || makani == null) {
            return "There is no Yousif or Makani to challenge.";
        }
        makaniChallengeUsed = true;
        boolean movedTwice = true;
        for (int step = 0; step < 2; step++) {
            int before = distance(yousif, makani.row, makani.col);
            boolean moved = false;
            int[][] candidates = {
                {Integer.signum(makani.row - yousif.row), 0},
                {0, Integer.signum(makani.col - yousif.col)}
            };
            for (int[] candidate : candidates) {
                if (candidate[0] == 0 && candidate[1] == 0) {
                    continue;
                }
                int row = yousif.row + candidate[0];
                int col = yousif.col + candidate[1];
                if (insideBoard(row, col) && unitAt(row, col) == null
                    && Math.abs(row - makani.row) + Math.abs(col - makani.col) < before) {
                    yousif.row = row;
                    yousif.col = col;
                    moved = true;
                    break;
                }
            }
            if (!moved) {
                movedTwice = false;
                break;
            }
        }
        if (!movedTwice) {
            yousif.health -= 5;
            if (yousif.health <= 0) {
                removeUnit(yousif);
            }
            return "Makani challenged Yousif. He could not move 2 squares and took 5 damage.";
        } else {
            return "Makani challenged Yousif. He was forced 2 squares toward Makani.";
        }
    }

    private Unit unitByName(Side side, String name) {
        for (Unit unit : units) {
            if (unit.side == side && unit.name.equals(name)) {
                return unit;
            }
        }
        return null;
    }

    private void finishAction(String message) {
        selectedUnit = null;
        ramMode = false;
        Side winner = remainingWinner();
        if (winner != null) {
            gameOver = true;
            updateStatus(message + " " + winner.displayName + " wins!");
            return;
        }

        message = finishSideTurn(currentSide, message);
        currentSide = currentSide.opponent();
        if (currentSide == Side.VEDA) {
            turnNumber++;
            vedaTurnNumber++;
        }
        updateStatus(message);
        board.repaint();
        if (currentSide != humanSide) {
            scheduleComputerTurn();
        }
    }

    private String finishSideTurn(Side side, String message) {
        if (side == Side.VEDA && makani != null && makaniSummonedTurn < vedaTurnNumber) {
            makaniTurnsRemaining--;
            if (makaniTurnsRemaining <= 0) {
                removeUnit(makani);
                message += " Makani's 3 Veda turns are over.";
            }
        }
        return message;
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
        if (computerSide == Side.VEDA && !makaniSummoned) {
            vedaChargeTurns++;
            if (vedaChargeTurns >= 2) {
                int[] spawn = findAdjacentEmpty(unitByName(Side.VEDA, "Veda"));
                if (spawn != null) {
                    makani = new Unit("Makani", Side.VEDA, spawn[0], spawn[1], 10, false);
                    units.add(makani);
                    makaniSummoned = true;
                    makaniSummonedTurn = vedaTurnNumber;
                    makaniTurnsRemaining = 3;
                    finishComputerAction("Veda finished charging and summoned Makani.");
                    return;
                }
            }
            finishComputerAction("Veda is charging to summon Makani (" + vedaChargeTurns + "/2).");
            return;
        }
        if (computerSide == Side.VEDA && makani != null && !makaniChallengeUsed) {
            finishComputerAction(performChallenge());
            return;
        }
        if (computerSide == Side.YOUSIF && tryComputerRam()) {
            return;
        }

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
            if (target.health <= 0) {
                removeUnit(target);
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

    private boolean tryComputerRam() {
        Unit yousif = unitByName(Side.YOUSIF, "Yousif");
        if (yousif == null) {
            return false;
        }
        for (Unit target : new ArrayList<Unit>(units)) {
            if (target.side == Side.YOUSIF) {
                continue;
            }
            int rowChange = target.row - yousif.row;
            int colChange = target.col - yousif.col;
            int distance = Math.abs(rowChange) + Math.abs(colChange);
            if (distance < 1 || distance > 2 || (rowChange != 0 && colChange != 0)) {
                continue;
            }
            int stepRow = Integer.signum(rowChange);
            int stepCol = Integer.signum(colChange);
            boolean pathClear = true;
            for (int step = 1; step < distance; step++) {
                if (unitAt(yousif.row + stepRow * step, yousif.col + stepCol * step) != null) {
                    pathClear = false;
                    break;
                }
            }
            if (!pathClear) {
                continue;
            }

            target.health -= 5;
            if (distance > 1) {
                yousif.row = target.row - stepRow;
                yousif.col = target.col - stepCol;
            }
            String message = "Yousif rammed your " + target.name + " for 5 damage.";
            if (target.health <= 0) {
                removeUnit(target);
                message += " Your " + target.name + " is out.";
            }
            finishComputerAction(message);
            return true;
        }
        return false;
    }

    private void removeUnit(Unit unit) {
        units.remove(unit);
        if (unit == makani) {
            makani = null;
            makaniTurnsRemaining = 0;
        }
    }

    private void finishComputerAction(String message) {
        Side winner = remainingWinner();
        if (winner != null) {
            gameOver = true;
            updateStatus(message + " " + winner.displayName + " wins!");
        } else {
            message = finishSideTurn(currentSide, message);
            currentSide = humanSide;
            if (currentSide == Side.VEDA) {
                turnNumber++;
                vedaTurnNumber++;
            }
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
        boolean vedaLeaderAlive = false;
        boolean yousifLeaderAlive = false;
        boolean vedaTeamAlive = false;
        boolean yousifTeamAlive = false;
        for (Unit unit : units) {
            if (unit.leader && unit.side == Side.VEDA) {
                vedaLeaderAlive = true;
            } else if (unit.leader) {
                yousifLeaderAlive = true;
            } else if (unit.side == Side.VEDA) {
                vedaTeamAlive = true;
            } else {
                yousifTeamAlive = true;
            }
        }
        if (!vedaLeaderAlive || !vedaTeamAlive) {
            return Side.YOUSIF;
        }
        if (!yousifLeaderAlive || !yousifTeamAlive) {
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
        updateAbilityButtons();
    }

    private void updateAbilityButtons() {
        if (chargeButton == null) {
            return;
        }
        boolean playerCanAct = !gameOver && currentSide == humanSide;
        boolean selectedVeda = selectedUnit != null
            && selectedUnit.side == Side.VEDA && selectedUnit.leader;
        boolean selectedYousif = selectedUnit != null
            && selectedUnit.side == Side.YOUSIF && selectedUnit.leader;
        boolean selectedMakani = selectedUnit == makani && makani != null;

        chargeButton.setText("Charge Makani (" + Math.min(vedaChargeTurns, 2) + "/2)");
        chargeButton.setVisible(playerCanAct && selectedVeda && humanSide == Side.VEDA
            && !makaniSummoned);
        chargeButton.setEnabled(true);
        ramButton.setVisible(playerCanAct && selectedYousif && humanSide == Side.YOUSIF
            && !ramMode);
        ramButton.setEnabled(true);
        challengeButton.setText(makani == null
            ? "Makani: Challenge Yousif"
            : "Challenge Yousif (" + makaniTurnsRemaining + " turns left)");
        challengeButton.setVisible(playerCanAct && selectedMakani && humanSide == Side.VEDA
            && !makaniChallengeUsed);
        challengeButton.setEnabled(true);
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
                        g.setColor(unit == makani ? new Color(133, 77, 176) : unit.side.color);
                        g.fillRect(unitX, unitY, size, size);
                        g.setStroke(new BasicStroke(unit.leader || unit == selectedUnit ? 4 : 2));
                        g.setColor(unit == selectedUnit || unit.leader
                            ? new Color(255, 205, 55) : Color.WHITE);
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
