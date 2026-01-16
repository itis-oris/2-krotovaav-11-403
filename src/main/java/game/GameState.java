package game;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameState {
    private Player player1;
    private Player player2;
    private List<Crystal> crystals;
    private List<Rectangle> obstacles;
    private boolean gameActive;
    private static final int total_rystals = 21;
    private static final int field_width = 810;
    private static final int field_height = 630;
    private static final int cell_size = 30;
    private Random random = new Random();

    public GameState() {
        obstacles = createObstacleGrid();
        crystals = createCrystalsPassages();

        player1 = new Player("player1", new Color(0, 0, 255), 100, 100);
        player2 = new Player("player2", new Color(255, 0, 0), 710, 525);

        gameActive = true;
    }

    private List<Rectangle> createObstacleGrid() {
        List<Rectangle> grid = new ArrayList<>();

        for (int y = 0; y < field_height; y += cell_size * 2) {
            for (int x = 0; x < field_width; x += cell_size * 2) {
                grid.add(new Rectangle(x, y, cell_size, cell_size));
            }
        }
        return grid;
    }

    private List<Crystal> createCrystalsPassages() {
        List<Crystal> crystalList = new ArrayList<>();
        List<Point> freePositions = new ArrayList<>();

        for (int gridY = 0; gridY < field_height / cell_size; gridY++) {
            for (int gridX = 0; gridX < field_width / cell_size; gridX++) {
                int cellCenterX = gridX * cell_size + cell_size / 2;
                int cellCenterY = gridY * cell_size + cell_size / 2;
                freePositions.add(new Point(cellCenterX, cellCenterY));
            }
        }

        List<Point> positionsWithoutObstacles = new ArrayList<>();
        for (Point pos : freePositions) {
            boolean isFree = true;
            for (Rectangle obstacle : obstacles) {
                if (obstacle.contains(pos)) {
                    isFree = false;
                    break;
                }
            }
            if (isFree) {
                positionsWithoutObstacles.add(pos);
            }
        }

        for (int i = 0; i < total_rystals && positionsWithoutObstacles.size() > 0; i++) {
            int randomIndex = random.nextInt(positionsWithoutObstacles.size());
            Point pos = positionsWithoutObstacles.get(randomIndex);
            crystalList.add(new Crystal(pos.x, pos.y));
            positionsWithoutObstacles.remove(randomIndex);
        }

        return crystalList;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public List<Crystal> getCrystals() {
        return crystals;
    }

    public List<Rectangle> getObstacles() {
        return obstacles;
    }

    public boolean isGameActive() {
        return gameActive;
    }

    public void setGameActive(boolean active) {
        gameActive = active;
    }

    public boolean checkCollision(int x, int y) {
        Rectangle playerRect = new Rectangle(x - 10, y - 10, 20, 20);

        for (Rectangle obstacle : obstacles) {
            if (obstacle.intersects(playerRect)) {
                return true;
            }
        }

        return x < 15 || x > field_width - 15 || y < 15 || y > field_height - 15;
    }
}