package ru.alexandra.sports;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ChartRenderer {
    private ChartRenderer() { }

    public static void render(List<RegionCount> values, Path output) throws IOException {
        if (values.isEmpty()) throw new IOException("Нет данных для построения графика");
        Files.createDirectories(output.toAbsolutePath().getParent());
        int width = Math.max(2100, values.size() * 140);
        int height = 1200;
        int left = 95;
        int right = 35;
        int top = 80;
        int bottom = 420;
        int plotWidth = width - left - right;
        int plotHeight = height - top - bottom;
        int max = 1;
        for (RegionCount value : values) max = Math.max(max, value.getCount());

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setColor(new Color(35, 44, 58));
        g.setFont(new Font("Arial", Font.BOLD, 28));
        g.drawString("Количество объектов спорта по регионам", left, 42);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.setColor(new Color(90, 100, 115));
        g.drawString("Москва и Московская область объединены", left, 65);

        g.setColor(new Color(220, 225, 232));
        g.setStroke(new BasicStroke(1f));
        for (int tick = 0; tick <= 5; tick++) {
            int y = top + plotHeight - tick * plotHeight / 5;
            g.drawLine(left, y, width - right, y);
            g.setColor(new Color(90, 100, 115));
            g.drawString(String.valueOf(Math.round(max * tick / 5.0)), 42, y + 5);
            g.setColor(new Color(220, 225, 232));
        }
        g.setColor(new Color(45, 55, 70));
        g.drawLine(left, top, left, top + plotHeight);
        g.drawLine(left, top + plotHeight, width - right, top + plotHeight);

        double slot = plotWidth / (double) values.size();
        int barWidth = (int) Math.max(12, slot * 0.62);
        for (int i = 0; i < values.size(); i++) {
            RegionCount value = values.get(i);
            int x = (int) (left + i * slot + (slot - barWidth) / 2);
            int barHeight = (int) Math.round(value.getCount() * plotHeight / (double) max);
            int y = top + plotHeight - barHeight;
            g.setColor(new Color(44, 132, 199));
            g.fillRect(x, y, barWidth, barHeight);
            g.setColor(new Color(35, 44, 58));
            g.setFont(new Font("Arial", Font.BOLD, 14));
            String number = String.valueOf(value.getCount());
            g.drawString(number, x + Math.max(0, (barWidth - g.getFontMetrics().stringWidth(number)) / 2), y - 8);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            double centerX = x + barWidth / 2.0;
            int labelY = top + plotHeight + 160;
            int labelWidth = g.getFontMetrics().stringWidth(value.getRegion());
            double angle = -Math.PI / 4;
            g.rotate(angle, centerX, labelY);
            g.drawString(value.getRegion(), (int) centerX - labelWidth / 2, labelY);
            g.rotate(-angle, centerX, labelY);
        }
        g.dispose();
        ImageIO.write(image, "png", output.toFile());
    }
}
