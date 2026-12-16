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
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class VedaVsYousif extends JFrame {
    private static final int BOARD_SIZE = 8;
    private static final String[] VEDA_PLAYER_NAMES = {
        "Corbett", "Alejandro", "Gavin D", "An", "Aaron", "Milo"
    };
    private static final String[] YOUSIF_PLAYER_NAMES = {
        "Toren", "Gavin A", "Colin", "Hakan", "Lucas", "Rowan"
    };

    private final CardLayout cards = new CardLayout();
    private final JPanel screens = new JPanel(cards);
    private final List<Unit> units = new ArrayList<Unit>();
    private final BoardPanel board = new BoardPanel();
    private final JLabel statusLabel = new JLabel("Choose your side.", SwingConstants.CENTER);
    private final JLabel turnLabel = new JLabel(" ");
    private final JLabel selectedInfoLabel = new JLabel(
        "<html><b>Select a character</b><br>Click any square to see its health and attack.</html>");
    private JButton summonButton;
    private JButton ramButton;
    private JButton challengeButton;
    private JButton makaniStrikeButton;
    private JButton unitAbilityButton;
    private JButton cancelActionButton;
    private JRadioButton computerModeButton;
    private JRadioButton twoPlayerModeButton;
    private boolean twoPlayerMode;
    private Side humanSide;
    private Side currentSide;
    private Unit selectedUnit;
    private Unit inspectedUnit;
    private Timer computerTimer;
    private int turnNumber;
    private int vedaTurnNumber;
    private int vedaSummonReadyTurn;
    private int makaniSummonedTurn;
    private int makaniTurnsRemaining;
    private Unit makani;
    private Unit clementine;
    private int clementineSummonedTurn;
    private int clementineTurnsRemaining;
    private int clementineSummonReadyTurn;
    private int vedaDoubleDamageTurns;
    private int vedaDoubleDamageAppliedTurn;
    private boolean makaniChallengeUsed;
    private boolean computerVedaCallUsed;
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

        JPanel choices = new JPanel(new BorderLayout(8, 18));
        choices.setOpaque(false);
        JPanel sideChoices = new JPanel();
        sideChoices.setOpaque(false);
        JButton vedaButton = sideButton(Side.VEDA);
        JButton yousifButton = sideButton(Side.YOUSIF);
        sideChoices.add(vedaButton);
        sideChoices.add(yousifButton);
        choices.add(sideChoices, BorderLayout.NORTH);

        JPanel gameModes = new JPanel();
        gameModes.setOpaque(false);
        computerModeButton = new JRadioButton("Play against the computer");
        computerModeButton.setOpaque(false);
        computerModeButton.setSelected(true);
        twoPlayerModeButton = new JRadioButton("Play with another person (no AI)");
        twoPlayerModeButton.setOpaque(false);
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(computerModeButton);
        modeGroup.add(twoPlayerModeButton);
        gameModes.add(computerModeButton);
        gameModes.add(twoPlayerModeButton);
        choices.add(gameModes, BorderLayout.CENTER);
        welcome.add(choices, BorderLayout.CENTER);

        JLabel instructions = new JLabel(
            "<html><center>Choose a side and game mode above. In two-player mode, "
            + "pass control after each turn.<br>Each team has a leader and six players.</center></html>",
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
        summonButton = new JButton("Summon Makani");
        summonButton.setVisible(false);
        summonButton.addActionListener(event -> summonMakani());
        ramButton = new JButton("Yousif: Ram");
        ramButton.setVisible(false);
        ramButton.addActionListener(event -> beginRam());
        challengeButton = new JButton("Makani: Challenge Yousif");
        challengeButton.setVisible(false);
        challengeButton.addActionListener(event -> challengeYousif());
        makaniStrikeButton = new JButton("Makani: Strike (1 damage)");
        makaniStrikeButton.setVisible(false);
        makaniStrikeButton.addActionListener(event -> beginMakaniStrike());
        unitAbilityButton = new JButton();
        unitAbilityButton.setVisible(false);
        unitAbilityButton.addActionListener(event -> beginUnitAbility());
        cancelActionButton = new JButton("Cancel action");
        cancelActionButton.setVisible(false);
        cancelActionButton.addActionListener(event -> cancelPendingAction());
        abilities.add(summonButton);
        abilities.add(ramButton);
        abilities.add(challengeButton);
        abilities.add(makaniStrikeButton);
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
        twoPlayerMode = twoPlayerModeButton.isSelected();
        currentSide = twoPlayerMode ? chosenSide : Side.VEDA;
        selectedUnit = null;
        inspectedUnit = null;
        ramMode = false;
        pendingAction = null;
        turnNumber = 1;
        vedaTurnNumber = 1;
        vedaSummonReadyTurn = 1;
        makaniSummonedTurn = 0;
        makaniTurnsRemaining = 0;
        makani = null;
        clementine = null;
        clementineSummonedTurn = 0;
        clementineTurnsRemaining = 0;
        clementineSummonReadyTurn = 1;
        vedaDoubleDamageTurns = 0;
        vedaDoubleDamageAppliedTurn = 0;
        makaniChallengeUsed = false;
        computerVedaCallUsed = false;
        gameOver = false;
        units.clear();

        int[] columns = {0, 1, 3, 4, 6, BOARD_SIZE - 1};
        for (int i = 0; i < columns.length; i++) {
            String vedaName = VEDA_PLAYER_NAMES[i];
            String yousifName = YOUSIF_PLAYER_NAMES[i];
            int vedaHealth = "Corbett".equals(vedaName) || "Milo".equals(vedaName) ? 7 : 10;
            int yousifHealth = 10;
            units.add(new Unit(vedaName, Side.VEDA, 1, columns[i], vedaHealth, false));
            units.add(new Unit(yousifName, Side.YOUSIF,
                BOARD_SIZE - 2, columns[i], yousifHealth, false));
        }
        units.add(new Unit("Veda", Side.VEDA, 0, 3, 25, true));
        units.add(new Unit("Yousif", Side.YOUSIF, BOARD_SIZE - 1, 3, 25, true));

        cards.show(screens, "game");
        updateStatus(currentSide.displayName + "'s turn. Select a player.");
        board.repaint();
        if (!twoPlayerMode && currentSide != humanSide) {
            scheduleComputerTurn();
        }
    }

    private boolean isHumanTurn() {
        return twoPlayerMode || currentSide == humanSide;
    }

    private void handleBoardClick(int row, int col) {
        if (gameOver) {
            return;
        }
        if (!isHumanTurn()) {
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
            if (clicked != null && clicked.side == currentSide) {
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
        } else if (clicked != null && clicked.side == currentSide) {
            selectedUnit = clicked;
            inspectedUnit = clicked;
            updateStatus("Selected " + clicked.name + ". Choose a neighboring square.");
        } else if (clicked != null && selectedUnit != clementine
            && isAttackAdjacent(selectedUnit, clicked)) {
            inspectedUnit = clicked;
            int damage = basicAttackDamage(selectedUnit);
            int actualDamage = damageUnit(clicked, damage);
            String result = selectedUnit.name + " attacked " + clicked.name
                + " for " + actualDamage + " damage.";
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
        boolean diagonalMove = isDiagonalFighter(unit)
            && Math.max(rowChange, colChange) <= 2
            && (rowChange == 0 || colChange == 0 || rowChange == colChange);
        if (!insideBoard(row, col) || unitAt(row, col) != null) {
            return false;
        }
        if (!diagonalMove) {
            return rowChange + colChange == 1;
        }
        return unit != clementine && clearMovementPath(unit, row - unit.row, col - unit.col);
    }

    private boolean clearMovementPath(Unit unit, int rowChange, int colChange) {
        int steps = Math.max(Math.abs(rowChange), Math.abs(colChange));
        int stepRow = Integer.signum(rowChange);
        int stepCol = Integer.signum(colChange);
        for (int step = 1; step <= steps; step++) {
            int row = unit.row + stepRow * step;
            int col = unit.col + stepCol * step;
            if (step < steps && unitAt(row, col) != null) {
                return false;
            }
        }
        return true;
    }

    private boolean isAttackAdjacent(Unit attacker, Unit target) {
        int rowChange = Math.abs(attacker.row - target.row);
        int colChange = Math.abs(attacker.col - target.col);
        boolean diagonalAttack = isDiagonalFighter(attacker)
            && rowChange == 1 && colChange == 1;
        return rowChange + colChange == 1 || diagonalAttack;
    }

    private int basicAttackDamage(Unit unit) {
        return isDiagonalFighter(unit) ? 3 : 1;
    }

    private int computerAttackScore(Unit target, int damage) {
        int actualDamage = damageAmount(target, damage);
        int score = actualDamage * 10 + Math.max(0, 10 - target.health);
        if (target.leader) {
            score += 100;
        }
        if (target.health <= actualDamage) {
            score += target.leader ? 1000 : 100;
        }
        return score;
    }

    private boolean isDiagonalFighter(Unit unit) {
        return "Gavin D".equals(unit.name) || "An".equals(unit.name)
            || "Colin".equals(unit.name) || "Hakan".equals(unit.name);
    }

    private boolean isRangedFighter(Unit unit) {
        return "Corbett".equals(unit.name) || "Milo".equals(unit.name)
            || "Toren".equals(unit.name) || "Rowan".equals(unit.name);
    }

    private boolean isJumpFighter(Unit unit) {
        return "Aaron".equals(unit.name) || "Alejandro".equals(unit.name)
            || "Gavin A".equals(unit.name) || "Lucas".equals(unit.name);
    }

    private void beginUnitAbility() {
        if (gameOver || !isHumanTurn() || selectedUnit == null
            || selectedUnit.side != currentSide) {
            return;
        }
        String name = selectedUnit.name;
        if ("Veda".equals(name)) {
            pendingAction = "call";
            updateStatus("Choose a teammate to move next to Veda.");
        } else if ("Yousif".equals(name)) {
            if (clementine != null) {
                updateStatus("Clementine is already on the battlefield.");
                return;
            }
            if (turnNumber < clementineSummonReadyTurn) {
                updateStatus("Clementine can be summoned again in "
                    + (clementineSummonReadyTurn - turnNumber) + " turns.");
                return;
            }
            pendingAction = "clementine-place";
            updateStatus("Choose any empty tile to summon Clementine.");
        } else if (selectedUnit == clementine) {
            sacrificeClementine();
        } else if (isRangedFighter(selectedUnit)) {
            pendingAction = "arrow";
            updateStatus("Choose an enemy up to 3 tiles away, including diagonally.");
        } else if (isJumpFighter(selectedUnit)) {
            pendingAction = "jump-land";
            updateStatus("Choose an empty tile 2 squares away to jump to.");
        } else if (isDiagonalFighter(selectedUnit)) {
            pendingAction = "diagonal-move";
            updateStatus("Choose where to move (up to 2 clear tiles), or stay put.");
        } else if ("Makani".equals(name)) {
            pendingAction = "makani-strike";
            updateStatus("Choose any enemy on the board for Makani's 1-damage strike.");
        }
        updateAbilityButtons();
        board.repaint();
    }

    private void beginMakaniStrike() {
        if (gameOver || !isHumanTurn() || selectedUnit != makani
            || makani == null) {
            return;
        }
        pendingAction = "makani-strike";
        updateStatus("Choose any enemy on the board for Makani's 1-damage strike.");
        updateAbilityButtons();
        board.repaint();
    }

    private void cancelPendingAction() {
        if (pendingAction == null && !ramMode) {
            return;
        }
        if ("jump-target".equals(pendingAction) && selectedUnit != null) {
            selectedUnit.row = jumpTargetRow;
            selectedUnit.col = jumpTargetCol;
            inspectedUnit = selectedUnit;
            finishAction(selectedUnit.name + " jumped to a new tile.");
            board.repaint();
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
            if (target != null && target.side != currentSide
                && isClearArrowShot(selectedUnit, target)) {
                performDamage(selectedUnit, target, 2, "shot an arrow at");
            } else {
                updateStatus("Choose an enemy within 3 clear tiles in a straight or diagonal line.");
            }
        } else if ("jump-land".equals(pendingAction)) {
            int rowChange = row - selectedUnit.row;
            int colChange = col - selectedUnit.col;
            boolean straightJump = Math.abs(rowChange) + Math.abs(colChange) == 2
                && (rowChange == 0 || colChange == 0);
            if (insideBoard(row, col) && target == null && straightJump) {
                jumpTargetRow = row;
                jumpTargetCol = col;
                pendingAction = "jump-target";
                updateStatus("Choose an adjacent enemy to attack, or cancel to jump without attacking.");
            } else {
                updateStatus("Choose an empty tile exactly 2 squares away.");
            }
        } else if ("jump-target".equals(pendingAction)) {
            int rowChange = Math.abs(row - jumpTargetRow);
            int colChange = Math.abs(col - jumpTargetCol);
            if (target != null && target.side != currentSide
                && rowChange <= 1 && colChange <= 1 && rowChange + colChange > 0) {
                selectedUnit.row = jumpTargetRow;
                selectedUnit.col = jumpTargetCol;
                performDamage(selectedUnit, target, 3, "jumped and attacked");
            } else {
                updateStatus("Choose an adjacent enemy, or cancel to jump without attacking.");
            }
        } else if ("diagonal-move".equals(pendingAction)) {
            boolean staying = row == selectedUnit.row && col == selectedUnit.col;
            if (staying || target == null && canMoveTo(selectedUnit, row, col)) {
                jumpTargetRow = row;
                jumpTargetCol = col;
                pendingAction = "diagonal-target";
                updateStatus("Choose an enemy diagonally next to that tile.");
            } else {
                updateStatus("Choose a legal tile within 2 clear tiles, or stay put.");
            }
        } else if ("diagonal-target".equals(pendingAction)) {
            if (target != null && target.side != currentSide
                && Math.abs(row - jumpTargetRow) == 1
                && Math.abs(col - jumpTargetCol) == 1) {
                selectedUnit.row = jumpTargetRow;
                selectedUnit.col = jumpTargetCol;
                performDamage(selectedUnit, target, 3, "moved and struck diagonally at");
            } else {
                updateStatus("Choose an enemy diagonally next to your chosen tile.");
            }
        } else if ("makani-strike".equals(pendingAction)) {
            if (selectedUnit == makani && target != null && target.side != currentSide) {
                performDamage(selectedUnit, target, 1, "struck");
            } else {
                updateStatus("Choose any enemy on the board.");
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
        } else if ("clementine-place".equals(pendingAction)) {
            if (target == null && insideBoard(row, col) && clementine == null
                && turnNumber >= clementineSummonReadyTurn) {
                clementine = new Unit("Clementine", Side.YOUSIF, row, col, 10, false);
                units.add(clementine);
                clementineSummonedTurn = turnNumber;
                clementineTurnsRemaining = 3;
                clementineSummonReadyTurn = turnNumber + 5;
                inspectedUnit = clementine;
                finishAction("Yousif summoned Clementine for 3 turns.");
            } else {
                updateStatus("Choose any empty tile to summon Clementine.");
            }
        }
        board.repaint();
    }

    private boolean isClearArrowShot(Unit attacker, Unit target) {
        int rowChange = target.row - attacker.row;
        int colChange = target.col - attacker.col;
        int distance = Math.max(Math.abs(rowChange), Math.abs(colChange));
        boolean straightShot = rowChange == 0 || colChange == 0
            || Math.abs(rowChange) == Math.abs(colChange);
        if (distance < 1 || distance > 3 || !straightShot) {
            return false;
        }
        int stepRow = Integer.signum(rowChange);
        int stepCol = Integer.signum(colChange);
        for (int step = 1; step < distance; step++) {
            Unit blocker = unitAt(attacker.row + stepRow * step, attacker.col + stepCol * step);
            if (blocker != null && blocker.side != attacker.side) {
                return false;
            }
        }
        return true;
    }

    private void performDamage(Unit attacker, Unit target, int damage, String action) {
        inspectedUnit = target;
        int actualDamage = damageUnit(target, damage);
        String message = attacker.name + " " + action + " " + target.name
            + " for " + actualDamage + " damage.";
        if (target.health <= 0) {
            removeUnit(target);
            message += " " + target.name + " is out.";
        }

        finishAction(message);
    }

    private int damageUnit(Unit target, int damage) {
        int actualDamage = damageAmount(target, damage);
        target.health -= actualDamage;
        return actualDamage;
    }

    private int damageAmount(Unit target, int damage) {
        return target.leader && target.side == Side.VEDA && vedaDoubleDamageTurns > 0
            ? damage * 2 : damage;
    }

    private void summonMakani() {
        if (gameOver || !isHumanTurn() || currentSide != Side.VEDA
            || vedaTurnNumber < vedaSummonReadyTurn || makani != null) {
            return;
        }
        int[] spawn = findAdjacentEmpty(unitByName(Side.VEDA, "Veda"));
        if (spawn != null) {
            makani = new Unit("Makani", Side.VEDA, spawn[0], spawn[1], 10, false);
            units.add(makani);
            makaniSummonedTurn = vedaTurnNumber;
            makaniTurnsRemaining = 3;
            makaniChallengeUsed = false;
            vedaSummonReadyTurn = vedaTurnNumber + 5;
            finishAction("Veda summoned Makani for 3 turns.");
            return;
        }
        updateStatus("There is no space beside Veda to summon Makani.");
    }

    private void sacrificeClementine() {
        if (gameOver || !isHumanTurn() || currentSide != Side.YOUSIF
            || selectedUnit != clementine || clementine == null
            || unitByName(Side.VEDA, "Veda") == null) {
            return;
        }
        removeUnit(clementine);
        vedaDoubleDamageTurns = 2;
        vedaDoubleDamageAppliedTurn = turnNumber;
        finishAction("Clementine sacrificed herself. Veda takes double damage for 2 turns.");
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
        if (gameOver || !isHumanTurn() || currentSide != Side.YOUSIF) {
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
                int actualDamage = damageUnit(target, 5);
                if (step > 1) {
                    yousif.row = targetRow - stepRow;
                    yousif.col = targetCol - stepCol;
                }
                String message = "Yousif rammed " + target.name
                    + " for " + actualDamage + " damage.";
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
        if (gameOver || !isHumanTurn() || currentSide != Side.VEDA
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
            int actualDamage = damageUnit(yousif, 5);
            if (yousif.health <= 0) {
                removeUnit(yousif);
            }
            return "Makani challenged Yousif. He could not move 2 squares and took "
                + actualDamage + " damage.";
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
        if (!twoPlayerMode && currentSide != humanSide) {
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
        if (side == Side.YOUSIF && clementine != null
            && clementineSummonedTurn < turnNumber) {
            Unit healed = lowestHealthNeighbor(clementine);
            if (healed != null) {
                healed.health = Math.min(healed.maxHealth, healed.health + 1);
                message += " Clementine healed " + healed.name + " for 1 HP.";
            }
            clementineTurnsRemaining--;
            if (clementineTurnsRemaining <= 0) {
                removeUnit(clementine);
                message += " Clementine's 3 turns are over.";
            }
        }
        if (side == Side.YOUSIF && vedaDoubleDamageTurns > 0
            && turnNumber > vedaDoubleDamageAppliedTurn) {
            vedaDoubleDamageTurns--;
            if (vedaDoubleDamageTurns == 0) {
                message += " Veda is no longer marked.";
            }
        }
        return message;
    }

    private Unit lowestHealthNeighbor(Unit healer) {
        Unit lowest = null;
        for (Unit unit : units) {
            if (unit == healer || unit.side != healer.side || unit.health >= unit.maxHealth
                || Math.abs(unit.row - healer.row) > 1
                || Math.abs(unit.col - healer.col) > 1) {
                continue;
            }
            if (lowest == null || unit.health < lowest.health) {
                lowest = unit;
            }
        }
        return lowest;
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
        if (computerSide == Side.VEDA && makani == null
            && vedaTurnNumber >= vedaSummonReadyTurn) {
            int[] spawn = findAdjacentEmpty(unitByName(Side.VEDA, "Veda"));
            if (spawn != null) {
                makani = new Unit("Makani", Side.VEDA, spawn[0], spawn[1], 10, false);
                units.add(makani);
                makaniSummonedTurn = vedaTurnNumber;
                makaniTurnsRemaining = 3;
                makaniChallengeUsed = false;
                vedaSummonReadyTurn = vedaTurnNumber + 5;
                finishComputerAction("Veda summoned Makani for 3 turns.");
                return;
            }
        }
        if (computerSide == Side.VEDA && makani != null && !makaniChallengeUsed) {
            finishComputerAction(performChallenge());
            return;
        }
        if (makani != null && makani.side == computerSide && tryComputerMakaniStrike()) {
            return;
        }
        if (computerSide == Side.VEDA && tryComputerCall()) {
            return;
        }
        if (computerSide == Side.YOUSIF && tryComputerClementine()) {
            return;
        }
        if (computerSide == Side.YOUSIF && tryComputerRam()) {
            return;
        }
        if (computerSide == Side.YOUSIF && tryComputerSacrificeClementine()) {
            return;
        }

        if (tryComputerJump(computerSide)) {
            return;
        }

        Unit rangedAttacker = null;
        Unit rangedTarget = null;
        int bestRangedScore = Integer.MIN_VALUE;
        for (Unit computerUnit : units) {
            if (computerUnit.side != computerSide || !isRangedFighter(computerUnit)) {
                continue;
            }
            for (Unit humanUnit : units) {
                if (humanUnit.side == humanSide && isClearArrowShot(computerUnit, humanUnit)) {
                    int score = computerAttackScore(humanUnit, 2);
                    if (score > bestRangedScore) {
                        bestRangedScore = score;
                        rangedAttacker = computerUnit;
                        rangedTarget = humanUnit;
                    }
                }
            }
        }
        if (rangedTarget != null) {
            int actualDamage = damageUnit(rangedTarget, 2);
            String message = rangedAttacker.name + " shot your " + rangedTarget.name
                + " with an arrow for " + actualDamage + " damage.";
            if (rangedTarget.health <= 0) {
                removeUnit(rangedTarget);
                message += " Your " + rangedTarget.name + " is out.";
            }
            finishComputerAction(message);
            return;
        }

        Unit attacker = null;
        Unit target = null;
        int bestAttackScore = Integer.MIN_VALUE;
        for (Unit computerUnit : units) {
            if (computerUnit.side != computerSide || computerUnit == clementine) {
                continue;
            }
            for (Unit humanUnit : units) {
                if (humanUnit.side == humanSide && isAttackAdjacent(computerUnit, humanUnit)) {
                    int score = computerAttackScore(
                        humanUnit, basicAttackDamage(computerUnit));
                    if (score > bestAttackScore) {
                        bestAttackScore = score;
                        attacker = computerUnit;
                        target = humanUnit;
                    }
                }
            }
        }

        if (attacker != null) {
            int damage = basicAttackDamage(attacker);
            int actualDamage = damageUnit(target, damage);
            String message = attacker.name + " attacked your " + target.name
                + " for " + actualDamage + " damage.";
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
        int bestPositionScore = Integer.MAX_VALUE;
        for (Unit computerUnit : units) {
            if (computerUnit.side != computerSide || computerUnit == clementine) {
                continue;
            }
            boolean fastMover = isDiagonalFighter(computerUnit);
            int range = fastMover ? 2 : 1;
            for (int rowStep = -range; rowStep <= range; rowStep++) {
                for (int colStep = -range; colStep <= range; colStep++) {
                    if (rowStep == 0 && colStep == 0
                        || !fastMover && Math.abs(rowStep) + Math.abs(colStep) != 1
                        || fastMover && (Math.max(Math.abs(rowStep), Math.abs(colStep)) > 2
                            || rowStep != 0 && colStep != 0
                                && Math.abs(rowStep) != Math.abs(colStep))) {
                        continue;
                    }
                    int nextRow = computerUnit.row + rowStep;
                    int nextCol = computerUnit.col + colStep;
                    if (!insideBoard(nextRow, nextCol) || unitAt(nextRow, nextCol) != null
                        || !clearMovementPath(computerUnit, rowStep, colStep)) {
                        continue;
                    }
                    int positionScore = nearestHumanDistance(nextRow, nextCol) * 10
                        + humanThreatAt(computerUnit, nextRow, nextCol) * 8;
                    if (positionScore < bestPositionScore) {
                        bestPositionScore = positionScore;
                        mover = computerUnit;
                        moveRow = nextRow;
                        moveCol = nextCol;
                    }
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
        if (computerVedaCallUsed) {
            return false;
        }
        Unit veda = unitByName(Side.VEDA, "Veda");
        int[] destination = findAdjacentEmpty(veda);
        if (destination == null) {
            return false;
        }
        Unit furthestTeammate = null;
        int furthestDistance = 2;
        for (Unit teammate : units) {
            if (teammate.side == Side.VEDA && !teammate.leader && teammate != makani) {
                int distance = Math.abs(teammate.row - veda.row)
                    + Math.abs(teammate.col - veda.col);
                if (distance > furthestDistance) {
                    furthestDistance = distance;
                    furthestTeammate = teammate;
                }
            }
        }
        if (furthestTeammate == null) {
            return false;
        }
        furthestTeammate.row = destination[0];
        furthestTeammate.col = destination[1];
        computerVedaCallUsed = true;
        finishComputerAction("Veda called " + furthestTeammate.name + " to his side.");
        return true;
    }

    private boolean tryComputerClementine() {
        if (clementine != null || turnNumber < clementineSummonReadyTurn) {
            return false;
        }
        int[] bestPlacement = null;
        int lowestHealth = Integer.MAX_VALUE;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                if (unitAt(row, col) != null) {
                    continue;
                }
                Unit lowest = lowestHealthNeighbor(
                    new Unit("Clementine", Side.YOUSIF, row, col, 10, false));
                if (lowest != null && lowest.health < lowestHealth) {
                    lowestHealth = lowest.health;
                    bestPlacement = new int[]{row, col};
                }
            }
        }
        if (bestPlacement == null) {
            return false;
        }
        clementine = new Unit("Clementine", Side.YOUSIF,
            bestPlacement[0], bestPlacement[1], 10, false);
        units.add(clementine);
        clementineSummonedTurn = turnNumber;
        clementineTurnsRemaining = 3;
        clementineSummonReadyTurn = turnNumber + 5;
        finishComputerAction("Yousif summoned Clementine near an injured teammate.");
        return true;
    }

    private boolean tryComputerSacrificeClementine() {
        Unit veda = unitByName(Side.VEDA, "Veda");
        if (clementine == null || veda == null || veda.health > 12) {
            return false;
        }
        for (Unit attacker : units) {
            if (attacker.side != Side.YOUSIF || attacker == clementine) {
                continue;
            }
            int rowDistance = Math.abs(attacker.row - veda.row);
            int colDistance = Math.abs(attacker.col - veda.col);
            if (isAttackAdjacent(attacker, veda)
                || isRangedFighter(attacker) && isClearArrowShot(attacker, veda)
                || rowDistance + colDistance <= 3) {
                removeUnit(clementine);
                vedaDoubleDamageTurns = 2;
                vedaDoubleDamageAppliedTurn = turnNumber;
                finishComputerAction(
                    "Clementine sacrificed herself. Veda takes double damage for 2 turns.");
                return true;
            }
        }
        return false;
    }

    private boolean tryComputerMakaniStrike() {
        Unit bestTarget = null;
        int bestScore = Integer.MIN_VALUE;
        for (Unit target : units) {
            if (target.side != makani.side) {
                int score = computerAttackScore(target, 1);
                if (score > bestScore) {
                    bestScore = score;
                    bestTarget = target;
                }
            }
        }
        if (bestTarget == null) {
            return false;
        }
        int actualDamage = damageUnit(bestTarget, 1);
        String message = "Makani struck " + bestTarget.name + " for "
            + actualDamage + " damage.";
        if (bestTarget.health <= 0) {
            removeUnit(bestTarget);
            message += " " + bestTarget.name + " is out.";
        }
        finishComputerAction(message);
        return true;
    }

    private boolean tryComputerJump(Side computerSide) {
        Unit bestJumper = null;
        Unit bestTarget = null;
        int bestLandingRow = -1;
        int bestLandingCol = -1;
        int bestScore = Integer.MIN_VALUE;
        for (Unit jumper : units) {
            if (jumper.side != computerSide || !isJumpFighter(jumper)) {
                continue;
            }
            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] direction : directions) {
                int landingRow = jumper.row + direction[0] * 2;
                int landingCol = jumper.col + direction[1] * 2;
                if (!insideBoard(landingRow, landingCol)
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
                    int score = computerAttackScore(target, 3)
                        - humanThreatAt(jumper, landingRow, landingCol) * 2;
                    if (score > bestScore) {
                        bestScore = score;
                        bestJumper = jumper;
                        bestTarget = target;
                        bestLandingRow = landingRow;
                        bestLandingCol = landingCol;
                    }
                }
            }
        }
        if (bestJumper == null) {
            return false;
        }
        bestJumper.row = bestLandingRow;
        bestJumper.col = bestLandingCol;
        int actualDamage = damageUnit(bestTarget, 3);
        String message = bestJumper.name + " jumped and attacked your "
            + bestTarget.name + " for " + actualDamage + " damage.";
        if (bestTarget.health <= 0) {
            removeUnit(bestTarget);
            message += " Your " + bestTarget.name + " is out.";
        }
        finishComputerAction(message);
        return true;
    }

    private boolean tryComputerRam() {
        Unit yousif = unitByName(Side.YOUSIF, "Yousif");
        if (yousif == null) {
            return false;
        }
        Unit bestTarget = null;
        int bestDistance = 0;
        int bestScore = Integer.MIN_VALUE;
        for (Unit target : units) {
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
            int score = computerAttackScore(target, 5);
            if (score > bestScore) {
                bestScore = score;
                bestTarget = target;
                bestDistance = distance;
            }
        }
        if (bestTarget == null) {
            return false;
        }
        int stepRow = Integer.signum(bestTarget.row - yousif.row);
        int stepCol = Integer.signum(bestTarget.col - yousif.col);
        int actualDamage = damageUnit(bestTarget, 5);
        if (bestDistance > 1) {
            yousif.row = bestTarget.row - stepRow;
            yousif.col = bestTarget.col - stepCol;
        }
        String message = "Yousif rammed your " + bestTarget.name + " for "
            + actualDamage + " damage.";
        if (bestTarget.health <= 0) {
            removeUnit(bestTarget);
            message += " Your " + bestTarget.name + " is out.";
        }
        finishComputerAction(message);
        return true;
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
        if (unit == clementine) {
            clementine = null;
        }
    }

    private void finishComputerAction(String message) {
        Side winner = remainingWinner();
        if (winner != null) {
            gameOver = true;
            updateStatus(message + " " + winner.displayName + " wins!");
        } else {
            message = finishSideTurn(currentSide, message);
            boolean completedYousifTurn = currentSide == Side.YOUSIF;
            currentSide = humanSide;
            if (completedYousifTurn) {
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
            if (unit.side == humanSide && unit != makani && unit != clementine) {
                nearest = Math.min(nearest, Math.abs(row - unit.row) + Math.abs(col - unit.col));
            }
        }
        return nearest;
    }

    private int humanThreatAt(Unit movingUnit, int row, int col) {
        Unit candidate = new Unit(movingUnit.name, movingUnit.side, row, col,
            movingUnit.health, movingUnit.leader);
        int threat = 0;
        for (Unit enemy : units) {
            if (enemy.side != humanSide || enemy == clementine || enemy == makani) {
                continue;
            }
            if (isAttackAdjacent(enemy, candidate)) {
                threat += damageAmount(candidate, basicAttackDamage(enemy));
            } else if (isRangedFighter(enemy) && isClearArrowShot(enemy, candidate)) {
                threat += damageAmount(candidate, 2);
            }
        }
        return threat;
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
            } else if (unit.side == Side.YOUSIF && unit != clementine) {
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
            + "Attack: " + attack
            + (inspectedUnit.leader && inspectedUnit.side == Side.VEDA
                && vedaDoubleDamageTurns > 0
                ? "<br>Marked: takes double damage for " + vedaDoubleDamageTurns
                    + " turns."
                : "")
            + "</html>");
    }

    private String attackDescription(Unit unit) {
        if (isRangedFighter(unit)) {
            return "Shoot up to 3 tiles away in a straight or diagonal line for 2 damage; enemies block the shot.";
        }
        if (isJumpFighter(unit)) {
            return "Jump over a unit and attack one nearby enemy for 3 damage.";
        }
        if (isDiagonalFighter(unit)) {
            return "Move up to 2 tiles in a straight or diagonal line; diagonal attacks deal 3 damage.";
        }
        if ("Veda".equals(unit.name)) {
            return "Call a teammate next to Veda; summon Makani once every 5 Veda turns.";
        }
        if ("Yousif".equals(unit.name)) {
            return "Ram up to 2 tiles for 5 damage; summon Clementine every 5 turns.";
        }
        if ("Clementine".equals(unit.name)) {
            return "Heals an adjacent teammate by 1 HP per turn, or sacrifice herself to make Veda take 2x damage for 2 turns.";
        }
        if ("Makani".equals(unit.name)) {
            return "Challenge Yousif once, or strike any enemy anywhere for 1 damage.";
        }
        return "Adjacent attack for 1 damage.";
    }

    private void updateTurnLabel() {
        if (humanSide == null) {
            turnLabel.setText(" ");
            return;
        }
        String actingSide = twoPlayerMode
            ? currentSide.displayName + "'s turn"
            : currentSide == humanSide ? "Your turn" : "Computer turn";
        turnLabel.setText("Turn " + turnNumber + " - " + actingSide);
        turnLabel.setForeground(currentSide.color);
        updateAbilityButtons();
    }

    private void updateAbilityButtons() {
        if (summonButton == null) {
            return;
        }
        boolean playerCanAct = !gameOver && isHumanTurn();
        boolean selectedVeda = selectedUnit != null
            && selectedUnit.side == Side.VEDA && selectedUnit.leader;
        boolean selectedYousif = selectedUnit != null
            && selectedUnit.side == Side.YOUSIF && selectedUnit.leader;
        boolean selectedMakani = selectedUnit == makani && makani != null;
        boolean selectedClementine = selectedUnit == clementine && clementine != null;
        boolean selectedPlayer = selectedUnit != null && !selectedUnit.leader
            && selectedUnit != makani && selectedUnit != clementine;

        int summonCooldown = Math.max(0, vedaSummonReadyTurn - vedaTurnNumber);
        int clementineCooldown = Math.max(0, clementineSummonReadyTurn - turnNumber);
        summonButton.setText(summonCooldown == 0 ? "Summon Makani"
            : "Summon Makani (ready in " + summonCooldown + " turns)");
        summonButton.setVisible(playerCanAct && pendingAction == null && !ramMode
            && selectedVeda && currentSide == Side.VEDA
            && makani == null);
        summonButton.setEnabled(summonCooldown == 0);
        ramButton.setVisible(playerCanAct && pendingAction == null && selectedYousif
            && currentSide == Side.YOUSIF
            && !ramMode);
        ramButton.setEnabled(true);
        challengeButton.setText(makani == null
            ? "Makani: Challenge Yousif"
            : "Challenge Yousif (" + makaniTurnsRemaining + " turns left)");
        challengeButton.setVisible(playerCanAct && pendingAction == null && !ramMode
            && selectedMakani && currentSide == Side.VEDA
            && !makaniChallengeUsed);
        challengeButton.setEnabled(true);
        makaniStrikeButton.setVisible(playerCanAct && pendingAction == null && !ramMode
            && selectedMakani && currentSide == Side.VEDA);

        unitAbilityButton.setVisible(playerCanAct && pendingAction == null && !ramMode
            && selectedUnit != null
            && selectedUnit.side == currentSide
            && (selectedPlayer || selectedVeda || selectedYousif || selectedClementine));
        if (selectedPlayer) {
            if (isRangedFighter(selectedUnit)) {
                unitAbilityButton.setText("Shoot arrow (2 damage)");
            } else if (isJumpFighter(selectedUnit)) {
                unitAbilityButton.setText("Jump 2 tiles");
            } else if (isDiagonalFighter(selectedUnit)) {
                unitAbilityButton.setText("Move then diagonal strike");
            }
        } else if (selectedVeda) {
            unitAbilityButton.setText("Call a teammate");
        } else if (selectedYousif) {
            unitAbilityButton.setText(clementine != null
                ? "Clementine on the battlefield"
                : clementineCooldown == 0
                    ? "Summon Clementine (choose a tile)"
                    : "Summon Clementine (ready in " + clementineCooldown + " turns)");
            unitAbilityButton.setEnabled(clementineCooldown == 0 && clementine == null);
        } else if (selectedClementine) {
            unitAbilityButton.setText("Sacrifice for Veda's mark");
            unitAbilityButton.setEnabled(true);
        } else {
            unitAbilityButton.setEnabled(true);
        }
        cancelActionButton.setText("jump-target".equals(pendingAction)
            ? "Jump without attack" : "Cancel action");
        cancelActionButton.setVisible(playerCanAct && (pendingAction != null || ramMode));
    }

    private Unit movementHighlightUnit() {
        if (pendingAction != null && selectedUnit != null) {
            return selectedUnit;
        }
        return inspectedUnit != null ? inspectedUnit : selectedUnit;
    }

    private boolean isMovementHighlight(Unit unit, int row, int col) {
        if (unit == null || unit == clementine || unit.row == row && unit.col == col) {
            return false;
        }
        if ("jump-land".equals(pendingAction) && unit == selectedUnit) {
            return unitAt(row, col) == null
                && Math.abs(row - unit.row) + Math.abs(col - unit.col) == 2
                && (row == unit.row || col == unit.col);
        }
        if ("clementine-place".equals(pendingAction)) {
            return unitAt(row, col) == null;
        }
        if ("diagonal-move".equals(pendingAction) && unit == selectedUnit) {
            return unitAt(row, col) == null && canMoveTo(unit, row, col);
        }
        if (("jump-target".equals(pendingAction)
                || "diagonal-target".equals(pendingAction)) && unit == selectedUnit) {
            return row == jumpTargetRow && col == jumpTargetCol;
        }
        return canMoveTo(unit, row, col);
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
            Unit highlightedUnit = movementHighlightUnit();
            for (int row = 0; row < BOARD_SIZE; row++) {
                for (int col = 0; col < BOARD_SIZE; col++) {
                    int x = offsetX + col * cell;
                    int y = offsetY + row * cell;
                    g.setColor((row + col) % 2 == 0
                        ? new Color(231, 238, 226) : new Color(205, 220, 198));
                    g.fillRect(x, y, cell, cell);
                    g.setColor(new Color(170, 182, 166));
                    g.drawRect(x, y, cell, cell);

                    if (isMovementHighlight(highlightedUnit, row, col)) {
                        g.setColor(new Color(40, 190, 130, 105));
                        g.fillRect(x + 4, y + 4, cell - 8, cell - 8);
                    }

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
                        if (unit.leader && unit.side == Side.VEDA
                            && vedaDoubleDamageTurns > 0) {
                            int targetX = x + cell - 24;
                            int targetY = y + 7;
                            g.setColor(Color.RED);
                            g.setStroke(new BasicStroke(2));
                            g.drawOval(targetX, targetY, 16, 16);
                            g.drawOval(targetX + 5, targetY + 5, 6, 6);
                            g.drawLine(targetX + 8, targetY - 2, targetX + 8, targetY + 18);
                            g.drawLine(targetX - 2, targetY + 8, targetX + 18, targetY + 8);
                        }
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
