package game;

import java.awt.Color;

public class Player {
    private String name;
    private Color color;
    private int x, y;
    private int score;
    private byte id;

    public Player(String name, Color color, int x, int y) {
        this.name = name;
        this.color = color;
        this.x = x;
        this.y = y;
        this.score = 0;
    }

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getScore() { return score; }
    public void addScore() {
        score++;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public Color getColor() { return color; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}