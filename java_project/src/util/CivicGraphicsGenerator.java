package util;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class CivicGraphicsGenerator {

    public static BufferedImage generateKarachiSkylineHero(int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Deep Charcoal-Black to Dark Emerald-Slate gradient
        GradientPaint skyGradient = new GradientPaint(
            0, 0, new Color(17, 24, 39),
            0, height, new Color(6, 40, 28)
        );
        g2.setPaint(skyGradient);
        g2.fillRect(0, 0, width, height);

        // Subtle emerald atmospheric moon / beacon glow
        g2.setColor(new Color(22, 163, 74, 42));
        g2.fillOval(width - 230, 35, 170, 170);
        g2.setColor(new Color(34, 197, 94, 75));
        g2.fillOval(width - 185, 80, 80, 80);

        // Karachi skyline silhouettes (Merewether Tower & urban skyline)
        g2.setColor(new Color(10, 15, 24));
        int[] bx = {0, 60, 90, 150, 190, 260, 310, 380, 430, 510, 560, 650, 710, 800, 860, 950, 1000, width, width, 0};
        int base = height - 60;
        int[] by = {base, base - 110, base - 80, base - 165, base - 125, base - 205, base - 145, base - 235, base - 175, base - 260, base - 195, base - 155, base - 225, base - 175, base - 245, base - 185, base - 135, base - 95, height, height};
        g2.fillPolygon(bx, by, bx.length);

        // Merewether Tower central silhouette
        int cx = width / 2 - 40;
        g2.fillRect(cx, height - 290, 80, 230);
        int[] tx = {cx - 10, cx + 40, cx + 90};
        int[] ty = {height - 290, height - 350, height - 290};
        g2.fillPolygon(tx, ty, 3);

        // Emerald green illuminated tower clock face
        g2.setColor(new Color(34, 197, 94, 210));
        g2.fillOval(cx + 25, height - 255, 30, 30);
        g2.setColor(new Color(220, 252, 231));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(cx + 25, height - 255, 30, 30);

        // Crisp subtle emerald horizon line
        g2.setColor(new Color(22, 163, 74, 110));
        g2.fillRect(0, height - 4, width, 4);

        // Foreground contrast overlay
        GradientPaint overlay = new GradientPaint(
            0, height / 2, new Color(17, 24, 39, 95),
            0, height, new Color(17, 24, 39, 225)
        );
        g2.setPaint(overlay);
        g2.fillRect(0, 0, width, height);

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

        g2.setColor(isAfter ? new Color(22, 163, 74) : new Color(220, 38, 38));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRect(1, 1, width - 3, height - 3);

        if (type != null && type.contains("MANHOLE")) {
            drawManholeIllustration(g2, width, height, isAfter);
        } else if (type != null && type.contains("GARBAGE")) {
            drawGarbageIllustration(g2, width, height, isAfter);
        } else if (type != null && type.contains("POTHOLE")) {
            drawPotholeIllustration(g2, width, height, isAfter);
        } else if (type != null && type.contains("ELECTRIC")) {
            drawElectricIllustration(g2, width, height, isAfter);
        } else if (type != null && type.contains("WATER")) {
            drawWaterIllustration(g2, width, height, isAfter);
        } else {
            drawGenericCivicIllustration(g2, width, height, isAfter);
        }

        // Clean charcoal bottom caption banner
        int bannerH = Math.max(22, Math.min(32, height / 5));
        g2.setColor(new Color(17, 24, 39, 215));
        g2.fillRect(0, height - bannerH, width, bannerH);
        g2.setColor(isAfter ? new Color(134, 239, 172) : new Color(252, 165, 165));
        g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, Math.min(12, width / 20))));
        String label = isAfter ? "VERIFIED AFTER PROOF" : "REPORTED BEFORE EVIDENCE";
        FontMetrics fm = g2.getFontMetrics();
        int strWidth = fm.stringWidth(label);
        g2.drawString(label, Math.max(6, (width - strWidth) / 2), height - (bannerH / 2 - fm.getAscent() / 2));

        g2.dispose();
        return img;
    }

    private static void drawManholeIllustration(Graphics2D g2, int w, int h, boolean solved) {
        g2.setColor(new Color(55, 65, 81));
        g2.fillRect(0, h / 3, w, h * 2 / 3);

        int ovalW = Math.max(60, w / 2);
        int ovalH = Math.max(34, h / 3);
        int ox = (w - ovalW) / 2;
        int oy = h / 2 - ovalH / 3;

        if (!solved) {
            g2.setColor(new Color(17, 24, 39));
            g2.fillOval(ox, oy, ovalW, ovalH);
            g2.setColor(new Color(220, 38, 38));
            g2.setStroke(new BasicStroke(4f));
            g2.drawOval(ox, oy, ovalW, ovalH);

            g2.setColor(new Color(220, 38, 38));
            g2.fillRoundRect(w / 2 - 58, Math.max(10, oy - 26), 116, 20, 6, 6);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString("OPEN MANHOLE", w / 2 - 42, Math.max(24, oy - 12));
        } else {
            g2.setColor(new Color(148, 163, 184));
            g2.fillOval(ox, oy, ovalW, ovalH);
            g2.setColor(new Color(22, 163, 74));
            g2.setStroke(new BasicStroke(3.5f));
            g2.drawOval(ox, oy, ovalW, ovalH);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.setColor(new Color(17, 24, 39));
            g2.drawString("COVER SEALED", w / 2 - 42, oy + ovalH / 2 + 4);
        }
    }

    private static void drawGarbageIllustration(Graphics2D g2, int w, int h, boolean solved) {
        if (!solved) {
            g2.setColor(new Color(75, 85, 99));
            g2.fillRoundRect(w / 2 - w / 3, h / 2 - 5, (w * 2) / 3, h / 3, 20, 20);
            g2.setColor(new Color(220, 38, 38));
            g2.fillOval(w / 2 - 36, h / 2, 26, 26);
            g2.setColor(new Color(234, 88, 12));
            g2.fillOval(w / 2 + 6, h / 2 + 4, 30, 30);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(new Color(17, 24, 39));
            g2.drawString("Uncollected Garbage", Math.max(12, w / 2 - 64), Math.max(24, h / 3));
        } else {
            g2.setColor(new Color(22, 163, 74));
            g2.fillOval(w / 2 - 22, h / 2 - 10, 44, 44);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(3.5f));
            g2.drawLine(w / 2 - 9, h / 2 + 12, w / 2 - 2, h / 2 + 19);
            g2.drawLine(w / 2 - 2, h / 2 + 19, w / 2 + 11, h / 2 + 5);
            g2.setColor(new Color(21, 128, 61));
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("Cleared & Sanitized", Math.max(12, w / 2 - 60), Math.max(24, h / 3));
        }
    }

    private static void drawPotholeIllustration(Graphics2D g2, int w, int h, boolean solved) {
        g2.setColor(new Color(55, 65, 81));
        g2.fillRect(0, 0, w, h);
        if (!solved) {
            g2.setColor(new Color(17, 24, 39));
            g2.fillOval(w / 2 - w / 3, h / 2 - 22, (w * 2) / 3, Math.max(36, h / 3));
            g2.setColor(new Color(220, 38, 38));
            g2.setStroke(new BasicStroke(3f));
            g2.drawOval(w / 2 - w / 3, h / 2 - 22, (w * 2) / 3, Math.max(36, h / 3));
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(Color.WHITE);
            g2.drawString("Road Crater / Pothole", Math.max(12, w / 2 - 65), h / 2 + 4);
        } else {
            g2.setColor(new Color(203, 213, 225));
            g2.fillRoundRect(w / 2 - w / 3, h / 2 - 18, (w * 2) / 3, 36, 10, 10);
            g2.setColor(new Color(22, 163, 74));
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.drawString("Repaved & Smooth", Math.max(12, w / 2 - 58), h / 2 + 5);
        }
    }

    private static void drawElectricIllustration(Graphics2D g2, int w, int h, boolean solved) {
        g2.setColor(new Color(17, 24, 39));
        g2.fillRect(0, 0, w, h);
        if (!solved) {
            g2.setColor(new Color(220, 38, 38));
            g2.setStroke(new BasicStroke(3.5f));
            g2.drawLine(w / 2 - 30, h / 4, w / 2 + 30, h / 2 + 12);
            g2.drawLine(w / 2 + 30, h / 4, w / 2 - 30, h / 2 + 12);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(new Color(254, 202, 202));
            g2.drawString("Live Wire Hazard", Math.max(12, w / 2 - 52), h / 2 + 36);
        } else {
            g2.setColor(new Color(34, 197, 94));
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString("Wiring Insulated & Fixed", Math.max(12, w / 2 - 74), h / 2);
        }
    }

    private static void drawWaterIllustration(Graphics2D g2, int w, int h, boolean solved) {
        g2.setColor(solved ? new Color(220, 252, 231) : new Color(186, 230, 253));
        g2.fillRect(0, 0, w, h);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.setColor(solved ? new Color(21, 128, 61) : new Color(17, 24, 39));
        String msg = solved ? "Pipeline Restored" : "Burst Water Pipeline";
        g2.drawString(msg, Math.max(12, w / 2 - 60), h / 2);
    }

    private static void drawGenericCivicIllustration(Graphics2D g2, int w, int h, boolean solved) {
        g2.setColor(solved ? new Color(187, 247, 208) : new Color(254, 202, 202));
        g2.fillRoundRect(16, 16, Math.max(20, w - 32), Math.max(20, h - 48), 12, 12);
        g2.setColor(new Color(17, 24, 39));
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString(solved ? "Verified Civic Fix" : "FixKarachi Evidence", Math.max(22, w / 2 - 58), h / 2 - 4);
    }

    public static ImageIcon loadAndScaleImage(String path, int width, int height) {
        try {
            BufferedImage img;
            if (path != null && path.startsWith("BUILTIN:")) {
                img = generateBuiltinIllustration(path, width, height);
            } else if (path != null && new File(path).exists()) {
                BufferedImage original = ImageIO.read(new File(path));
                if (original == null) {
                    img = generateBuiltinIllustration("DEFAULT", width, height);
                } else {
                    Image scaled = original.getScaledInstance(width, height, Image.SCALE_SMOOTH);
                    BufferedImage bscaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = bscaled.createGraphics();
                    g2.drawImage(scaled, 0, 0, null);
                    g2.dispose();
                    img = bscaled;
                }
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
