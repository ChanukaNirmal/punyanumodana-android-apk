package lk.punyanumodana.receipt;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Free generation allowance. Each device may create FREE_LIMIT receipts before
 * activation; an activated app is unlimited.
 */
public final class UsageStore {

    public static final int FREE_LIMIT = 3;

    private static final String PREFS = "pnm_usage_v1";
    private static final String KEY_GENERATED = "generated_count";

    private UsageStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int generatedCount(Context context) {
        return prefs(context).getInt(KEY_GENERATED, 0);
    }

    public static int remaining(Context context) {
        return Math.max(0, FREE_LIMIT - generatedCount(context));
    }

    public static boolean canGenerate(Context context) {
        return ActivationStore.isActivated(context) || remaining(context) > 0;
    }

    public static void recordGeneration(Context context) {
        prefs(context).edit().putInt(KEY_GENERATED, generatedCount(context) + 1).apply();
    }
}
