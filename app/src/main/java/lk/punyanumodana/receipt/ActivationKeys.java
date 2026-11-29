package lk.punyanumodana.receipt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;

/**
 * Format and checksum helpers for the offline activation handshake.
 *
 * Request key: PNM-XXXXX-XXXXX-XXXXX-XXXXX
 * Approval code: PNMA1.<URL-safe ECDSA signature>
 */
public final class ActivationKeys {

    public static final String REQUEST_PREFIX = "PNM";
    public static final String APPROVAL_PREFIX = "PNMA1.";
    private static final String SIGNING_DOMAIN = "PNM-ACTIVATION-V1|";
    private static final char[] ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private ActivationKeys() {
    }

    public static String newRequestKey() {
        byte[] nonce = new byte[10];
        RANDOM.nextBytes(nonce);
        byte[] check = checksum(nonce);
        byte[] packed = new byte[12];
        System.arraycopy(nonce, 0, packed, 0, nonce.length);
        packed[10] = check[0];
        packed[11] = check[1];
        String body = base32Encode(packed);
        return formatRequest(body);
    }

    public static String canonicalRequest(String input) {
        if (input == null) {
            return null;
        }
        String raw = input.toUpperCase(Locale.US).replaceAll("[^A-Z0-9]", "");
        if (raw.startsWith(REQUEST_PREFIX)) {
            raw = raw.substring(REQUEST_PREFIX.length());
        }
        if (raw.length() != 20) {
            return null;
        }
        byte[] packed;
        try {
            packed = base32Decode(raw);
        } catch (IllegalArgumentException ex) {
            return null;
        }
        if (packed == null || packed.length != 12) {
            return null;
        }
        byte[] nonce = new byte[10];
        System.arraycopy(packed, 0, nonce, 0, 10);
        byte[] check = checksum(nonce);
        if (packed[10] != check[0] || packed[11] != check[1]) {
            return null;
        }
        return formatRequest(raw);
    }

    public static boolean isValidRequestKey(String input) {
        return canonicalRequest(input) != null;
    }

    public static String signingPayload(String canonicalRequest) {
        return SIGNING_DOMAIN + canonicalRequest;
    }

    public static byte[] signingPayloadBytes(String canonicalRequest) {
        return signingPayload(canonicalRequest).getBytes(StandardCharsets.UTF_8);
    }

    public static String approvalCode(byte[] signature) {
        return APPROVAL_PREFIX + android.util.Base64.encodeToString(
                signature,
                android.util.Base64.URL_SAFE
                        | android.util.Base64.NO_WRAP
                        | android.util.Base64.NO_PADDING);
    }

    public static String formatRequest(String body) {
        StringBuilder out = new StringBuilder(REQUEST_PREFIX);
        for (int i = 0; i < body.length(); i += 5) {
            out.append('-');
            out.append(body, i, Math.min(i + 5, body.length()));
        }
        return out.toString();
    }

    private static byte[] checksum(byte[] nonce) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update("PNM-REQUEST-CHECK-V1|".getBytes(StandardCharsets.UTF_8));
            return digest.digest(nonce);
        } catch (Exception ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    private static String base32Encode(byte[] data) {
        StringBuilder out = new StringBuilder((data.length * 8 + 4) / 5);
        int buffer = 0;
        int bits = 0;
        for (byte b : data) {
            buffer = (buffer << 8) | (b & 0xFF);
            bits += 8;
            while (bits >= 5) {
                bits -= 5;
                out.append(ALPHABET[(buffer >>> bits) & 31]);
            }
        }
        if (bits > 0) {
            out.append(ALPHABET[(buffer << (5 - bits)) & 31]);
        }
        return out.toString();
    }

    private static byte[] base32Decode(String input) {
        int buffer = 0;
        int bits = 0;
        byte[] out = new byte[(input.length() * 5) / 8];
        int index = 0;
        for (int i = 0; i < input.length(); i++) {
            int value = indexOf(input.charAt(i));
            if (value < 0) {
                throw new IllegalArgumentException("Invalid base32 character");
            }
            buffer = (buffer << 5) | value;
            bits += 5;
            if (bits >= 8) {
                bits -= 8;
                out[index++] = (byte) ((buffer >>> bits) & 0xFF);
            }
        }
        return out;
    }

    private static int indexOf(char c) {
        for (int i = 0; i < ALPHABET.length; i++) {
            if (ALPHABET[i] == c) {
                return i;
            }
        }
        return -1;
    }
}
