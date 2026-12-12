package Working_model;


import javax.crypto.SecretKey;
import javax.crypto.AEADBadTagException;
import java.awt.image.BufferedImage;
import java.util.Scanner;

public class StegoShield {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println(
                    "========================================");

            System.out.println(
                    "          STEGOSHIELD V1.0");

            System.out.println(
                    "     Secure Communication System");

            System.out.println(
                    "========================================");

            // =====================================
            //           SENDER SIDE
            // =====================================

            System.out.println("\n----- SENDER SIDE -----");

            // Step 1: Accept secret message
            System.out.print("Enter secret message: ");

            String message = scanner.nextLine();

            if (message.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Message cannot be empty.");
            }

            // Step 2: Generate AES key
            SecretKey key = AESGCMService.generateKey();

            System.out.println(
                    "\n[1] AES-256 key generated successfully.");

            // Step 3: Encrypt the message
            String encryptedPayload =
                    AESGCMService.encrypt(message, key);

            System.out.println(
                    "[2] Message encrypted successfully.");

            System.out.println(
                    "Encrypted payload: " + encryptedPayload);

            // Step 4: Load original cover image
            BufferedImage coverImage =
                    LSBService.loadImage("cover.png");

            System.out.println(
                    "[3] Cover image loaded successfully.");

            // Step 5: Hide encrypted payload
            LSBService.hideMessage(
                    coverImage, encryptedPayload);

            System.out.println(
                    "[4] Encrypted payload embedded successfully.");

            // Step 6: Save stego image
            LSBService.saveImage(
                    coverImage, "stego.png");

            System.out.println(
                    "[5] Stego image saved as stego.png.");

            System.out.println(
                    "\nSender operation completed.");

            // =====================================
            //           RECEIVER SIDE
            // =====================================

            System.out.println("\n----- RECEIVER SIDE -----");

            System.out.print(
                    "Press Enter to begin extraction...");

            scanner.nextLine();

            // Step 7: Load generated stego image
            BufferedImage stegoImage =
                    LSBService.loadImage("stego.png");

            System.out.println(
                    "\n[1] Stego image loaded successfully.");

            // Step 8: Extract encrypted payload
            String extractedPayload =
                    LSBService.extractMessage(stegoImage);

            System.out.println(
                    "[2] Encrypted payload extracted successfully.");

            System.out.println(
                    "Extracted payload: " + extractedPayload);

            // Step 9: Decrypt using the original AES key
            String decryptedMessage =
                    AESGCMService.decrypt(
                            extractedPayload, key);

            System.out.println(
                    "[3] Message decrypted successfully.");

            // Step 10: Display final message
            System.out.println(
                    "\n========================================");

            System.out.println(
                    "           RECOVERED MESSAGE");

            System.out.println(
                    "========================================");

            System.out.println(decryptedMessage);

            System.out.println(
                    "\nMessage recovered correctly: "
                    + message.equals(decryptedMessage));

            System.out.println(
                    "========================================");

        } catch (AEADBadTagException e) {

            System.out.println(
                    "\nSecurity Error: Authentication failed.");

            System.out.println(
                    "The AES key is incorrect or "
                    + "the encrypted data has been modified.");

        } catch (Exception e) {

            System.out.println(
                    "\nError: " + e.getMessage());
        }
    }
}

