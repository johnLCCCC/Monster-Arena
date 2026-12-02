package ui;

import java.awt.*;
import javax.swing.*;
import model.Guardian;

/**
 * Custom panel that renders the battle arena with guardian sprites.
 * Separated from BattlePanel to keep rendering logic isolated.
 */
public class ArenaPanel extends JPanel {

    private Image fireImg;
    private Image waterImg;
    private Image earthImg;
    private Image airImg;
    private Image arenaImg;

    private Guardian player;
    private Guardian enemy;

    public ArenaPanel() {
        setOpaque(false);
    }

    // Call this when images are loaded (from SwingWorker)
    public void setImages(Image fireImg, Image waterImg, Image earthImg, Image airImg, Image arenaImg) {
        this.fireImg = fireImg;
        this.waterImg = waterImg;
        this.earthImg = earthImg;
        this.airImg = airImg;
        this.arenaImg = arenaImg;
        repaint();
    }

    // Call this when a new battle starts
    public void setGuardians(Guardian player, Guardian enemy) {
        this.player = player;
        this.enemy = enemy;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Draw background
        if (arenaImg != null) {
            g2.drawImage(arenaImg, 0, 0, w, h, null);
        } else {
            // No image found: use the gradient and ground instead
            g2.setPaint(new GradientPaint(0, 0, new Color(70, 50, 110), 0, h, new Color(30, 25, 60)));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(90, 75, 60));
            g2.fillRect(0, h - 50, w, 50);
        }

        if (player == null || enemy == null) {
            return;
        }
        drawGuardian(g2, player, w / 5, h - 50);
        drawGuardian(g2, enemy, w * 3 / 5, h - 50);
    }

    // Draw a guardian using its sprite image or fallback colored box
    private void drawGuardian(Graphics2D g2, Guardian guardian, int x, int groundY) {
        int size = 120;
        int y = groundY - size;

        // Get the right sprite image for this guardian
        Image sprite = getSpriteForGuardian(guardian);

        if (sprite != null) {
            // Draw the sprite image
            // Dead guardians turn faded by drawing a semi-transparent gray overlay
            g2.drawImage(sprite, x, y, size, size, null);
            if (!guardian.isAlive()) {
                g2.setColor(new Color(128, 128, 128, 128)); // semi-transparent gray
                g2.fillRect(x, y, size, size);
            }
        } else {
            // No image found: draw the colored box instead
            g2.setColor(guardian.isAlive() ? guardian.getColor() : Color.GRAY);
            g2.fillRoundRect(x, y, size, size, 30, 30);
            g2.setColor(Color.WHITE);
            g2.drawRoundRect(x, y, size, size, 30, 30);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString(guardian.getName(), x + 8, y + size / 2);
        }

        // Defending marker
        if (guardian.isDefending()) {
            g2.setColor(new Color(255, 255, 255, 200));
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString("[DEFENDING]", x + 8, y - 8);
        }
    }

    // Returns the right sprite image for a guardian
    private Image getSpriteForGuardian(Guardian guardian) {
        String className = guardian.getClass().getSimpleName();
        if (className.equals("FireGuardian")) {
            return fireImg;
        } else if (className.equals("WaterGuardian")) {
            return waterImg;
        } else if (className.equals("EarthGuardian")) {
            return earthImg;
        } else if (className.equals("AirGuardian")) {
            return airImg;
        }
        return null;
    }
}