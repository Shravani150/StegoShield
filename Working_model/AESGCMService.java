package Working_model;


import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.security.SecureRandom;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class AESGCMService {

    private static final int KEY_SIZE = 256;
    private static final int NONCE_SIZE = 12;
    private static final int TAG_SIZE = 128;

    private static final SecureRandom random =
            new SecureRandom();

    // Generate a random 256-bit AES key
    public static SecretKey generateKey() throws Exception {

        KeyGenerator keyGenerator =
                KeyGenerator.getInstance("AES");

        keyGenerator.init(KEY_SIZE);

        return keyGenerator.generateKey();
    }

    // Encrypt the original message
    public static String encrypt(
            String message, SecretKey key) throws Exception {

        // Generate a fresh random nonce
        byte[] nonce = new byte[NONCE_SIZE];
        random.nextBytes(nonce);

        // Initialize AES-GCM cipher
        Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec spec =
                new GCMParameterSpec(TAG_SIZE, nonce);

        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        // Encrypt message and generate authentication tag
        byte[] encryptedData = cipher.doFinal(
                message.getBytes(StandardCharsets.UTF_8));

        // Combine nonce and encrypted data
        ByteBuffer buffer = ByteBuffer.allocate(
                nonce.length + encryptedData.length);

        buffer.put(nonce);
        buffer.put(encryptedData);

        // Convert complete payload into Base64
        return Base64.getEncoder()
                .encodeToString(buffer.array());
    }

    // Decrypt the encrypted payload
    public static String decrypt(
            String encryptedPayload,
            SecretKey key) throws Exception {

        // Decode Base64 payload
        byte[] payload = Base64.getDecoder()
                .decode(encryptedPayload);

        // Validate minimum payload size
        if (payload.length < NONCE_SIZE + TAG_SIZE / 8) {
            throw new IllegalArgumentException(
                    "Invalid encrypted payload.");
        }

        ByteBuffer buffer = ByteBuffer.wrap(payload);

        // Extract nonce
        byte[] nonce = new byte[NONCE_SIZE];
        buffer.get(nonce);

        // Extract ciphertext and authentication tag
        byte[] encryptedData =
                new byte[buffer.remaining()];

        buffer.get(encryptedData);

        // Initialize cipher for decryption
        Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec spec =
                new GCMParameterSpec(TAG_SIZE, nonce);

        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        // Decrypt and verify authentication tag
        byte[] decryptedData =
                cipher.doFinal(encryptedData);

        return new String(
                decryptedData, StandardCharsets.UTF_8);
    }
}

