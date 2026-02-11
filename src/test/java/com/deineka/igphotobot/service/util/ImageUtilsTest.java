package com.deineka.igphotobot.service.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ImageUtilsTest {

    /**
     * Tests for the `reformatForIphone` method in the `ImageUtils` class.
     * The method reformats an image byte array to fit the iPhone's resolution
     * (1080x1920) and aspect ratio (9:16) by cropping and resizing the image.
     */

    @Test
    void testReformatForIphoneWithValidImage() throws IOException {
        // Arrange
        BufferedImage inputImage = new BufferedImage(2000, 1000, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(inputImage, "jpg", baos);
        byte[] imageData = baos.toByteArray();

        // Act
        byte[] result = ImageUtils.reformatForIphone(imageData);

        // Assert
        assertNotNull(result, "Resulting byte array should not be null");
        BufferedImage outputImage = ImageIO.read(new ByteArrayInputStream(result));
        assertNotNull(outputImage, "Output image should be a valid image");
        assertEquals(1080, outputImage.getWidth(), "Output width should match iPhone width");
        assertEquals(1920, outputImage.getHeight(), "Output height should match iPhone height");
    }

    @Test
    void testReformatForIphoneWithSmallImage() throws IOException {
        // Arrange
        BufferedImage inputImage = new BufferedImage(300, 200, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(inputImage, "jpg", baos);
        byte[] imageData = baos.toByteArray();

        // Act
        byte[] result = ImageUtils.reformatForIphone(imageData);

        // Assert
        assertNotNull(result, "Resulting byte array should not be null");
        BufferedImage outputImage = ImageIO.read(new ByteArrayInputStream(result));
        assertNotNull(outputImage, "Output image should be a valid image");
        assertEquals(1080, outputImage.getWidth(), "Output width should match iPhone width");
        assertEquals(1920, outputImage.getHeight(), "Output height should match iPhone height");
    }

    @Test
    void testReformatForIphoneWithCorruptedImage() {
        // Arrange
        byte[] corruptedData = new byte[]{0, 1, 2, 3};

        // Act
        byte[] result = ImageUtils.reformatForIphone(corruptedData);

        // Assert
        assertNotNull(result, "Resulting byte array should not be null");
        assertArrayEquals(corruptedData, result, "Corrupted data should be returned unchanged");
    }

    @Test
    void testReformatForIphoneWithNullImage() {
        // Act and Assert
        assertThrows(NullPointerException.class, () -> ImageUtils.reformatForIphone(null),
                "Should throw NullPointerException when input is null");
    }

    @Test
    void testReformatForIphoneWithEmptyImage() {
        // Arrange
        byte[] emptyData = new byte[0];

        // Act
        byte[] result = ImageUtils.reformatForIphone(emptyData);

        // Assert
        assertNotNull(result, "Resulting byte array should not be null");
        assertArrayEquals(emptyData, result, "Empty data should be returned unchanged");
    }
}