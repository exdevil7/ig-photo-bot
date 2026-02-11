package com.deineka.igphotobot.service.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class ImageUtils {

    private ImageUtils() {
    }

    private static final double IPHONE_ASPECT_RATIO = 9.0 / 16.0;
    private static final int IPHONE_WIDTH = 1080;
    private static final int IPHONE_HEIGHT = 1920;

    public static byte[] reformatForIphone(byte[] imageData) {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(imageData)) {
            BufferedImage originalImage = ImageIO.read(bais);
            if (originalImage == null) return imageData;

            BufferedImage cropped = cropToAspectRatio(originalImage, IPHONE_ASPECT_RATIO);
            BufferedImage scaled = scaleImage(cropped, IPHONE_WIDTH, IPHONE_HEIGHT);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(scaled, "jpg", baos);
            return baos.toByteArray();
        } catch (IOException _) {
            return imageData;
        }
    }

    private static BufferedImage cropToAspectRatio(BufferedImage img, double targetRatio) {
        int w = img.getWidth();
        int h = img.getHeight();
        double currentRatio = (double) w / h;

        int cropW = w;
        int cropH = h;
        int x = 0;
        int y = 0;
        if (currentRatio > targetRatio) {
            cropW = (int) (h * targetRatio);
            x = (w - cropW) / 2;
        } else {
            cropH = (int) (w / targetRatio);
            y = (h - cropH) / 2;
        }
        return img.getSubimage(x, y, cropW, cropH);
    }

    private static BufferedImage scaleImage(BufferedImage img, int targetW, int targetH) {
        Image scaled = img.getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
        BufferedImage output = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = output.createGraphics();
        g2d.drawImage(scaled, 0, 0, null);
        g2d.dispose();
        return output;
    }
}
