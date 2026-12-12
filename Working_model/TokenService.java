
package Working_model;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class TokenService {

    private static final SecureRandom random =
            new SecureRandom();

    // Temporary in-memory database
    private final Map<String, TokenRecord> tokenStore =
            new HashMap<>();

    // Generate and store a secure token
    public synchronized String generateToken(
            SecretKey aesKey,
            long validitySeconds) {

        if (aesKey == null) {
            throw new IllegalArgumentException(
                    "AES key cannot be null.");
        }

        if (validitySeconds <= 0) {
            throw new IllegalArgumentException(
                    "Token validity must be positive.");
        }

        String token;

        // Generate a unique random token
        do {

            byte[] randomBytes = new byte[32];

            random.nextBytes(randomBytes);

            token = "SG-" + Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(randomBytes);

        } while (tokenStore.containsKey(token));

        // Calculate expiry time
        Instant expiryTime = Instant.now()
                .plusSeconds(validitySeconds);

        // Create token record
        TokenRecord record = new TokenRecord(
                token,
                aesKey,
                expiryTime);

        // Store record
        tokenStore.put(token, record);

        return token;
    }

    // Validate and redeem token only once
    public synchronized SecretKey redeemToken(
            String token) {

        TokenRecord record = tokenStore.get(token);

        // Check whether token exists
        if (record == null) {

            throw new IllegalArgumentException(
                    "Invalid token. Access denied.");
        }

        // Check whether token has already been used
        if (record.isUsed()) {

            throw new IllegalStateException(
                    "Token has already been used. Access denied.");
        }

        // Check whether token has expired
        if (record.isExpired()) {

            record.clearKey();

            throw new IllegalStateException(
                    "Token has expired. Access denied.");
        }

        // Retrieve associated AES key
        SecretKey aesKey = record.getAesKey();

        // Immediately invalidate the token
        record.markAsUsed();

        return aesKey;
    }

    // Return remaining token validity
    public synchronized long getRemainingSeconds(
            String token) {

        TokenRecord record = tokenStore.get(token);

        if (record == null || record.isUsed()) {
            return 0;
        }

        if (record.isExpired()) {

            record.clearKey();

            return 0;
        }

        return Math.max(
                0,
                Duration.between(
                        Instant.now(),
                        record.getExpiryTime()
                ).getSeconds());
    }

    // Check current token status
    public synchronized String getTokenStatus(
            String token) {

        TokenRecord record = tokenStore.get(token);

        if (record == null) {
            return "INVALID";
        }

        if (record.isUsed()) {
            return "USED";
        }

        if (record.isExpired()) {

            record.clearKey();

            return "EXPIRED";
        }

        return "ACTIVE";
    }
}
