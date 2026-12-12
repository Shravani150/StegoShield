package Working_model;

import javax.crypto.SecretKey;
import java.time.Instant;

public class TokenRecord {

    private final String token;
    private SecretKey aesKey;
    private final Instant expiryTime;
    private boolean used;

    // Constructor
    public TokenRecord(
            String token,
            SecretKey aesKey,
            Instant expiryTime) {

        this.token = token;
        this.aesKey = aesKey;
        this.expiryTime = expiryTime;
        this.used = false;
    }

    // Return token
    public String getToken() {
        return token;
    }

    // Return associated AES key
    public SecretKey getAesKey() {
        return aesKey;
    }

    // Return expiry time
    public Instant getExpiryTime() {
        return expiryTime;
    }

    // Check whether token has been used
    public boolean isUsed() {
        return used;
    }

    // Check whether token has expired
    public boolean isExpired() {

        return !Instant.now().isBefore(expiryTime);
    }

    // Mark token as used and remove stored key
    public void markAsUsed() {

        this.used = true;
        this.aesKey = null;
    }

    // Remove key associated with an expired token
    public void clearKey() {

        this.aesKey = null;
    }
}
