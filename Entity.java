import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.net.URL;
import javax.imageio.ImageIO;

/** Base class for everything on the map. Draws a colored rectangle, or an image if one was loaded. */
public abstract class Entity {
    protected double x, y;                 // top-left corner
    protected int width, height;
    private BufferedImage sprite;          // optional; null means "draw a rectangle"

    protected Entity(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /** Called once per frame. Each subclass behaves differently (polymorphism). */
    public abstract void update();

    /** Fallback color when there is no sprite. */
    protected abstract Color getColor();

    public void draw(Graphics g) {
        if (sprite != null) {
            g.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g.setColor(getColor());
            g.fillRect((int) x, (int) y, width, height);
        }
    }

    /** Loads a PNG from the resources folder, e.g. "/images/jeepney.png". Missing file = stay a rectangle. */
    protected void loadSprite(String path) {
        try {
            URL url = getClass().getResource(path);
            if (url != null) sprite = ImageIO.read(url);
        } catch (Exception e) {
            sprite = null;
        }
    }

    public Rectangle getBounds() { return new Rectangle((int) x, (int) y, width, height); }
    public double getX() { return x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
