package Working_model;

import javax.crypto.SecretKey;
import javax.crypto.AEADBadTagException;
import java.awt.image.BufferedImage;
import java.util.Scanner;

public class StegoShield {

    private static final Scanner scanner =
            new Scanner(System.in);

    private static final TokenService tokenService =
            new TokenService();

    public static void main(String[] args) {

        System.out.println(
                "========================================");

        System.out.println(
                "          STEGOSHIELD V2.0");

        System.out.println(
                "     Secure Communication System");

        System.out.println(
                "========================================");

        while (true) {

            System.out.println("\n----- MAIN MENU -----");

            System.out.println("1. Send secret message");
            System.out.println("2. Receive secret message");
            System.out.println("3. Check token status");
            System.out.println("4. Exit");

            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        sendMessage();
                        break;

                    case "2":
                        receiveMessage();
                        break;

                    case "3":
                        checkTokenStatus();
                        break;

                    case "4":

                        System.out.println(
                                "\nExiting StegoShield...");

                        scanner.close();

                        return;

                    default:

                        System.out.println(
                                "Invalid choice. Try again.");
                }

            } catch (AEADBadTagException e) {

                System.out.println(
                        "\nSecurity Error: Authentication failed.");

                System.out.println(
                        "Incorrect AES key or modified encrypted data.");

            } catch (Exception e) {

                System.out.println(
                        "\nError: " + e.getMessage());
            }
        }
    }

    // =====================================
    //           SENDER SIDE
    // =====================================

    private static void sendMessage() throws Exception {

        System.out.println("\n----- SENDER SIDE -----");

        // Step 1: Accept secret message
        System.out.print("Enter secret message: ");

        String message = scanner.nextLine();

        if (message.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Message cannot be empty.");
        }

        // Step 2: Accept token validity duration
        System.out.print(
                "Enter token validity in seconds: ");

        long validitySeconds = Long.parseLong(
                scanner.nextLine().trim());

        if (validitySeconds <= 0) {

            throw new IllegalArgumentException(
                    "Validity must be greater than zero.");
        }

        // Step 3: Generate AES key
        SecretKey key = AESGCMService.generateKey();

        System.out.println(
                "\n[1] AES-256 key generated successfully.");

        // Step 4: Encrypt message
        String encryptedPayload =
                AESGCMService.encrypt(message, key);

        System.out.println(
                "[2] Message encrypted successfully.");

        // Step 5: Load cover image
        BufferedImage coverImage =
                LSBService.loadImage("cover.png");

        System.out.println(
                "[3] Cover image loaded successfully.");

        // Step 6: Embed encrypted payload
        LSBService.hideMessage(
                coverImage, encryptedPayload);

        System.out.println(
                "[4] Encrypted payload embedded successfully.");

        // Step 7: Save stego image
        LSBService.saveImage(
                coverImage, "stego.png");

        System.out.println(
                "[5] Stego image saved successfully.");

        // Step 8: Generate access token
        String token = tokenService.generateToken(
                key, validitySeconds);

        System.out.println(
                "[6] Access token generated successfully.");

        // Display sender output
        System.out.println(
                "\n========================================");

        System.out.println(
                "           SENDER OUTPUT");

        System.out.println(
                "========================================");

        System.out.println("Stego image: stego.png");

        System.out.println("Access token: " + token);

        System.out.println(
                "Token validity: "
                + validitySeconds + " seconds");

        System.out.println(
                "Token status: "
                + tokenService.getTokenStatus(token));

        System.out.println(
                "\nShare the stego image and access token "
                + "with the intended receiver.");

        System.out.println(
                "========================================");
    }

    // =====================================
    //           RECEIVER SIDE
    // =====================================

    private static void receiveMessage() throws Exception {

        System.out.println("\n----- RECEIVER SIDE -----");

        // Step 1: Accept token
        System.out.print("Enter access token: ");

        String token = scanner.nextLine().trim();

        // Step 2: Load stego image
        BufferedImage stegoImage =
                LSBService.loadImage("stego.png");

        System.out.println(
                "\n[1] Stego image loaded successfully.");

        // Step 3: Extract encrypted payload
        String extractedPayload =
                LSBService.extractMessage(stegoImage);

        System.out.println(
                "[2] Encrypted payload extracted successfully.");

        // Step 4: Validate token and retrieve AES key
        SecretKey key = tokenService.redeemToken(token);

        System.out.println(
                "[3] Token validated successfully.");

        System.out.println(
                "[4] AES key retrieved successfully.");

        System.out.println(
                "[5] Token invalidated successfully.");

        // Step 5: Decrypt message
        String decryptedMessage =
                AESGCMService.decrypt(
                        extractedPayload, key);

        System.out.println(
                "[6] Message decrypted successfully.");

        // Display receiver output
        System.out.println(
                "\n========================================");

        System.out.println(
                "           RECOVERED MESSAGE");

        System.out.println(
                "========================================");

        System.out.println(decryptedMessage);

        System.out.println(
                "\nToken status: "
                + tokenService.getTokenStatus(token));

        System.out.println(
                "This token cannot be used again.");

        System.out.println(
                "========================================");
    }

    // =====================================
    //           CHECK TOKEN STATUS
    // =====================================

    private static void checkTokenStatus() {

        System.out.println("\n----- TOKEN STATUS -----");

        System.out.print("Enter access token: ");

        String token = scanner.nextLine().trim();

        String status =
                tokenService.getTokenStatus(token);

        System.out.println("Token status: " + status);

        if (status.equals("ACTIVE")) {

            System.out.println(
                    "Remaining validity: "
                    + tokenService.getRemainingSeconds(token)
                    + " seconds");
        }
    }
}
