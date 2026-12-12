
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;

public class LSBSteganography {

    // Hide a message inside an image
    public static void hideMessage(
            BufferedImage image, String message) throws Exception {

        byte[] messageBytes =
                message.getBytes(StandardCharsets.UTF_8);

        // Store the message length before the message itself
        ByteBuffer buffer = ByteBuffer.allocate(4 + messageBytes.length);
        buffer.putInt(messageBytes.length);
        buffer.put(messageBytes);

        byte[] payload = buffer.array();

        // Calculate image capacity
        long capacity = (long) image.getWidth()
                * image.getHeight() * 3;

        if ((long) payload.length * 8 > capacity) {
            throw new IllegalArgumentException(
                    "Message is too large for this image!");
        }

        // Embed every payload bit into an RGB channel
        for (int i = 0; i < payload.length * 8; i++) {

            int value = payload[i / 8] & 0xFF;
            int bit = (value >> (7 - (i % 8))) & 1;

            int pixelIndex = i / 3;
            int channel = i % 3;

            int x = pixelIndex % image.getWidth();
            int y = pixelIndex / image.getWidth();

            int pixel = image.getRGB(x, y);

            int shift = (2 - channel) * 8;
            int colorValue = (pixel >> shift) & 0xFF;

            // Replace the least significant bit
            colorValue = (colorValue & 0xFE) | bit;

            int updatedPixel =
                    (pixel & ~(0xFF << shift))
                    | (colorValue << shift);

            image.setRGB(x, y, updatedPixel);
        }
    }

    // Extract a single bit from the image
    private static int readBit(
            BufferedImage image, int bitIndex) {

        int pixelIndex = bitIndex / 3;
        int channel = bitIndex % 3;

        int x = pixelIndex % image.getWidth();
        int y = pixelIndex / image.getWidth();

        int pixel = image.getRGB(x, y);

        int shift = (2 - channel) * 8;

        return (pixel >> shift) & 1;
    }

    // Extract the hidden message
    public static String extractMessage(
            BufferedImage image) throws Exception {

        long capacity = (long) image.getWidth()
                * image.getHeight() * 3;

        if (capacity < 32) {
            throw new IllegalArgumentException(
                    "Image is too small to contain a message.");
        }

        // Read the first 32 bits to get the message length
        int length = 0;

        for (int i = 0; i < 32; i++) {
            length = (length << 1) | readBit(image, i);
        }

        // Validate the extracted message length
        if (length < 0 || (long) length * 8 > capacity - 32) {
            throw new IllegalArgumentException(
                    "No valid message found or payload is corrupted.");
        }

        byte[] messageBytes = new byte[length];

        // Read the message bytes after the length header
        for (int i = 0; i < length * 8; i++) {

            int bit = readBit(image, 32 + i);

            messageBytes[i / 8] |=
                    (byte) (bit << (7 - (i % 8)));
        }

        return new String(messageBytes, StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {

        // Read the original cover image
        File inputFile = new File("cover.png");

        BufferedImage originalImage = ImageIO.read(inputFile);

        if (originalImage == null) {
            throw new IllegalArgumentException(
                    "Could not read cover.png. Check the file format.");
        }

        // Convert the image into standard RGB format
        BufferedImage image = new BufferedImage(
                originalImage.getWidth(),
                originalImage.getHeight(),
                BufferedImage.TYPE_INT_RGB);

        Graphics2D graphics = image.createGraphics();

        graphics.drawImage(originalImage, 0, 0, null);

        graphics.dispose();

        // Secret message to be hidden
        String secretMessage =
                "Hello! This message is hidden inside StegoShield.";

        System.out.println("Original message: " + secretMessage);

        // Embed the secret message
        hideMessage(image, secretMessage);

        // Test extraction before saving the image
        System.out.println("Before saving: " + extractMessage(image));

        // Save the modified image in lossless PNG format
        boolean saved = ImageIO.write(
                image, "png", new File("stego.png"));

        if (!saved) {
            throw new IllegalStateException(
                    "Could not save stego.png.");
        }

        System.out.println("Message embedded successfully!");
        System.out.println("Stego-image saved as stego.png");

        // Read the saved stego-image back from disk
        BufferedImage savedImage =
                ImageIO.read(new File("stego.png"));

        if (savedImage == null) {
            throw new IllegalArgumentException(
                    "Could not read stego.png.");
        }

        // Extract the hidden message
        String extractedMessage = extractMessage(savedImage);

        System.out.println("Extracted message: " + extractedMessage);

        // Verify whether the recovered message is correct
        System.out.println(
                "Message recovered correctly: "
                + secretMessage.equals(extractedMessage));
    }
}
