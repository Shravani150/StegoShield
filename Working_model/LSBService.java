package Working_model;


import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;

public class LSBService {

    // Read and convert image into standard RGB format
    public static BufferedImage loadImage(
            String filePath) throws Exception {

        BufferedImage originalImage =
                ImageIO.read(new File(filePath));

        if (originalImage == null) {
            throw new IllegalArgumentException(
                    "Could not read image: " + filePath);
        }

        BufferedImage image = new BufferedImage(
                originalImage.getWidth(),
                originalImage.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        Graphics2D graphics = image.createGraphics();

        graphics.drawImage(originalImage, 0, 0, null);
        graphics.dispose();

        return image;
    }

    // Hide a message inside an image
    public static void hideMessage(
            BufferedImage image,
            String message) throws Exception {

        byte[] messageBytes =
                message.getBytes(StandardCharsets.UTF_8);

        // Store message length before actual message
        ByteBuffer buffer = ByteBuffer.allocate(
                Math.addExact(4, messageBytes.length));

        buffer.putInt(messageBytes.length);
        buffer.put(messageBytes);

        byte[] payload = buffer.array();

        // Calculate available image capacity
        long capacity = (long) image.getWidth()
                * image.getHeight() * 3;

        long totalBits = (long) payload.length * 8;

        if (totalBits > capacity) {
            throw new IllegalArgumentException(
                    "Message is too large for this image!");
        }

        // Embed every payload bit into RGB channels
        for (long i = 0; i < totalBits; i++) {

            int value = payload[(int) (i / 8)] & 0xFF;

            int bit =
                    (value >> (7 - (int) (i % 8))) & 1;

            long pixelIndex = i / 3;
            int channel = (int) (i % 3);

            int x = (int) (pixelIndex % image.getWidth());
            int y = (int) (pixelIndex / image.getWidth());

            int pixel = image.getRGB(x, y);

            int shift = (2 - channel) * 8;

            int colorValue = (pixel >> shift) & 0xFF;

            // Replace least significant bit
            colorValue = (colorValue & 0xFE) | bit;

            int updatedPixel =
                    (pixel & ~(0xFF << shift))
                    | (colorValue << shift);

            image.setRGB(x, y, updatedPixel);
        }
    }

    // Read a single bit from the image
    private static int readBit(
            BufferedImage image, long bitIndex) {

        long pixelIndex = bitIndex / 3;
        int channel = (int) (bitIndex % 3);

        int x = (int) (pixelIndex % image.getWidth());
        int y = (int) (pixelIndex / image.getWidth());

        int pixel = image.getRGB(x, y);

        int shift = (2 - channel) * 8;

        return (pixel >> shift) & 1;
    }

    // Extract hidden message from image
    public static String extractMessage(
            BufferedImage image) throws Exception {

        long capacity = (long) image.getWidth()
                * image.getHeight() * 3;

        if (capacity < 32) {
            throw new IllegalArgumentException(
                    "Image is too small.");
        }

        // Read first 32 bits to obtain message length
        int length = 0;

        for (int i = 0; i < 32; i++) {

            length = (length << 1)
                    | readBit(image, i);
        }

        // Validate extracted message length
        if (length < 0 ||
                (long) length * 8 > capacity - 32) {

            throw new IllegalArgumentException(
                    "Invalid or corrupted hidden message.");
        }

        byte[] messageBytes = new byte[length];

        // Extract actual message bits
        for (long i = 0; i < (long) length * 8; i++) {

            int bit = readBit(image, 32 + i);

            messageBytes[(int) (i / 8)] |=
                    (byte) (bit << (7 - (int) (i % 8)));
        }

        return new String(
                messageBytes, StandardCharsets.UTF_8);
    }

    // Save image in lossless PNG format
    public static void saveImage(
            BufferedImage image,
            String filePath) throws Exception {

        boolean saved = ImageIO.write(
                image, "png", new File(filePath));

        if (!saved) {
            throw new IllegalStateException(
                    "Could not save image.");
        }
    }
}

