import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class MemoryMatrixGame extends JFrame {
    private final int GRID_SIZE = 3;
    private JButton[][] buttons = new JButton[GRID_SIZE][GRID_SIZE];
    private java.util.List<Point> sequence = new ArrayList<>();
    private int level = 1;
    private int index = 0;
    private JLabel statusLabel, scoreLabel;
    private int score = 0;
    private boolean playerTurn = false;

    public MemoryMatrixGame() {
        setTitle("Memory Matrix Game");
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel gridPanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE, 5, 5));
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));

        statusLabel = new JLabel("Level: 1", SwingConstants.CENTER);
        scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
        infoPanel.add(statusLabel);
        infoPanel.add(scoreLabel);

        for (int i = 0; i < GRID_SIZE; i++) {
            for (int j = 0; j < GRID_SIZE; j++) {
                JButton button = new JButton();
                button.setBackground(Color.LIGHT_GRAY);
                int finalI = i;
                int finalJ = j;
                button.addActionListener(e -> handleUserClick(finalI, finalJ));
                buttons[i][j] = button;
                gridPanel.add(button);
            }
        }

        mainPanel.add(infoPanel, BorderLayout.NORTH);
        mainPanel.add(gridPanel, BorderLayout.CENTER);
        add(mainPanel);

        startGame();
    }

    private void startGame() {
        statusLabel.setText("Level: " + level);
        scoreLabel.setText("Score: " + score);
        generateSequence();
        playSequence();
    }

    private void generateSequence() {
        Random rand = new Random();
        sequence.clear();
        for (int i = 0; i < level + 2; i++) {
            int x = rand.nextInt(GRID_SIZE);
            int y = rand.nextInt(GRID_SIZE);
            sequence.add(new Point(x, y));
        }
    }

    private void playSequence() {
        playerTurn = false;
        index = 0;

        javax.swing.Timer timer = new javax.swing.Timer(700, null);

        final int[] flashIndex = {0};

        timer.addActionListener(e -> {
            if (flashIndex[0] < sequence.size()) {
                Point p = sequence.get(flashIndex[0]);
                JButton btn = buttons[p.x][p.y];
                Color originalColor = btn.getBackground();
                btn.setBackground(Color.YELLOW);
                new javax.swing.Timer(300, ae -> {

                    btn.setBackground(originalColor);
                }).start();
                flashIndex[0]++;
            } else {
                timer.stop();
                playerTurn = true;
            }
        });
        timer.start();
    }

    private void handleUserClick(int i, int j) {
        if (!playerTurn) return;

        Point expected = sequence.get(index);
        if (expected.x == i && expected.y == j) {
            playSound("correct");
            index++;
            if (index == sequence.size()) {
                score += level * 10;
                level++;
                JOptionPane.showMessageDialog(this, "Good job! Next level!");
                startGame();
            }
        } else {
            playSound("wrong");
            JOptionPane.showMessageDialog(this, "Wrong! Game Over\nYour score: " + score);
            level = 1;
            score = 0;
            startGame();
        }
        scoreLabel.setText("Score: " + score);
    }

    private void playSound(String type) {
        // You can use javax.sound.sampled.Clip to add sound effects here
        System.out.println(type.equals("correct") ? "Ding!" : "Buzz!");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MemoryMatrixGame().setVisible(true));
    }
}
