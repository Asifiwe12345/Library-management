package auca.ac.rw.library.management.config;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class TokenStorage {
    private final Map<String, TokenData> tokens = new HashMap<>();
    private final Map<String, OtpData> otps = new HashMap<>();

    public void storeToken(String token, String email) {
        tokens.put(token, new TokenData(email, LocalDateTime.now().plusHours(1)));
    }

    public String validateToken(String token) {
        TokenData data = tokens.get(token);
        if (data == null || data.expiry.isBefore(LocalDateTime.now())) {
            return null;
        }
        tokens.remove(token);
        return data.email;
    }

    public void storeOtp(String email, String otp) {
        otps.put(email, new OtpData(otp, LocalDateTime.now().plusMinutes(5)));
    }

    public boolean validateOtp(String email, String otp) {
        OtpData data = otps.get(email);
        if (data == null || data.expiry.isBefore(LocalDateTime.now()) || !data.otp.equals(otp)) {
            return false;
        }
        otps.remove(email);
        return true;
    }

    private static class TokenData {
        String email;
        LocalDateTime expiry;

        TokenData(String email, LocalDateTime expiry) {
            this.email = email;
            this.expiry = expiry;
        }
    }

    private static class OtpData {
        String otp;
        LocalDateTime expiry;

        OtpData(String otp, LocalDateTime expiry) {
            this.otp = otp;
            this.expiry = expiry;
        }
    }
}