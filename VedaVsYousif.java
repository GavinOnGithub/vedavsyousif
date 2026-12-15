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
    private final JLabel selectedInfoLabel = new JLabel(
        "<html><b>Select a character</b><br>Click any square to see its health and attack.</html>");
    private JButton chargeButton;
    private JButton ramButton;
    private JButton challengeButton;
    private JButton unitAbilityButton;
    private JButton cancelActionButton;
    private Side humanSide;
    private Side currentSide;
    private Unit selectedUnit;
    private Unit inspectedUnit;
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
    private String pendingAction;
    private int jumpTargetRow;
    private int jumpTargetCol;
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
        private final int maxHealth;
        private int row;
        private int col;
        private int health;

        Unit(String name, Side side, int row, int col, int health, boolean leader) {
            this.name = name;
            this.side = side;
            this.row = row;
            this.col = col;
            this.health = health;
            this.maxHealth = health;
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

        JPanel details = new JPanel(new BorderLayout(8, 14));
        details.setOpaque(false);
        selectedInfoLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        selectedInfoLabel.setVerticalAlignment(SwingConstants.TOP);
        details.add(selectedInfoLabel, BorderLayout.NORTH);
        JLabel instructions = new JLabel(
            "<html><b>How to play</b><br>Select a unit, then click a neighboring "
            + "empty square to move or an enemy to attack. Click enemy units when "
            + "nothing is selected to inspect their health and attack. Select a "
            + "character to see its specific attack and available ability.</html>");
        instructions.setFont(new Font("SansSerif", Font.PLAIN, 13));
        instructions.setVerticalAlignment(SwingConstants.TOP);
        details.add(instructions, BorderLayout.CENTER);
        sidePanel.add(details, BorderLayout.CENTER);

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
        unitAbilityButton = new JButton();
        unitAbilityButton.setVisible(false);
        unitAbilityButton.addActionListener(event -> beginUnitAbility());
        cancelActionButton = new JButton("Cancel action");
        cancelActionButton.setVisible(false);
        cancelActionButton.addActionListener(event -> cancelPendingAction());
        abilities.add(chargeButton);
        abilities.add(ramButton);
        abilities.add(challengeButton);
        abilities.add(unitAbilityButton);
        abilities.add(cancelActionButton);

        JButton chooseAgain = new JButton("Choose side again");
        chooseAgain.addActionListener(event -> {
            gameOver = true;
            ramMode = false;
            pendingAction = null;
            selectedUnit = null;
            inspectedUnit = null;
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
        inspectedUnit = null;
        ramMode = false;
        pendingAction = null;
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
            int health = "Corbet".equals(PLAYER_NAMES[i])
                || "Milo".equals(PLAYER_NAMES[i]) ? 7 : 10;
            units.add(new Unit(PLAYER_NAMES[i], Side.VEDA, 1, columns[i], health, false));
            units.add(new Unit(PLAYER_NAMES[i], Side.YOUSIF,
                BOARD_SIZE - 2, columns[i], health, false));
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
        if (gameOver) {
            return;
        }
        if (currentSide != humanSide) {
            inspectedUnit = unitAt(row, col);
            updateStatus(inspectedUnit == null
                ? "The computer is taking its turn."
                : "Inspecting " + inspectedUnit.name + ".");
            board.repaint();
            return;
        }
        if (ramMode) {
            handleRamClick(row, col);
            return;
        }
        if (pendingAction != null) {
            handleUnitAbilityClick(row, col);
            return;
        }

        Unit clicked = unitAt(row, col);
        if (selectedUnit == null) {
            inspectedUnit = clicked;
            if (clicked != null && clicked.side == humanSide) {
                selectedUnit = clicked;
                updateStatus("Selected " + clicked.name + ". Choose a neighboring square.");
            } else if (clicked != null) {
                updateStatus("Inspecting " + clicked.name + ".");
            } else {
                updateStatus("Select a character to see its attacks.");
            }
            board.repaint();
            return;
        }

        if (clicked == selectedUnit) {
            selectedUnit = null;
            inspectedUnit = clicked;
            updateStatus("Selection cleared.");
        } else if (clicked != null && clicked.side == humanSide) {
            selectedUnit = clicked;
            inspectedUnit = clicked;
            updateStatus("Selected " + clicked.name + ". Choose a neighboring square.");
        } else if (clicked != null && isAttackAdjacent(selectedUnit, clicked)) {
            inspectedUnit = clicked;
            int damage = basicAttackDamage(selectedUnit);
            clicked.health -= damage;
            String result = selectedUnit.name + " attacked " + clicked.name
                + " for " + damage + " damage.";
            if (clicked.health <= 0) {
                removeUnit(clicked);
                result += " " + clicked.name + " is out.";
            }
            finishAction(result);
        } else if (clicked == null && canMoveTo(selectedUnit, row, col)) {
            selectedUnit.row = row;
            selectedUnit.col = col;
            inspectedUnit = selectedUnit;
            finishAction(selectedUnit.name + " moved.");
        } else {
            if (clicked != null) {
                inspectedUnit = clicked;
            }
            updateStatus(clicked == null
                ? "Choose an empty neighboring square."
                : "That opponent is out of range. Inspecting " + clicked.name + ".");
        }
        board.repaint();
    }

    private boolean canMoveTo(Unit unit, int row, int col) {
        int rowChange = Math.abs(row - unit.row);
        int colChange = Math.abs(col - unit.col);
        boolean diagonalMove = ("Gavin".equals(unit.name) || "Hakon".equals(unit.name))
            && rowChange == 1 && colChange == 1;
        return insideBoard(row, col) && unitAt(row, col) == null
            && (rowChange + colChange == 1 || diagonalMove);
    }

    private boolean isAttackAdjacent(Unit attacker, Unit target) {
        int rowChange = Math.abs(attacker.row - target.row);
        int colChange = Math.abs(attacker.col - target.col);
        boolean diagonalAttack = ("Gavin".equals(attacker.name)
            || "Hakon".equals(attacker.name)) && rowChange == 1 && colChange == 1;
        return rowChange + colChange == 1 || diagonalAttack;
    }

    private int basicAttackDamage(Unit unit) {
        return "Gavin".equals(unit.name) || "Hakon".equals(unit.name) ? 3 : 1;
    }

    private void beginUnitAbility() {
        if (gameOver || currentSide != humanSide || selectedUnit == null
            || selectedUnit.side != humanSide) {
            return;
        }
        String name = selectedUnit.name;
        if ("Veda".equals(name)) {
            pendingAction = "call";
            updateStatus("Choose a teammate to move next to Veda.");
        } else if ("Yousif".equals(name)) {
            pendingAction = "heal";
            updateStatus("Choose a teammate to heal for 3 HP. Yousif will lose 2 HP.");
        } else if ("Corbet".equals(name) || "Milo".equals(name)) {
            pendingAction = "arrow";
            updateStatus("Choose an enemy in a clear straight line, up to 3 tiles away.");
        } else if ("Aaron".equals(name) || "Colin".equals(name)) {
            pendingAction = "jump-land";
            updateStatus("Choose an empty tile 2 squares away, jumping over an occupied tile.");
        } else if ("Gavin".equals(name) || "Hakon".equals(name)) {
            pendingAction = "diagonal";
            updateStatus("Choose an enemy one diagonal tile away to deal 3 damage.");
        }
        updateAbilityButtons();
        board.repaint();
    }

    private void cancelPendingAction() {
        if (pendingAction == null && !ramMode) {
            return;
        }
        pendingAction = null;
        ramMode = false;
        updateStatus("Action canceled. Select a move or another character.");
        board.repaint();
    }

    private void handleUnitAbilityClick(int row, int col) {
        Unit target = unitAt(row, col);
        if (target != null) {
            inspectedUnit = target;
        }
        if ("arrow".equals(pendingAction)) {
            if (target != null && target.side != humanSide
                && isClearArrowShot(selectedUnit, target)) {
                performDamage(selectedUnit, target, 2, "shot an arrow at");
            } else {
                updateStatus("Choose an enemy within 3 clear tiles in a straight line.");
            }
        } else if ("jump-land".equals(pendingAction)) {
            int rowChange = row - selectedUnit.row;
            int colChange = col - selectedUnit.col;
            boolean straightJump = Math.abs(rowChange) + Math.abs(colChange) == 2
                && (rowChange == 0 || colChange == 0);
            int middleRow = selectedUnit.row + Integer.signum(rowChange);
            int middleCol = selectedUnit.col + Integer.signum(colChange);
            if (insideBoard(row, col) && target == null && straightJump
                && unitAt(middleRow, middleCol) != null) {
                jumpTargetRow = row;
                jumpTargetCol = col;
                pendingAction = "jump-target";
                updateStatus("Choose one enemy next to the landing tile to attack for 3 damage.");
            } else {
                updateStatus("Choose an empty tile 2 squares away with a player in between.");
            }
        } else if ("jump-target".equals(pendingAction)) {
            int rowChange = Math.abs(row - jumpTargetRow);
            int colChange = Math.abs(col - jumpTargetCol);
            if (target != null && target.side != humanSide
                && rowChange <= 1 && colChange <= 1 && rowChange + colChange > 0) {
                selectedUnit.row = jumpTargetRow;
                selectedUnit.col = jumpTargetCol;
                performDamage(selectedUnit, target, 3, "jumped and attacked");
            } else {
                updateStatus("Choose one enemy next to the landing tile.");
            }
        } else if ("diagonal".equals(pendingAction)) {
            if (target != null && target.side != humanSide
                && Math.abs(row - selectedUnit.row) == 1
                && Math.abs(col - selectedUnit.col) == 1) {
                performDamage(selectedUnit, target, 3, "struck diagonally at");
            } else {
                updateStatus("Choose an enemy one diagonal tile away.");
            }
        } else if ("call".equals(pendingAction)) {
            if (target != null && target.side == Side.VEDA && !target.leader) {
                int[] destination = findAdjacentEmpty(unitByName(Side.VEDA, "Veda"));
                if (destination == null) {
                    updateStatus("There is no open space next to Veda.");
                    return;
                }
                target.row = destination[0];
                target.col = destination[1];
                inspectedUnit = target;
                finishAction("Veda called " + target.name + " to his side.");
            } else {
                updateStatus("Choose one of Veda's teammates.");
            }
        } else if ("heal".equals(pendingAction)) {
            Unit yousif = unitByName(Side.YOUSIF, "Yousif");
            if (target != null && target.side == Side.YOUSIF && target != yousif
                && target.health < target.maxHealth && yousif != null) {
                int restored = Math.min(3, target.maxHealth - target.health);
                target.health += restored;
                yousif.health -= 2;
                inspectedUnit = target;
                String message = "Yousif healed " + target.name + " for "
                    + restored + " HP and lost 2 HP.";
                if (yousif.health <= 0) {
                    removeUnit(yousif);
                    message += " Yousif is out.";
                }
                finishAction(message);
            } else {
                updateStatus("Choose an injured teammate other than Yousif.");
            }
        }
        board.repaint();
    }

    private boolean isClearArrowShot(Unit attacker, Unit target) {
        int rowChange = target.row - attacker.row;
        int colChange = target.col - attacker.col;
        int distance = Math.abs(rowChange) + Math.abs(colChange);
        if (distance < 1 || distance > 3 || (rowChange != 0 && colChange != 0)) {
            return false;
        }
        int stepRow = Integer.signum(rowChange);
        int stepCol = Integer.signum(colChange);
        for (int step = 1; step < distance; step++) {
            if (unitAt(attacker.row + stepRow * step, attacker.col + stepCol * step) != null) {
                return false;
            }
        }
        return true;
    }

    private void performDamage(Unit attacker, Unit target, int damage, String action) {
        inspectedUnit = target;
        target.health -= damage;
        String message = attacker.name + " " + action + " " + target.name
            + " for " + damage + " damage.";
        if (target.health <= 0) {
            removeUnit(target);
            message += " " + target.name + " is out.";
        }
        finishAction(message);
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
        pendingAction = null;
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
        if (computerSide == Side.VEDA && tryComputerCall()) {
            return;
        }
        if (computerSide == Side.YOUSIF && tryComputerHeal()) {
            return;
        }
        if (computerSide == Side.YOUSIF && tryComputerRam()) {
            return;
        }

        if (tryComputerJump(computerSide)) {
            return;
        }

        for (Unit computerUnit : units) {
            if (!computerUnit.side.equals(computerSide)
                || !("Corbet".equals(computerUnit.name) || "Milo".equals(computerUnit.name))) {
                continue;
            }
            for (Unit humanUnit : units) {
                if (humanUnit.side == humanSide && isClearArrowShot(computerUnit, humanUnit)) {
                    humanUnit.health -= 2;
                    String message = computerUnit.name + " shot your " + humanUnit.name
                        + " with an arrow for 2 damage.";
                    if (humanUnit.health <= 0) {
                        removeUnit(humanUnit);
                        message += " Your " + humanUnit.name + " is out.";
                    }
                    finishComputerAction(message);
                    return;
                }
            }
        }

        Unit attacker = null;
        Unit target = null;
        for (Unit computerUnit : units) {
            if (computerUnit.side != computerSide) {
                continue;
            }
            for (Unit humanUnit : units) {
                if (humanUnit.side == humanSide && isAttackAdjacent(computerUnit, humanUnit)) {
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
            int damage = basicAttackDamage(attacker);
            target.health -= damage;
            String message = attacker.name + " attacked your " + target.name
                + " for " + damage + " damage.";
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
            int[][] steps = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            if ("Gavin".equals(computerUnit.name) || "Hakon".equals(computerUnit.name)) {
                steps = new int[][]{{-1, -1}, {-1, 1}, {1, -1}, {1, 1},
                    {-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            }
            for (int[] step : steps) {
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

    private boolean tryComputerCall() {
        Unit veda = unitByName(Side.VEDA, "Veda");
        int[] destination = findAdjacentEmpty(veda);
        if (destination == null) {
            return false;
        }
        for (Unit teammate : units) {
            if (teammate.side == Side.VEDA && !teammate.leader && teammate != makani) {
                teammate.row = destination[0];
                teammate.col = destination[1];
                finishComputerAction("Veda called " + teammate.name + " to his side.");
                return true;
            }
        }
        return false;
    }

    private boolean tryComputerHeal() {
        Unit yousif = unitByName(Side.YOUSIF, "Yousif");
        if (yousif == null || yousif.health <= 2) {
            return false;
        }
        for (Unit teammate : units) {
            if (teammate.side == Side.YOUSIF && teammate != yousif
                && teammate.health < teammate.maxHealth) {
                int restored = Math.min(3, teammate.maxHealth - teammate.health);
                teammate.health += restored;
                yousif.health -= 2;
                finishComputerAction("Yousif healed " + teammate.name + " for "
                    + restored + " HP and lost 2 HP.");
                return true;
            }
        }
        return false;
    }

    private boolean tryComputerJump(Side computerSide) {
        for (Unit jumper : units) {
            if (jumper.side != computerSide
                || !("Aaron".equals(jumper.name) || "Colin".equals(jumper.name))) {
                continue;
            }
            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] direction : directions) {
                int middleRow = jumper.row + direction[0];
                int middleCol = jumper.col + direction[1];
                int landingRow = jumper.row + direction[0] * 2;
                int landingCol = jumper.col + direction[1] * 2;
                if (!insideBoard(landingRow, landingCol)
                    || unitAt(middleRow, middleCol) == null
                    || unitAt(landingRow, landingCol) != null) {
                    continue;
                }
                for (Unit target : units) {
                    if (target.side == computerSide
                        || Math.abs(target.row - landingRow) > 1
                        || Math.abs(target.col - landingCol) > 1
                        || target.row == landingRow && target.col == landingCol) {
                        continue;
                    }
                    jumper.row = landingRow;
                    jumper.col = landingCol;
                    target.health -= 3;
                    String message = jumper.name + " jumped and attacked your "
                        + target.name + " for 3 damage.";
                    if (target.health <= 0) {
                        removeUnit(target);
                        message += " Your " + target.name + " is out.";
                    }
                    finishComputerAction(message);
                    return true;
                }
            }
        }
        return false;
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
        if (unit == selectedUnit) {
            selectedUnit = null;
        }
        if (unit == inspectedUnit) {
            inspectedUnit = null;
        }
        if (unit == makani) {
            pendingAction = null;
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
            } else if (unit.side == Side.VEDA && unit != makani) {
                vedaTeamAlive = true;
            } else if (unit.side == Side.YOUSIF) {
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
        updateSelectedInfo();
        updateTurnLabel();
    }

    private void updateSelectedInfo() {
        if (inspectedUnit == null || !units.contains(inspectedUnit)) {
            selectedInfoLabel.setText(
                "<html><b>Select a character</b><br>Click any square to see its health and attack.</html>");
            return;
        }
        String attack = attackDescription(inspectedUnit);
        selectedInfoLabel.setText("<html><b>" + inspectedUnit.name + " ("
            + inspectedUnit.side.displayName + ")</b><br>Health: "
            + inspectedUnit.health + "/" + inspectedUnit.maxHealth + " HP<br>"
            + "Attack: " + attack + "</html>");
    }

    private String attackDescription(Unit unit) {
        if ("Corbet".equals(unit.name) || "Milo".equals(unit.name)) {
            return "Arrow, up to 3 clear tiles away, 2 damage.";
        }
        if ("Aaron".equals(unit.name) || "Colin".equals(unit.name)) {
            return "Jump over a unit and attack one nearby enemy for 3 damage.";
        }
        if ("Gavin".equals(unit.name) || "Hakon".equals(unit.name)) {
            return "Move and attack diagonally; attacks deal 3 damage.";
        }
        if ("Veda".equals(unit.name)) {
            return "Call a teammate to an open tile next to Veda; charge to summon Makani.";
        }
        if ("Yousif".equals(unit.name)) {
            return "Ram up to 2 tiles for 5 damage; heal a teammate for 3 HP at a cost of 2 HP.";
        }
        if ("Makani".equals(unit.name)) {
            return "Challenge Yousif to move 2 tiles toward Makani or take 5 damage.";
        }
        return "Adjacent attack for 1 damage.";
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
        boolean selectedPlayer = selectedUnit != null && !selectedUnit.leader
            && selectedUnit != makani;

        chargeButton.setText("Charge Makani (" + Math.min(vedaChargeTurns, 2) + "/2)");
        chargeButton.setVisible(playerCanAct && pendingAction == null && !ramMode
            && selectedVeda && humanSide == Side.VEDA
            && !makaniSummoned);
        chargeButton.setEnabled(true);
        ramButton.setVisible(playerCanAct && pendingAction == null && selectedYousif
            && humanSide == Side.YOUSIF
            && !ramMode);
        ramButton.setEnabled(true);
        challengeButton.setText(makani == null
            ? "Makani: Challenge Yousif"
            : "Challenge Yousif (" + makaniTurnsRemaining + " turns left)");
        challengeButton.setVisible(playerCanAct && pendingAction == null && !ramMode
            && selectedMakani && humanSide == Side.VEDA
            && !makaniChallengeUsed);
        challengeButton.setEnabled(true);

        unitAbilityButton.setVisible(playerCanAct && pendingAction == null && !ramMode
            && selectedUnit != null
            && selectedUnit.side == humanSide
            && (selectedPlayer || selectedVeda || selectedYousif));
        if (selectedPlayer) {
            String name = selectedUnit.name;
            if ("Corbet".equals(name) || "Milo".equals(name)) {
                unitAbilityButton.setText("Shoot arrow (2 damage)");
            } else if ("Aaron".equals(name) || "Colin".equals(name)) {
                unitAbilityButton.setText("Jump and attack (3 damage)");
            } else if ("Gavin".equals(name) || "Hakon".equals(name)) {
                unitAbilityButton.setText("Diagonal strike (3 damage)");
            }
        } else if (selectedVeda) {
            unitAbilityButton.setText("Call a teammate");
        } else if (selectedYousif) {
            unitAbilityButton.setText("Heal a teammate (+3/-2 HP)");
        }
        cancelActionButton.setVisible(playerCanAct && (pendingAction != null || ramMode));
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
                        g.setStroke(new BasicStroke(
                            unit.leader || unit == selectedUnit || unit == inspectedUnit ? 4 : 2));
                        g.setColor(unit == selectedUnit || unit.leader
                            ? new Color(255, 205, 55)
                            : unit == inspectedUnit ? new Color(100, 255, 220) : Color.WHITE);
                        g.drawRect(unitX, unitY, size, size);

                        g.setFont(new Font("SansSerif", Font.BOLD, 11));
                        g.setColor(Color.BLACK);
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
