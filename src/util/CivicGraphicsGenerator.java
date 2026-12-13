package util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;
import javax.imageio.ImageIO;

public class CivicGraphicsGenerator {

    public static void drawKarachiHero(Graphics2D g2, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Twilight sky gradient: deep night navy -> twilight slate -> warm dusk emerald horizon
        float[] fractions = {0.0f, 0.58f, 1.0f};
        Color[] skyColors = {
            new Color(11, 17, 32),
            new Color(24, 39, 66),
            new Color(20, 83, 45)
        };
        LinearGradientPaint skyPaint = new LinearGradientPaint(0, 0, 0, height, fractions, skyColors);
        g2.setPaint(skyPaint);
        g2.fillRect(0, 0, width, height);

        // Warm amber-gold twilight horizon glow behind Merewether Tower & Saddar
        int glowCenterX = (int) (width * 0.50);
        int glowCenterY = (int) (height * 0.72);
        int glowRadius = Math.max(width / 2, 360);
        RadialGradientPaint horizonGlow = new RadialGradientPaint(
            glowCenterX, glowCenterY, glowRadius,
            new float[]{0.0f, 0.45f, 1.0f},
            new Color[]{
                new Color(245, 158, 11, 80),
                new Color(34, 197, 94, 45),
                new Color(15, 23, 42, 0)
            }
        );
        g2.setPaint(horizonGlow);
        g2.fillRect(0, 0, width, height);

        // Subtle twilight stars in upper sky (deterministic seed to avoid flicker)
        Random rng = new Random(2026L);
        for (int i = 0; i < 38; i++) {
            int sx = rng.nextInt(Math.max(width, 1));
            int sy = rng.nextInt(Math.max((int) (height * 0.48), 1));
            int size = (i % 4 == 0) ? 2 : 1;
            int alpha = 80 + rng.nextInt(110);
            g2.setColor(new Color(248, 250, 252, alpha));
            g2.fillOval(sx, sy, size, size);
        }

        // Flying birds silhouetted across twilight sky
        drawFlyingBird(g2, (int) (width * 0.14), (int) (height * 0.22), 14);
        drawFlyingBird(g2, (int) (width * 0.17), (int) (height * 0.19), 11);
        drawFlyingBird(g2, (int) (width * 0.20), (int) (height * 0.25), 10);
        drawFlyingBird(g2, (int) (width * 0.76), (int) (height * 0.17), 15);
        drawFlyingBird(g2, (int) (width * 0.80), (int) (height * 0.21), 12);
        drawFlyingBird(g2, (int) (width * 0.84), (int) (height * 0.18), 10);
        drawFlyingBird(g2, (int) (width * 0.87), (int) (height * 0.24), 9);

        // Distant hazy skyline layer
        g2.setColor(new Color(15, 23, 42, 165));
        int horizonY = height - 45;
        int[] farX = {
            0, (int) (width * 0.06), (int) (width * 0.11), (int) (width * 0.17),
            (int) (width * 0.24), (int) (width * 0.30), (int) (width * 0.37),
            (int) (width * 0.44), (int) (width * 0.54), (int) (width * 0.62),
            (int) (width * 0.70), (int) (width * 0.78), (int) (width * 0.86),
            (int) (width * 0.93), width, width, 0
        };
        int[] farY = {
            horizonY - 55, horizonY - 125, horizonY - 95, horizonY - 165,
            horizonY - 120, horizonY - 185, horizonY - 140,
            horizonY - 205, horizonY - 170, horizonY - 210,
            horizonY - 145, horizonY - 190, horizonY - 135,
            horizonY - 155, horizonY - 95, height, height
        };
        g2.fillPolygon(farX, farY, farX.length);

        // Foreground Saddar colonial & modern Karachi buildings with warm golden windows
        int[][] buildings = {
            {0, (int) (width * 0.08), 105},
            {(int) (width * 0.07), (int) (width * 0.09), 145},
            {(int) (width * 0.15), (int) (width * 0.10), 115},
            {(int) (width * 0.24), (int) (width * 0.08), 165},
            {(int) (width * 0.31), (int) (width * 0.10), 125},
            {(int) (width * 0.59), (int) (width * 0.10), 130},
            {(int) (width * 0.68), (int) (width * 0.09), 175},
            {(int) (width * 0.76), (int) (width * 0.09), 120},
            {(int) (width * 0.84), (int) (width * 0.09), 155},
            {(int) (width * 0.92), (int) (width * 0.09), 110}
        };

        for (int bIdx = 0; bIdx < buildings.length; bIdx++) {
            int bx = buildings[bIdx][0];
            int bw = Math.max(buildings[bIdx][1], 55);
            int bh = buildings[bIdx][2];
            int by = height - bh;

            g2.setColor(new Color(9, 14, 26));
            g2.fillRect(bx, by, bw, bh);

            // Saddar colonial parapet / dome accent on alternating buildings
            if (bIdx % 2 == 1) {
                g2.fillArc(bx + bw / 4, by - 18, bw / 2, 36, 0, 180);
            } else {
                g2.fillRect(bx + 6, by - 8, bw - 12, 8);
            }

            // Warm golden lit windows
            for (int wy = by + 16; wy < height - 28; wy += 20) {
                for (int wx = bx + 10; wx < bx + bw - 14; wx += 16) {
                    if (rng.nextInt(10) < 6) {
                        int warmAlpha = 110 + rng.nextInt(95);
                        g2.setColor(rng.nextBoolean()
                            ? new Color(251, 191, 36, warmAlpha)
                            : new Color(245, 158, 11, warmAlpha));
                        g2.fillRoundRect(wx, wy, 7, 10, 2, 2);
                    }
                }
            }
        }

        // Iconic Merewether Clock Tower silhouette in the center
        int towerW = 68;
        int towerX = (width - towerW) / 2;
        int baseH = 195;
        int baseY = height - baseH;

        g2.setColor(new Color(8, 13, 24));
        // Stepped base & Saddar plinth
        g2.fillRect(towerX - 24, height - 95, towerW + 48, 95);
        g2.fillRect(towerX - 10, height - 135, towerW + 20, 40);
        // Main clock tower shaft
        g2.fillRect(towerX, baseY, towerW, baseH);
        // Upper belfry & octagonal cupola
        g2.fillRect(towerX - 6, baseY - 12, towerW + 12, 12);
        int[] spireX = {towerX - 4, width / 2, towerX + towerW + 4};
        int[] spireY = {baseY - 12, baseY - 72, baseY - 12};
        g2.fillPolygon(spireX, spireY, 3);
        g2.fillRect(width / 2 - 2, baseY - 88, 4, 18);

        // Warm glowing Merewether clock face
        int clockSize = 28;
        int clockX = width / 2 - clockSize / 2;
        int clockY = baseY + 26;
        g2.setColor(new Color(251, 191, 36, 75));
        g2.fillOval(clockX - 5, clockY - 5, clockSize + 10, clockSize + 10);
        g2.setColor(new Color(253, 224, 71, 230));
        g2.fillOval(clockX, clockY, clockSize, clockSize);
        g2.setColor(new Color(15, 23, 42));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(clockX, clockY, clockSize, clockSize);
        g2.drawLine(width / 2, clockY + clockSize / 2, width / 2, clockY + 6);
        g2.drawLine(width / 2, clockY + clockSize / 2, width / 2 + 7, clockY + clockSize / 2 + 2);

        // Warm arched windows on the Merewether Tower
        g2.setColor(new Color(251, 191, 36, 175));
        g2.fillRoundRect(towerX + 14, baseY + 72, 12, 22, 6, 6);
        g2.fillRoundRect(towerX + towerW - 26, baseY + 72, 12, 22, 6, 6);
        g2.fillRoundRect(width / 2 - 8, height - 80, 16, 30, 8, 8);

        // Subtle scrim for crisp white/emerald headline contrast
        GradientPaint scrim = new GradientPaint(
            0, 0, new Color(11, 17, 32, 120),
            0, height, new Color(11, 17, 32, 175)
        );
        g2.setPaint(scrim);
        g2.fillRect(0, 0, width, height);
    }

    private static void drawFlyingBird(Graphics2D g2, int x, int y, int span) {
        g2.setColor(new Color(226, 232, 240, 165));
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D bird = new Path2D.Double();
        bird.moveTo(x - span, y + 2);
        bird.quadTo(x - span / 2.0, y - 5, x, y);
        bird.quadTo(x + span / 2.0, y - 5, x + span, y + 2);
        g2.draw(bird);
    }

    public static BufferedImage generateKarachiSkylineHero(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        drawKarachiHero(g2, width, height);
        g2.dispose();
        return img;
    }

    public static BufferedImage generateBuiltinIllustration(String type, int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        boolean isAfter = type != null && type.contains("AFTER");
        Color bgColor = isAfter ? new Color(220, 252, 231) : new Color(254, 242, 242);
        g2.setColor(bgColor);
        g2.fillRect(0, 0, width, height);

        g2.setColor(isAfter ? new Color(34, 197, 94) : new Color(239, 68, 68));
        g2.setStroke(new BasicStroke(3));
        g2.drawRect(2, 2, width - 4, height - 4);

        if (type != null && type.contains("MANHOLE")) {
            drawManholeIllustration(g2, width, height, isAfter);
        } else if (type != null && type.contains("GARBAGE")) {
            drawGarbageIllustration(g2, width, height, isAfter);
        } else if (type != null && type.contains("POTHOLE")) {
            drawPotholeIllustration(g2, width, height, isAfter);
        } else if (type != null && type.contains("ELECTRIC")) {
            drawElectricIllustration(g2, width, height);
        } else if (type != null && type.contains("WATER")) {
            drawWaterIllustration(g2, width, height, isAfter);
        } else {
            drawGenericCivicIllustration(g2, width, height, isAfter);
        }

        g2.setColor(new Color(17, 24, 39, 210));
        g2.fillRect(0, height - 34, width, 34);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        String label = isAfter ? "VERIFIED RESOLVED (AFTER PROOF)" : "CIVIC HAZARD (BEFORE PHOTO)";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, (width - fm.stringWidth(label)) / 2, height - 12);

        g2.dispose();
        return img;
    }

    private static void drawManholeIllustration(Graphics2D g2, int w, int h, boolean solved) {
        g2.setColor(new Color(51, 65, 85));
        g2.fillRect(0, h / 3, w, h * 2 / 3);
        if (!solved) {
            g2.setColor(Color.BLACK);
            g2.fillOval(w / 2 - 70, h / 2 - 20, 140, 80);
            g2.setColor(new Color(220, 38, 38));
            g2.setStroke(new BasicStroke(5));
            g2.drawOval(w / 2 - 70, h / 2 - 20, 140, 80);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.setColor(Color.WHITE);
            g2.drawString("OPEN SEWER HAZARD", w / 2 - 78, h / 2 + 25);
        } else {
            g2.setColor(new Color(148, 163, 184));
            g2.fillOval(w / 2 - 70, h / 2 - 20, 140, 80);
            g2.setColor(new Color(22, 163, 74));
            g2.setStroke(new BasicStroke(4));
            g2.drawOval(w / 2 - 70, h / 2 - 20, 140, 80);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.setColor(Color.WHITE);
            g2.drawString("SEALED & SECURE", w / 2 - 60, h / 2 + 25);
        }
    }

    private static void drawGarbageIllustration(Graphics2D g2, int w, int h, boolean solved) {
        if (!solved) {
            g2.setColor(new Color(100, 116, 139));
            g2.fillRoundRect(w / 2 - 120, h / 2, 240, 90, 20, 20);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.setColor(Color.WHITE);
            g2.drawString("Uncollected Garbage Pile", w / 2 - 85, h / 2 + 50);
        } else {
            g2.setColor(new Color(22, 163, 74));
            g2.setFont(new Font("SansSerif", Font.BOLD, 15));
            g2.drawString("Cleared & Disinfected", w / 2 - 80, h / 2);
        }
    }

    private static void drawPotholeIllustration(Graphics2D g2, int w, int h, boolean solved) {
        g2.setColor(new Color(71, 85, 105));
        g2.fillRect(0, 0, w, h);
        if (!solved) {
            g2.setColor(Color.BLACK);
            g2.fillOval(w / 2 - 90, h / 2 - 30, 180, 90);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.setColor(Color.WHITE);
            g2.drawString("Damaged Road Pothole", w / 2 - 75, h / 2 + 20);
        } else {
            g2.setColor(new Color(22, 163, 74));
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.setColor(Color.WHITE);
            g2.drawString("Carpeted Road Surface", w / 2 - 75, h / 2 + 20);
        }
    }

    private static void drawElectricIllustration(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(17, 24, 39));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(239, 68, 68));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("Exposed Live Wire", w / 2 - 70, h / 2);
    }

    private static void drawWaterIllustration(Graphics2D g2, int w, int h, boolean solved) {
        g2.setColor(new Color(37, 99, 235));
        g2.fillRect(0, 0, w, h);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        g2.drawString(solved ? "Pipeline Restored" : "Water Pipe Leakage", w / 2 - 70, h / 2);
    }

    private static void drawGenericCivicIllustration(Graphics2D g2, int w, int h, boolean solved) {
        g2.setColor(solved ? new Color(187, 247, 208) : new Color(254, 202, 202));
        g2.fillRect(40, 40, w - 80, h - 80);
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("FixKarachi Asset", w / 2 - 50, h / 2);
    }

    public static ImageIcon loadAndScaleImage(String path, int width, int height) {
        try {
            BufferedImage img;
            if (path != null && path.startsWith("BUILTIN:")) {
                img = generateBuiltinIllustration(path, width, height);
            } else if (path != null && new File(path).exists()) {
                BufferedImage original = ImageIO.read(new File(path));
                Image scaled = original.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                BufferedImage bscaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = bscaled.createGraphics();
                g2.drawImage(scaled, 0, 0, null);
                g2.dispose();
                img = bscaled;
            } else {
                img = generateBuiltinIllustration("DEFAULT", width, height);
            }
            return new ImageIcon(img);
        } catch (Exception e) {
            BufferedImage fallback = generateBuiltinIllustration("DEFAULT", width, height);
            return new ImageIcon(fallback);
        }
    }
}
