package network;

import game.Crystal;
import ui.GameWindow;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;

public class Client {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private GameWindow gameWindow;
    private String playerName;
    private int playerId = -1;
    private String opponentName = "Opponent";

    private Map<Integer, game.Crystal> pendingCrystals = new HashMap<>();
    private java.util.List<Rectangle> pendingObstacles = new ArrayList<>();
    private boolean gameStarted = false;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JTextField addressField = new JTextField("localhost", 20);
            JTextField portField = new JTextField("8081", 10);
            JTextField nameField = new JTextField("", 20);

            JPanel panel = new JPanel(new GridLayout(3, 2));
            panel.add(new JLabel("Адрес сервера:"));
            panel.add(addressField);
            panel.add(new JLabel("Порт:"));
            panel.add(portField);
            panel.add(new JLabel("Ваше имя:"));
            panel.add(nameField);

            int result = JOptionPane.showConfirmDialog(null, panel,
                    "Connect to server", JOptionPane.OK_CANCEL_OPTION);

            if (result == JOptionPane.OK_OPTION) {
                String address = addressField.getText();
                int port = Integer.parseInt(portField.getText());
                String name = nameField.getText();

                new Client(address, port, name);
            }
        });
    }

    public Client(String address, int port, String name) {
        this.playerName = name;

        try {
            socket = new Socket(address, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println("Имя:" + name);

            new Thread(new ServerListener()).start();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Connection error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class ServerListener implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    if (message.startsWith("CONNECTED:")) {
                        String playerIdStr = message.substring("CONNECTED:".length()).trim();
                        playerId = Integer.parseInt(playerIdStr);

                        SwingUtilities.invokeLater(() -> {
                            JOptionPane.showMessageDialog(null,
                                    "Вы подключились как игрок " + playerId + "\nОжидаем другого игрока...",
                                    "Connected", JOptionPane.INFORMATION_MESSAGE);
                        });

                    } else if (message.startsWith("PLAYER_NAME:")) {
                        String[] parts = message.substring(12).split(",");
                        if (parts.length == 2) {
                            int pid = Integer.parseInt(parts[0].trim());
                            String name = parts[1].trim();
                            if (pid != playerId) {
                                opponentName = name;
                            }
                        }

                    } else if (message.equals("GAME_STARTED")) {
                        gameStarted = true;
                        SwingUtilities.invokeLater(() -> {
                            startGameWindow();
                        });

                    } else if (message.startsWith("CRYSTAL:")) {
                        String[] parts = message.substring(8).split(",");
                        if (parts.length >= 3) {
                            try {
                                String idStr = parts[0].trim();
                                int id = Integer.parseInt(idStr);
                                int x = Integer.parseInt(parts[1].trim());
                                int y = Integer.parseInt(parts[2].trim());

                                game.Crystal crystal = new game.Crystal(x, y);
                                pendingCrystals.put(id, crystal);
                            } catch (NumberFormatException e) {
                            }
                        }

                    } else if (message.startsWith("OBSTACLE:")) {
                        String[] parts = message.substring(9).split(",");
                        if (parts.length == 5) {
                            try {
                                int x = Integer.parseInt(parts[1].trim());
                                int y = Integer.parseInt(parts[2].trim());
                                int width = Integer.parseInt(parts[3].trim());
                                int height = Integer.parseInt(parts[4].trim());
                                Rectangle obstacle = new Rectangle(x, y, width, height);
                                pendingObstacles.add(obstacle);
                            } catch (NumberFormatException e) {
                            }
                        }
                    } else if (gameWindow != null && gameWindow.getGamePanel() != null) {
                        processGameMessage(message);
                    }
                }
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    if (gameWindow != null) {
                        JOptionPane.showMessageDialog(gameWindow,
                                "Connection lost to server",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
            }
        }
    }

    private void processGameMessage(String message) {
        if (message.startsWith("MOVE:")) {
            String[] parts = message.substring(5).split(",");
            if (parts.length == 3) {
                int movedPlayerId = Integer.parseInt(parts[0].trim());
                int x = Integer.parseInt(parts[1].trim());
                int y = Integer.parseInt(parts[2].trim());

                if (movedPlayerId != playerId) {
                    gameWindow.getGamePanel().updatePlayerPosition(movedPlayerId, x, y);
                }
            }

        } else if (message.startsWith("COLLECT:")) {
            int crystalIndex = Integer.parseInt(message.substring(8).trim());
            gameWindow.getGamePanel().collectCrystal(crystalIndex);

        } else if (message.startsWith("SCORE:")) {
            String[] parts = message.substring(6).split(",");
            if (parts.length == 2) {
                int scoredPlayerId = Integer.parseInt(parts[0].trim());
                int score = Integer.parseInt(parts[1].trim());
                gameWindow.getGamePanel().updateScore(scoredPlayerId, score);
            }

        } else if (message.startsWith("WIN:")) {
            String[] parts = message.substring(4).split(",");
            if (parts.length == 2) {
                int winnerId = Integer.parseInt(parts[0].trim());
                String winnerName = parts[1].trim();
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(gameWindow,
                            winnerName + " победил!",
                            "Game Over", JOptionPane.INFORMATION_MESSAGE);
                });
            }
        }
    }

    private void startGameWindow() {
        SwingUtilities.invokeLater(() -> {
            gameWindow = new GameWindow();
            gameWindow.setupNetworkedGame(playerId, playerName, opponentName, out);
            gameWindow.setVisible(true);

            if (gameWindow.getGamePanel() != null) {
                transferServerDataToGamePanel();
            }
        });
    }

    private void transferServerDataToGamePanel() {
        List<Crystal> crystalList = new ArrayList<>();
        for (int i = 0; i < pendingCrystals.size(); i++) {
            if (pendingCrystals.containsKey(i)) {
                crystalList.add(pendingCrystals.get(i));
            }
        }

        gameWindow.getGamePanel().updateFromServer(
                crystalList,
                pendingObstacles
        );

        gameWindow.getGamePanel().startGame();
    }
}