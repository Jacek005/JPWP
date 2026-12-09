import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class Player {
    public static final int SIZE = 5;
    public static final int START_X = 44;
    public static final int START_Y = 582;

    private int x;
    private int y;
    private int speed = 2;
    private int lives = 3;

    public Player() {
        resetPosition();
    }

    public void resetPosition() {
        this.x = START_X;
        this.y = START_Y;
    }

    public void resetAll() {
        resetPosition();
        this.lives = 3;
    }

    public void loseLife() {
        if (lives > 0) {
            lives--;
        }
    }

    public void move(int dx, int dy, BufferedImage map) {
        if (map == null) return;

        // Sprawdzamy ruch w poziomie (X) osobno
        int nextX = x + dx * speed;
        if (!collidesWithWall(map, nextX, y)) {
            x = nextX;
        }

        // Sprawdzamy ruch w pionie (Y) osobno (pozwala ślizgać się wzdłuż ścian)
        int nextY = y + dy * speed;
        if (!collidesWithWall(map, x, nextY)) {
            y = nextY;
        }
    }

    private boolean collidesWithWall(BufferedImage map, int targetX, int targetY) {
        int mapSize = map.getWidth();
        if (targetX < 0 || targetY < 0 || targetX + SIZE > mapSize || targetY + SIZE > mapSize) {
            return true;
        }

        for (int px = targetX; px < targetX + SIZE; px++) {
            for (int py = targetY; py < targetY + SIZE; py++) {
                if (isWallColor(map.getRGB(px, py))) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isTouchingTrap(BufferedImage map) {
        if (map == null) return false;

        for (int px = x; px < x + SIZE; px++) {
            for (int py = y; py < y + SIZE; py++) {
                if (isTrapColor(map.getRGB(px, py))) {
                    return true;
                }
            }
        }
        return false;
    }

    // Czarny / bardzo ciemny piksel = ściana
    private boolean isWallColor(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return r < 80 && g < 80 && b < 80;
    }

    // Wyraźnie czerwony piksel = pułapka
    private boolean isTrapColor(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return r > 180 && g < 80 && b < 80;
    }

    public void draw(Graphics g, int mapOffsetX, int mapOffsetY) {
        int drawX = mapOffsetX + x;
        int drawY = mapOffsetY + y;

        g.setColor(new Color(46, 204, 113));
        g.fillRect(drawX, drawY, SIZE, SIZE);

        g.setColor(new Color(20, 90, 50));
        g.drawRect(drawX, drawY, SIZE, SIZE);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getLives() { return lives; }
}