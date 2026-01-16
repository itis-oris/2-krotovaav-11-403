package network;

import game.Crystal;
import game.GameState;
import game.Player;

import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;

public class Server {
    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new ArrayList<>();
    private GameState gameState;
    private boolean gameActive = false;
    private Map<Integer, String> playerNames = new HashMap<>();

    public static void main(String[] args) {
        try {
            Server server = new Server(8081);
            server.start();
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    public Server(int port) throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Server started on port " + port);
    }

    public void start() {
        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();

                if (clients.size() >= 2) {
                    System.out.println("Game is full.");
                    PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                    out.println("ERROR: Game is full");
                    clientSocket.close();
                    continue;
                }

                ClientHandler handler = new ClientHandler(clientSocket, this, clients.size() + 1);
                clients.add(handler);
                new Thread(handler).start();

                if (clients.size() == 2) {
                    startGame();
                }

            } catch (IOException e) {
                System.err.println("Client connection error: " + e);
            }
        }
    }

    private void startGame() {
        System.out.println("Game started");
        gameActive = true;
        gameState = new GameState();

        if (playerNames.containsKey(1)) {
            gameState.getPlayer1().setName(playerNames.get(1));
        }
        if (playerNames.containsKey(2)) {
            gameState.getPlayer2().setName(playerNames.get(2));
        }

        broadcast("GAME_STARTED");
        broadcast("PLAYER_NAME:1," + gameState.getPlayer1().getName());
        broadcast("PLAYER_NAME:2," + gameState.getPlayer2().getName());

        List<Crystal> crystals = gameState.getCrystals();
        for (int i = 0; i < crystals.size(); i++) {
            Crystal c = crystals.get(i);
            String message = "CRYSTAL:" + i + "," + c.getX() + "," + c.getY();
            broadcast(message);
        }

        List<Rectangle> obstacles = gameState.getObstacles();
        for (int i = 0; i < obstacles.size(); i++) {
            Rectangle r = obstacles.get(i);
            broadcast("OBSTACLE:" + i + "," + r.x + "," + r.y + "," + r.width + "," + r.height);
        }
    }

    private void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    public synchronized void processMove(int playerId, int x, int y) {
        if (!gameActive || gameState == null) return;

        if (gameState.checkCollision(x, y)) {
            return;
        }

        Player player = (playerId == 1) ? gameState.getPlayer1() : gameState.getPlayer2();
        player.setX(x);
        player.setY(y);

        List<Crystal> crystals = gameState.getCrystals();
        for (int i = 0; i < crystals.size(); i++) {
            Crystal crystal = crystals.get(i);
            if (!crystal.isCollected()) {
                int dx = crystal.getX() - x;
                int dy = crystal.getY() - y;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance < 15) {
                    crystal.collect();
                    player.addScore();

                    broadcast("COLLECT:" + i);
                    broadcast("SCORE:" + playerId + "," + player.getScore());

                    if (player.getScore() >= 10) {
                        gameActive = false;
                        broadcast("WIN:" + playerId + "," + player.getName());
                    }
                    break;
                }
            }
        }

        broadcast("MOVE:" + playerId + "," + x + "," + y);
    }

    public void registerPlayerName(int playerId, String name) {
        playerNames.put(playerId, name);
    }

    public void removeClient(ClientHandler client) {
        clients.remove(client);
        if (gameActive) {
            gameActive = false;
            broadcast("GAME_OVER: Player disconnected");
        }
    }

    private class ClientHandler implements Runnable {
        private Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private Server server;
        private int playerId;
        private String playerName;

        public ClientHandler(Socket socket, Server server, int playerId) throws IOException {
            this.socket = socket;
            this.server = server;
            this.playerId = playerId;
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.out = new PrintWriter(socket.getOutputStream(), true);

            out.println("CONNECTED:" + playerId);
        }

        @Override
        public void run() {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    if (message.startsWith("NAME:")) {
                        playerName = message.substring(5);
                        server.registerPlayerName(playerId, playerName);
                        broadcast("PLAYER_NAME:" + playerId + "," + playerName);
                    } else if (message.startsWith("MOVE:")) {
                        String[] parts = message.substring(5).split(",");
                        if (parts.length == 2) {
                            try {
                                int x = Integer.parseInt(parts[0]);
                                int y = Integer.parseInt(parts[1]);
                                server.processMove(playerId, x, y);
                            } catch (NumberFormatException e) {
                            }
                        }
                    }
                }

            } catch (IOException e) {
                System.err.println("Player " + playerId + " disconnected");
            } finally {
                try { socket.close(); } catch (IOException e) {}
                server.removeClient(this);
            }
        }

        public void sendMessage(String message) {
            out.println(message);
        }
    }
}