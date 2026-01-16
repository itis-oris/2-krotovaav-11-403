package ui;

import game.GameState;
import game.GameStats;
import javax.swing.*;
import java.awt.*;
import java.io.PrintWriter;

public class GameWindow extends JFrame {
    private GamePanel gamePanel;
    private GameStats stats;

    public GameWindow() {
        this.stats = new GameStats();

        setTitle("Crystal Collector");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 750);
        setLocationRelativeTo(null);
    }

    public void setupNetworkedGame(int playerId, String myName, String opponentName,
                                   PrintWriter networkOut) {
        GameState gameState = new GameState();

        String player1Name = (playerId == 1) ? myName : opponentName;
        String player2Name = (playerId == 2) ? myName : opponentName;

        gameState.getPlayer1().setName(player1Name);
        gameState.getPlayer2().setName(player2Name);

        gamePanel = new GamePanel(gameState, player1Name, player2Name, stats,
                playerId, networkOut);
        add(gamePanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton statsBtn = new JButton("Top 10");
        statsBtn.addActionListener(e -> stats.showTop10());
        buttonPanel.add(statsBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        setTitle("Crystal Collector - Player " + playerId + ": " + myName);
        gamePanel.startGame();

        revalidate();
        repaint();
        gamePanel.setFocusable(true);
        gamePanel.requestFocusInWindow();
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }
}