import javax.swing.*;
import java.awt.*;
import java.util.*;

public class RockPaperScissorsFrame extends JFrame {

    private JPanel mainPanel;
    private JPanel iconPanel;
    private JPanel displayPanel;
    private JPanel statsPanel;
    private JPanel buttonPanel;

    private JLabel iconLabel;
    private ImageIcon gameIcon;

    private JTextArea resultArea;
    private JScrollPane scroller;

    private JButton rockButton;
    private JButton paperButton;
    private JButton scissorsButton;
    private JButton quitButton;

    private JTextField playerWinsField;
    private JTextField computerWinsField;
    private JTextField tieWinsField;

    private int playerWins = 0;
    private int computerWins = 0;
    private int ties = 0;

    private final Map<String, Integer> playerMoveCounts = new HashMap<>();
    private final Random random = new Random();
    private String lastPlayerMove = null;


    private final Strategy cheat = new Cheat();
    private final Strategy randomStrategy = new RandomStrategy();

    public RockPaperScissorsFrame() {
        super("Rock Paper Scissors");

        playerMoveCounts.put("R", 0);
        playerMoveCounts.put("P", 0);
        playerMoveCounts.put("S", 0);

        mainPanel = new JPanel(new BorderLayout());
        add(mainPanel);

        createIconPanel();
        createDisplayPanel();
        createStatsPanel();
        createButtonPanel();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 600);
        setVisible(true);
    }

    private void createIconPanel() {
        iconPanel = new JPanel();
        gameIcon = new ImageIcon("src/icon.png");
        iconLabel = new JLabel("Rock Paper Scissors", gameIcon, JLabel.CENTER);
        iconLabel.setVerticalTextPosition(JLabel.BOTTOM);
        iconLabel.setHorizontalTextPosition(JLabel.CENTER);
        iconPanel.add(iconLabel);
        mainPanel.add(iconPanel, BorderLayout.NORTH);
    }

    private void createDisplayPanel() {
        displayPanel = new JPanel();
        resultArea = new JTextArea(12, 40);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        resultArea.setEditable(false);
        scroller = new JScrollPane(resultArea);
        displayPanel.add(scroller);
        mainPanel.add(displayPanel, BorderLayout.CENTER);
    }

    private void createStatsPanel() {
        statsPanel = new JPanel(new GridLayout(3, 2));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Status"));

        playerWinsField = new JTextField("0", 5);
        computerWinsField = new JTextField("0", 5);
        tieWinsField = new JTextField("0", 5);

        for (JTextField field : new JTextField[]{playerWinsField, computerWinsField, tieWinsField}) {
            field.setEditable(false);
        }

        statsPanel.add(new JLabel("Player Wins:"));
        statsPanel.add(playerWinsField);
        statsPanel.add(new JLabel("Computer Wins:"));
        statsPanel.add(computerWinsField);
        statsPanel.add(new JLabel("Ties:"));
        statsPanel.add(tieWinsField);

      mainPanel.add(statsPanel, BorderLayout.SOUTH);
    }

    private void createButtonPanel() {
        buttonPanel = new JPanel(new GridLayout(1, 4));

        rockButton = new JButton(new ImageIcon ("src/rock.png"));
        paperButton = new JButton( new ImageIcon("src/paper.png"));
        scissorsButton = new JButton( new ImageIcon("src/scissors.png"));
        quitButton = new JButton("Quit");


        rockButton.setToolTipText("Rock");
        paperButton.setToolTipText("Paper");
        scissorsButton.setToolTipText("Scissors");

        rockButton.addActionListener(e -> playGame("R"));
        paperButton.addActionListener(e -> playGame("P"));
        scissorsButton.addActionListener(e -> playGame("S"));
        quitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(rockButton);
        buttonPanel.add(paperButton);
        buttonPanel.add(scissorsButton);
        buttonPanel.add(quitButton);

        mainPanel.add(buttonPanel, BorderLayout.NORTH);
    }

    private void playGame(String playerMove) {

        playerMoveCounts.put(playerMove, playerMoveCounts.get(playerMove) + 1);
        Strategy strategy = chooseStrategy();
        String computerMove = strategy.getMove(playerMove);

        String resultText = determineWinner(playerMove, computerMove);
        resultArea.append(resultText + " (Computer: " + strategy.getClass().getSimpleName() + ")\n");

        updateStats();
        lastPlayerMove = playerMove;
    }

    private Strategy chooseStrategy() {
        int prob = random.nextInt(100) + 1;

        if (prob <= 10) {
            return cheat;
        } else if (prob <= 30) {
            return new LeastUsed();
        } else if (prob <= 50) {
            return new MostUsed();
        } else if (prob <= 70) {
            return new LastUsed();
        } else {
            return randomStrategy;
        }
    }

    private String determineWinner(String player, String computer) {
        if (player.equals(computer)) {
            ties++;
            return moveString(player, computer) + " → Tie";
        }

        boolean playerWinsRound = switch (player) {
            case "R" -> computer.equals("S");
            case "P" -> computer.equals("R");
            case "S" -> computer.equals("P");
            default -> false;
        };

        if (playerWinsRound) {
            playerWins++;
            return moveString(player, computer) + " → Player Wins!";
        } else {
            computerWins++;
            return moveString(player, computer) + " → Computer Wins!";
        }
    }

    private String moveString(String player, String computer) {
        return String.format("Player: %s vs Computer: %s", toWord(player), toWord(computer));
    }

    private String toWord(String code) {
        return switch (code) {
            case "R" -> "Rock";
            case "P" -> "Paper";
            case "S" -> "Scissors";
            default -> "Unknown";
        };
    }

    private void updateStats() {
        playerWinsField.setText(String.valueOf(playerWins));
        computerWinsField.setText(String.valueOf(computerWins));
        tieWinsField.setText(String.valueOf(ties));
    }


    private class LeastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            return counterMove(Collections.min(playerMoveCounts.entrySet(), Map.Entry.comparingByValue()).getKey());
        }
    }

    private class MostUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            return counterMove(Collections.max(playerMoveCounts.entrySet(), Map.Entry.comparingByValue()).getKey());
        }
    }

    private class LastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            if (lastPlayerMove == null) return randomStrategy.getMove(playerMove);
            return counterMove(lastPlayerMove);
        }
    }

    private String counterMove(String move) {
        return switch (move) {
            case "R" -> "P";
            case "P" -> "S";
            case "S" -> "R";
            default -> "R";
        };
    }
}
