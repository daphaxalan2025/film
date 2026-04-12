package style;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class CircularImagePanel extends JPanel {

    private BufferedImage image;
    private String imagePath;
    private Color borderColor = Color.LIGHT_GRAY;
    private int borderThickness = 0;

    public CircularImagePanel(String imagePath) {
        setOpaque(false);
        this.imagePath = imagePath;
        loadImage();
    }

    public CircularImagePanel(BufferedImage img) {
        setOpaque(false);
        this.image = img;
    }

    public void setImage(String imagePath) {
        this.imagePath = imagePath;
        loadImage();
    }

    public void setImage(BufferedImage img) {
        this.image = img;
        repaint();
    }

    private void loadImage() {
        try {
            if (imagePath == null) return;

            if (imagePath.startsWith("/")) {
                image = ImageIO.read(getClass().getResource(imagePath));
            } else {
                image = ImageIO.read(new File(imagePath));
            }

        } catch (Exception e) {
            System.out.println("Could not load image: " + imagePath);
            image = null;
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g.create();

        // 🔥 smooth rendering
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int size = Math.min(getWidth(), getHeight());

        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        // 🔥 perfect circle clip
        Shape circle = new Ellipse2D.Double(x, y, size, size);
        g2d.setClip(circle);

        if (image != null) {
            // 🔥 scale image to FULL panel every repaint
            g2d.drawImage(image, x, y, size, size, null);
        } else {
            // fallback
            g2d.setColor(Color.GRAY);
            g2d.fill(circle);
        }

        // 🔥 border (draw AFTER clip reset)
        g2d.setClip(null);
        if (borderThickness > 0) {
            g2d.setColor(borderColor);
            g2d.setStroke(new BasicStroke(borderThickness));
            g2d.drawOval(x, y, size, size);
        }

        g2d.dispose();
    }

    public void setBorder(Color color, int thickness) {
        this.borderColor = color;
        this.borderThickness = thickness;
        repaint();
    }
}