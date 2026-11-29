package lk.punyanumodana.receipt;

import android.content.Context;
import android.content.SharedPreferences;

/** Keeps the device request key and a verified approval code. */
public final class ActivationStore {

    private static final String PREFS = "pnm_activation_v1";
    private static final String KEY_REQUEST = "request_key";
    private static final String KEY_APPROVAL = "approval_code";

    private ActivationStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String getOrCreateRequestKey(Context context) {
        SharedPreferences p = prefs(context);
        String existing = ActivationKeys.canonicalRequest(p.getString(KEY_REQUEST, null));
        if (existing != null) {
            return existing;
        }
        String fresh = ActivationKeys.newRequestKey();
        p.edit().putString(KEY_REQUEST, fresh).remove(KEY_APPROVAL).apply();
        return fresh;
    }

    public static String getRequestKey(Context context) {
        return getOrCreateRequestKey(context);
    }

    public static boolean isActivated(Context context) {
        String request = ActivationKeys.canonicalRequest(
                prefs(context).getString(KEY_REQUEST, null));
        String approval = prefs(context).getString(KEY_APPROVAL, null);
        return request != null
                && approval != null
                && ActivationPublicKey.verify(request, approval);
    }

    public static boolean activate(Context context, String approvalCode) {
        String request = getOrCreateRequestKey(context);
        if (!ActivationPublicKey.verify(request, approvalCode)) {
            return false;
        }
        prefs(context).edit()
                .putString(KEY_APPROVAL, approvalCode.trim().replaceAll("\\s+", ""))
                .apply();
        return true;
    }
}
