package lk.punyanumodana.receipt;

import android.util.Base64;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;

/** Public half of the offline activation signing key. */
final class ActivationPublicKey {

    // EC P-256 public key (SubjectPublicKeyInfo, base64).
    private static final String PUBLIC_KEY_B64 =
            "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEACnnZIXWAdE2nC5jYbhVx/9q/k68Mp1enhkLs9fg506fydhhd/bGzf9EZPoYYlz7jXEzaNYmuHK8TvzcF2Mihg==";

    private ActivationPublicKey() {
    }

    static boolean verify(String canonicalRequest, String code) {
        if (canonicalRequest == null || code == null) {
            return false;
        }
        String normalizedCode = code.trim().replaceAll("\\s+", "");
        if (!normalizedCode.startsWith(ActivationKeys.APPROVAL_PREFIX)) {
            return false;
        }
        try {
            byte[] signature = Base64.decode(
                    normalizedCode.substring(ActivationKeys.APPROVAL_PREFIX.length()),
                    Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
            byte[] keyBytes = Base64.decode(PUBLIC_KEY_B64, Base64.DEFAULT);
            PublicKey publicKey = KeyFactory.getInstance("EC")
                    .generatePublic(new X509EncodedKeySpec(keyBytes));
            Signature verifier = Signature.getInstance("SHA256withECDSA");
            verifier.initVerify(publicKey);
            verifier.update(ActivationKeys.signingPayloadBytes(canonicalRequest));
            return verifier.verify(signature);
        } catch (Exception ex) {
            return false;
        }
    }
}
