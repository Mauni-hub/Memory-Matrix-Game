import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;


public class DynamicMemoryMatrixGame extends JFrame {
    private int currentSize = 3;
    private int level = 0;
    private int score = 0;
    private int lives;
    private final int INITIAL_LIVES = 3;
    private final int TIME_LIMIT_SECONDS = 15;
    private List<Integer> activeCells = new ArrayList<>();
    private List<Integer> userSelections = new ArrayList<>();
    private boolean isInputPhase = false;
    private final int PATTERN_SHOW_DELAY = 1200;
    private Timer inputTimer;


    private JLabel levelLabel;
    private JLabel scoreLabel;
    private JLabel livesLabel;
    private JLabel timerLabel;
    private JPanel gridPanel;
    private JButton[] gridButtons;
    private JButton startButton;
    private JLabel messageLabel;
    private ButtonGroup sizeGroup;

    public DynamicMemoryMatrixGame() {
        setTitle("Memory Matrix Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        initializeUI();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        setResizable(false);
    }
    private void initializeUI() {
        JPanel topPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        levelLabel = new JLabel("Level: 0", SwingConstants.CENTER);
        levelLabel.setFont(new Font("Inter", Font.BOLD, 16));

        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Inter", Font.BOLD, 16));

        livesLabel = new JLabel("Lives: " + INITIAL_LIVES, SwingConstants.CENTER); // NEW
        livesLabel.setFont(new Font("Inter", Font.BOLD, 16));

        timerLabel = new JLabel("Time: --", SwingConstants.CENTER); // NEW
        timerLabel.setFont(new Font("Inter", Font.BOLD, 16));

        topPanel.add(levelLabel);
        topPanel.add(scoreLabel);
        topPanel.add(livesLabel); // NEW
        topPanel.add(timerLabel); // NEW
        add(topPanel, BorderLayout.NORTH);

        gridPanel = new JPanel();
        gridPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        add(gridPanel, BorderLayout.CENTER);


        JPanel controlPanel = new JPanel(new BorderLayout(0, 10));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));


        JPanel sizePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        sizePanel.add(new JLabel("Matrix Size:"));
        sizeGroup = new ButtonGroup();

        int[] sizes = {3, 4, 5, 6};
        for (int size : sizes) {
            JRadioButton sizeButton = new JRadioButton(size + "x" + size);
            sizeButton.setActionCommand(String.valueOf(size));
            sizeButton.setSelected(size == currentSize);
            sizeButton.addActionListener(e -> setGridSize(size));
            sizeGroup.add(sizeButton);
            sizePanel.add(sizeButton);
        }
        controlPanel.add(sizePanel, BorderLayout.NORTH);


        JPanel actionPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        messageLabel = new JLabel("Select size and press Start.", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Inter", Font.PLAIN, 14));

        startButton = new JButton("Start Game");
        startButton.setFont(new Font("Inter", Font.BOLD, 16));
        startButton.setBackground(new Color(60, 179, 113));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.addActionListener(e -> startGame());

        actionPanel.add(messageLabel);
        actionPanel.add(startButton);
        controlPanel.add(actionPanel, BorderLayout.CENTER);

        add(controlPanel, BorderLayout.SOUTH);

        setupGrid(currentSize);
    }

    private void setGridSize(int newSize) {
        if (newSize != currentSize) {
            currentSize = newSize;
            resetGame();
            setupGrid(currentSize);
            this.pack();
        }
    }

    private void resetGame() {
        level = 0;
        score = 0;
        lives = INITIAL_LIVES;
        isInputPhase = false;
        if (inputTimer != null) inputTimer.stop();
        updateDisplay();
        messageLabel.setText("Press Start Game to begin.");
        startButton.setText("Start Game");
        startButton.setEnabled(true);
        clearCellHighlights();
    }

    private void setupGrid(int size) {
        gridPanel.removeAll();
        int totalCells = size * size;
        gridButtons = new JButton[totalCells];


        int cellSize = (size == 3) ? 130 : (size == 4) ? 95 : (size == 5) ? 75 : 65;

        gridPanel.setLayout(new GridLayout(size, size, 5, 5));

        for (int i = 0; i < totalCells; i++) {
            JButton cell = new JButton();
            cell.setPreferredSize(new Dimension(cellSize, cellSize));
            cell.setBackground(new Color(204, 204, 204)); // Light Gray
            cell.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            cell.setOpaque(true);
            cell.setEnabled(false);

            final int index = i;
            cell.addActionListener(e -> handleCellClick(index));

            gridButtons[i] = cell;
            gridPanel.add(cell);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void startGame() {
        level = 0;
        score = 0;
        lives = INITIAL_LIVES;
        nextLevel();
    }

    private void nextLevel() {
        level++;
        isInputPhase = false;
        userSelections.clear();
        clearCellHighlights();
        updateDisplay();
        timerLabel.setText("Time: --");
        startButton.setEnabled(false);


        int cellsToHighlight = Math.max(3, level + (currentSize - 3) * 2);

        messageLabel.setText(String.format("Level %d: Watch the %d cells!", level, cellsToHighlight));

        generatePattern(cellsToHighlight);
    }

    private void generatePattern(int count) {
        int totalCells = currentSize * currentSize;
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < totalCells; i++) {
            indices.add(i);
        }
        Collections.shuffle(indices, new Random());
        activeCells = indices.subList(0, count);

        Timer patternTimer = new Timer(0, null);
        final int[] step = {0};
        final boolean[] isLit = {false};
        final int INTER_FLASH_PAUSE = 100;

        ActionListener patternAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (step[0] >= activeCells.size()) {
                    // Pattern finished
                    patternTimer.stop();
                    clearCellHighlights();
                    startInputPhase(count);
                    return;
                }

                int currentIndex = activeCells.get(step[0]);

                if (!isLit[0]) {
                    gridButtons[currentIndex].setBackground(Color.RED);
                    patternTimer.setDelay(PATTERN_SHOW_DELAY);
                    isLit[0] = true;
                } else {
                    gridButtons[currentIndex].setBackground(new Color(204, 204, 204));
                    step[0]++;


                    patternTimer.setDelay(INTER_FLASH_PAUSE);
                    isLit[0] = false;
                }
            }
        };

        patternTimer.addActionListener(patternAction);
        patternTimer.setRepeats(true);
        patternTimer.setDelay(500);
        patternTimer.start();
    }

    private void startInputPhase(int count) {
        isInputPhase = true;
        messageLabel.setText(String.format("Now, select the %d cells you saw (Time: %d sec).", count, TIME_LIMIT_SECONDS));
        startButton.setText("Check Selection");
        startButton.setEnabled(true);
        startButton.removeActionListener(startButton.getActionListeners()[0]); // Remove old listener
        startButton.addActionListener(e -> checkInput());


        final int[] remainingTime = {TIME_LIMIT_SECONDS};
        timerLabel.setText("Time: " + remainingTime[0]);

        inputTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                remainingTime[0]--;
                timerLabel.setText("Time: " + remainingTime[0]);

                if (remainingTime[0] <= 0) {
                    ((Timer)e.getSource()).stop();
                    timeUp(); // New method for time over
                }
            }
        });
        inputTimer.setInitialDelay(1000);
        inputTimer.start();

        for (JButton button : gridButtons) {
            button.setEnabled(true);
        }
    }
    private void timeUp() {
        messageLabel.setText("Time's Up! You failed to recall the pattern. (-1 Life)");
        isInputPhase = false;
        checkFailure(false);
    }

    private void handleCellClick(int index) {
        if (!isInputPhase) return;

        JButton cell = gridButtons[index];

        if (userSelections.contains(index)) {
            userSelections.remove(Integer.valueOf(index));
            cell.setBackground(new Color(204, 204, 204)); // Light Gray
        } else if (userSelections.size() < activeCells.size()) {
            userSelections.add(index);
            cell.setBackground(new Color(65, 105, 225));
        }
    }

    private void checkInput() {
        if (!isInputPhase) return;
        isInputPhase = false;
        startButton.setEnabled(false);
        if (inputTimer != null) inputTimer.stop();

        boolean isWin = userSelections.size() == activeCells.size() &&
                userSelections.containsAll(activeCells);

        if (isWin) {
            score += 10;
            messageLabel.setText("Correct! Advancing to the next level.");
            highlightResult(true);


            Timer timer = new Timer(1500, e -> {
                ((Timer)e.getSource()).stop();
                nextLevel();
            });
            timer.setRepeats(false);
            timer.start();

        } else {
            messageLabel.setText("Incorrect! (-1 Life) Advancing to next level.");
            checkFailure(true);
        }
    }

    private void checkFailure(boolean showResult) {
        if (inputTimer != null) inputTimer.stop();

        if (showResult) {

            highlightResult(false);
        }

        lives--;
        updateDisplay();

        if (lives <= 0) {
            Timer gameOverTimer = new Timer(2000, e -> {
                ((Timer)e.getSource()).stop();
                gameOver();
            });
            gameOverTimer.setRepeats(false);
            gameOverTimer.start();
        } else {
            Timer nextLevelTimer = new Timer(2000, e -> {
                ((Timer)e.getSource()).stop();
                nextLevel();
            });
            nextLevelTimer.setRepeats(false);
            nextLevelTimer.start();
        }
    }


    private void highlightResult(boolean isWin) {
        for (int i = 0; i < gridButtons.length; i++) {
            JButton cell = gridButtons[i];
            cell.setEnabled(false);

            boolean wasActive = activeCells.contains(i);
            boolean wasSelected = userSelections.contains(i);

            if (wasActive) {
                cell.setBackground(new Color(34, 139, 34));
            } else if (wasSelected && !wasActive) {
                cell.setBackground(new Color(255, 69, 0));
            } else {
                cell.setBackground(new Color(204, 204, 204));
            }
        }
    }

    private void clearCellHighlights() {
        for (JButton button : gridButtons) {
            button.setBackground(new Color(204, 204, 204));
            button.setEnabled(false);
        }
    }

    private void gameOver() {
        startButton.setText("Play Again");
        startButton.setBackground(new Color(60, 179, 113));
        startButton.setEnabled(true);
        startButton.removeActionListener(startButton.getActionListeners()[0]);
        startButton.addActionListener(e -> resetGame());

        JOptionPane.showMessageDialog(this,
                "Game Over! You ran out of lives.\nYour Final Score is: " + score,
                "Memory Matrix Game",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateDisplay() {
        levelLabel.setText("Level: " + level);
        scoreLabel.setText("Score: " + score);
        livesLabel.setText("Lives: " + lives);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DynamicMemoryMatrixGame::new);
    }
}
