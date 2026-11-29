package lk.punyanumodana.receipt;

import android.util.Base64;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;

/**
 * Admin-only offline signing. This class is compiled only into the Admin APK.
 * Keep this repository private if you do not want third parties to rebuild an
 * admin signer. The matching public half is in ActivationPublicKey.
 */
final class AdminSigning {

    private static final String PRIVATE_KEY_B64 =
            "MIGHAgEAMBMGByqGSM49AgEGCCqGSM49AwEHBG0wawIBAQQgXqRjTGz+hx+NZNrHu9lvU2aH3gBgrWgTiVSdJIl/jXShRANCAAQAKedkhdYB0TacLmNhuFXH/2r+TrwynV6eGQuz1+DnTp/J2GF39sbN/0Rk+hhiXPuNcTNo1ia4crxO/NwXYyKG";

    private AdminSigning() {
    }

    static String signRequest(String canonicalRequest) {
        if (!ActivationKeys.isValidRequestKey(canonicalRequest)) {
            return null;
        }
        try {
            byte[] keyBytes = Base64.decode(PRIVATE_KEY_B64, Base64.DEFAULT);
            PrivateKey privateKey = KeyFactory.getInstance("EC")
                    .generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
            Signature signer = Signature.getInstance("SHA256withECDSA");
            signer.initSign(privateKey);
            signer.update(ActivationKeys.signingPayloadBytes(canonicalRequest));
            return ActivationKeys.approvalCode(signer.sign());
        } catch (Exception ex) {
            return null;
        }
    }
}
