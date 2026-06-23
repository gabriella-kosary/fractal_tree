import java.awt.*;

public class DrawInformation {
    private final int x1;
    private final int y1;
    private final int x2;
    private final int y2;
    private final Color color;

    public DrawInformation(int x1, int y1, int x2, int y2, Color color) {
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.color = color;
    }

    public int x1Get() {
        return x1;
    }

    public int y1Get() {
        return y1;
    }

    public int x2Get() {
        return x2;
    }

    public int y2Get() {
        return y2;
    }

    public Color colorGet() {
        return color;
    }
}