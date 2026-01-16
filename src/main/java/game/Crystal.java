package game;

import java.awt.*;
import java.util.Random;

public class Crystal {
    private int x, y;
    private Color color;
    private boolean collected;
    private static final Random random = new Random();

    public Crystal(int x, int y) {
        this.x = x;
        this.y = y;
        this.collected = false;
        this.color = new Color(139, 0, 255);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Color getColor() {
        return color;
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        collected = true;
    }
}