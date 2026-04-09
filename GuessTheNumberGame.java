import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class GuessTheNumberGame extends JFrame {
    private static final int MIN_NUMBER = 1;
    private static final int MAX_NUMBER = 100;

    private final Random random = new Random();

    private final JSpinner roundsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
    private final JSpinner attemptsSpinner = new JSpinner(new SpinnerNumberModel(7, 1, 20, 1));
    private final JButton startButton = new JButton("Start Game");
    private final JTextField guessField = new JTextField(8);
    private final JButton guessButton = new JButton("Guess");

    private final JLabel roundLabel = new JLabel("Round: -", SwingConstants.CENTER);
    private final JLabel attemptsLabel = new JLabel("Attempts left: -", SwingConstants.CENTER);
    private final JLabel scoreLabel = new JLabel("Score: 0", SwingConstants.CENTER);
    private final JLabel messageLabel =
            new JLabel("Select rounds/attempts, then start the game.", SwingConstants.CENTER);

    private int totalRounds;
    private int maxAttempts;
    private int currentRound;
    private int attemptsUsed;
    private int targetNumber;
    private int totalScore;
    private int roundsWon;
    private boolean gameActive;

    public GuessTheNumberGame() {
        setTitle("Guess The Number");
        setSize(520, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        buildUi();
        registerActions();
        setGuessControlsEnabled(false);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GuessTheNumberGame game = new GuessTheNumberGame();
            game.setVisible(true);
        });
    }

    private void buildUi() {
        setLayout(new BorderLayout(12, 12));

        JLabel title = new JLabel("Guess a number between " + MIN_NUMBER + " and " + MAX_NUMBER, SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(4, 1, 8, 8));
        centerPanel.add(roundLabel);
        centerPanel.add(attemptsLabel);
        centerPanel.add(scoreLabel);
        centerPanel.add(messageLabel);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 8, 8));

        JPanel setupPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        setupPanel.add(new JLabel("Rounds:"));
        setupPanel.add(roundsSpinner);
        setupPanel.add(new JLabel("Attempts/Round:"));
        setupPanel.add(attemptsSpinner);
        setupPanel.add(startButton);
        bottomPanel.add(setupPanel);

        JPanel guessPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        guessPanel.add(new JLabel("Your guess:"));
        guessPanel.add(guessField);
        guessPanel.add(guessButton);
        bottomPanel.add(guessPanel);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void registerActions() {
        startButton.addActionListener(e -> startNewGame());
        guessButton.addActionListener(e -> processGuess());
        guessField.addActionListener(e -> processGuess());
    }

    private void startNewGame() {
        totalRounds = (int) roundsSpinner.getValue();
        maxAttempts = (int) attemptsSpinner.getValue();

        currentRound = 0;
        totalScore = 0;
        roundsWon = 0;
        gameActive = true;

        scoreLabel.setText("Score: 0");
        setGuessControlsEnabled(true);
        startNextRound();
    }

    private void startNextRound() {
        currentRound++;

        if (currentRound > totalRounds) {
            finishGame();
            return;
        }

        targetNumber = random.nextInt(MAX_NUMBER - MIN_NUMBER + 1) + MIN_NUMBER;
        attemptsUsed = 0;

        roundLabel.setText("Round: " + currentRound + " / " + totalRounds);
        attemptsLabel.setText("Attempts left: " + maxAttempts);
        messageLabel.setText("Make your guess.");

        guessField.setText("");
        guessField.requestFocusInWindow();
    }

    private void processGuess() {
        if (!gameActive) {
            return;
        }

        String text = guessField.getText().trim();
        int guess;

        try {
            guess = Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            messageLabel.setText("Enter a valid integer.");
            guessField.requestFocusInWindow();
            return;
        }

        if (guess < MIN_NUMBER || guess > MAX_NUMBER) {
            messageLabel.setText("Enter a number between " + MIN_NUMBER + " and " + MAX_NUMBER + ".");
            guessField.requestFocusInWindow();
            return;
        }

        attemptsUsed++;
        int attemptsLeft = maxAttempts - attemptsUsed;
        attemptsLabel.setText("Attempts left: " + attemptsLeft);

        if (guess == targetNumber) {
            int points = calculatePoints(maxAttempts, attemptsUsed);
            totalScore += points;
            roundsWon++;

            scoreLabel.setText("Score: " + totalScore);
            messageLabel.setText("Correct! +" + points + " points.");
            JOptionPane.showMessageDialog(this,
                    "Correct!\nYou guessed in " + attemptsUsed + " attempt(s).\nPoints earned: " + points,
                    "Round " + currentRound + " Won",
                    JOptionPane.INFORMATION_MESSAGE);
            startNextRound();
            return;
        }

        if (attemptsLeft == 0) {
            messageLabel.setText("Out of attempts. Number was " + targetNumber + ".");
            JOptionPane.showMessageDialog(this,
                    "No attempts left.\nThe number was: " + targetNumber,
                    "Round " + currentRound + " Lost",
                    JOptionPane.WARNING_MESSAGE);
            startNextRound();
            return;
        }

        if (guess < targetNumber) {
            messageLabel.setText("Too low. Try a higher number.");
        } else {
            messageLabel.setText("Too high. Try a lower number.");
        }

        guessField.requestFocusInWindow();
        guessField.selectAll();
    }

    private void finishGame() {
        gameActive = false;
        setGuessControlsEnabled(false);

        roundLabel.setText("Round: Completed");
        attemptsLabel.setText("Attempts left: -");
        messageLabel.setText("Game finished. Click Start Game to play again.");

        JOptionPane.showMessageDialog(this,
                "Game Over!\nRounds played: " + totalRounds
                        + "\nRounds won: " + roundsWon
                        + "\nFinal score: " + totalScore,
                "Final Result",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void setGuessControlsEnabled(boolean enabled) {
        guessField.setEnabled(enabled);
        guessButton.setEnabled(enabled);
    }

    private int calculatePoints(int maxAttemptsPerRound, int usedAttempt) {
        return (maxAttemptsPerRound - usedAttempt + 1) * 10;
    }
}
