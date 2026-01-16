package ui;

import game.Crystal;
import game.GameState;
import game.Player;
import game.GameStats;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.PrintWriter;

public class GamePanel extends JPanel {
    private GameState gameState;
    private Timer gameTimer;
    private boolean gameActive = false;
    private String player1Name;
    private String player2Name;
    private GameStats stats;

    private int myPlayerId = 0;
    private PrintWriter networkOut = null;

    public GamePanel(GameState gameState, String player1Name, String player2Name,
                     GameStats stats, int myPlayerId, PrintWriter networkOut)  {
        this.gameState = gameState;
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        this.stats = stats;
        this.myPlayerId = myPlayerId;
        this.networkOut = networkOut;

        setBackground(Color.WHITE);

        gameState.getPlayer1().setName(player1Name);
        gameState.getPlayer2().setName(player2Name);

        gameTimer = new Timer(16, e -> {
            if (gameActive) {
                repaint();
            }
        });

        setupKeyListeners();
    }

    public void updatePlayerPosition(int playerId, int x, int y) {
        if (gameState != null) {
            Player player = (playerId == 1) ? gameState.getPlayer1() : gameState.getPlayer2();
            player.setX(x);
            player.setY(y);
        }
    }

    public void collectCrystal(int crystalIndex) {
        if (gameState != null && crystalIndex >= 0 && crystalIndex < gameState.getCrystals().size()) {
            gameState.getCrystals().get(crystalIndex).collect();
        }
    }

    private void setupKeyListeners() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!gameActive) {
                    return;
                }

                int key = e.getKeyCode();
                Player playerToMove = null;
                int dx = 0, dy = 0;

                if (myPlayerId == 1) {
                    if (key == KeyEvent.VK_W) { playerToMove = gameState.getPlayer1(); dy = -5; }
                    else if (key == KeyEvent.VK_S) { playerToMove = gameState.getPlayer1(); dy = 5; }
                    else if (key == KeyEvent.VK_A) { playerToMove = gameState.getPlayer1(); dx = -5; }
                    else if (key == KeyEvent.VK_D) { playerToMove = gameState.getPlayer1(); dx = 5; }
                } else if (myPlayerId == 2) {
                    if (key == KeyEvent.VK_UP) { playerToMove = gameState.getPlayer2(); dy = -5; }
                    else if (key == KeyEvent.VK_DOWN) { playerToMove = gameState.getPlayer2(); dy = 5; }
                    else if (key == KeyEvent.VK_LEFT) { playerToMove = gameState.getPlayer2(); dx = -5; }
                    else if (key == KeyEvent.VK_RIGHT) { playerToMove = gameState.getPlayer2(); dx = 5; }
                }

                if (playerToMove != null) {
                    movePlayer(playerToMove, dx, dy);
                }
            }
        });

        setFocusable(true);
        requestFocusInWindow();
    }

    public void startGame() {
        gameActive = true;
        gameTimer.start();
        gameState.setGameActive(true);

        setFocusable(true);
        requestFocusInWindow();
        repaint();
    }

    private void movePlayer(Player player, int dx, int dy) {
        if (!gameActive) return;
        if (!gameState.isGameActive()) return;

        int newX = player.getX() + dx;
        int newY = player.getY() + dy;

        if (!gameState.checkCollision(newX, newY)) {
            networkOut.println("MOVE:" + newX + "," + newY);
            player.setX(newX);
            player.setY(newY);
            repaint();
        }
    }

    public void updateScore(int playerId, int score) {
        if (gameState != null) {
            Player player = (playerId == 1) ? gameState.getPlayer1() : gameState.getPlayer2();
            player.setScore(score);

            if (score >= 10) {
                gameState.setGameActive(false);
                gameActive = false;
                gameTimer.stop();

                stats.addWin(player.getName());
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(Color.GRAY);
        for (Rectangle obstacle : gameState.getObstacles()) {
            g2d.fillRect(obstacle.x, obstacle.y, obstacle.width, obstacle.height);
        }

        for (Crystal crystal : gameState.getCrystals()) {
            if (!crystal.isCollected()) {
                drawCrystal(g2d, crystal.getX(), crystal.getY(), crystal.getColor());
            }
        }

        g2d.setColor(gameState.getPlayer1().getColor());
        g2d.fillOval(
                gameState.getPlayer1().getX() - 10,
                gameState.getPlayer1().getY() - 10,
                20, 20
        );

        g2d.setColor(gameState.getPlayer2().getColor());
        g2d.fillOval(
                gameState.getPlayer2().getX() - 10,
                gameState.getPlayer2().getY() - 10,
                20, 20
        );

        drawUI(g2d);

        if (!gameActive) {
            g2d.setColor(new Color(0, 0, 0, 100));
            g2d.fillRect(0, 0, getWidth(), getHeight());

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            String message = "Waiting for game to start...";
            int textWidth = g2d.getFontMetrics().stringWidth(message);
            g2d.drawString(message, (getWidth() - textWidth) / 2, getHeight() / 2);
        }
    }

    private void drawCrystal(Graphics2D g2d, int x, int y, Color color) {
        int size = 16;
        int[] xPoints = {x, x + size/2, x, x - size/2};
        int[] yPoints = {y - size/2, y, y + size/2, y};
        g2d.setColor(color);
        g2d.fillPolygon(xPoints, yPoints, 4);
        g2d.setColor(Color.BLACK);
        g2d.drawPolygon(xPoints, yPoints, 4);
    }

    private void drawUI(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));

        String score = gameState.getPlayer1().getScore() + " : " + gameState.getPlayer2().getScore();
        int textWidth = g2d.getFontMetrics().stringWidth(score);
        g2d.drawString(score, (getWidth() - textWidth) / 2, 25);

        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        String p1Name = gameState.getPlayer1().getName() + (myPlayerId == 1 ? " (Вы)" : "");
        String p2Name = gameState.getPlayer2().getName() + (myPlayerId == 2 ? " (Вы)" : "");

        g2d.drawString(p1Name + " (WASD): " + gameState.getPlayer1().getScore() + "/10",
                20, getHeight() - 30);
        g2d.drawString(p2Name + " (Стрелки): " + gameState.getPlayer2().getScore() + "/10",
                getWidth() - 200, getHeight() - 30);
    }

    public void updateFromServer(java.util.List<game.Crystal> serverCrystals,
                                 java.util.List<Rectangle> serverObstacles) {
        gameState.getCrystals().clear();
        gameState.getObstacles().clear();

        if (serverCrystals != null) {
            gameState.getCrystals().addAll(serverCrystals);
        }

        if (serverObstacles != null) {
            gameState.getObstacles().addAll(serverObstacles);
        }

        repaint();
    }
}