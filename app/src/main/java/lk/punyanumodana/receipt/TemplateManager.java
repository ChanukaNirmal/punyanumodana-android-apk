package lk.punyanumodana.receipt;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.net.Uri;

import java.io.File;
import java.io.IOException;

/** Owns the bundled template, the optional uploaded template and the text box. */
final class TemplateManager {

    static final RectF DEFAULT_REGION =
            new RectF(0.055f, 0.548f, 0.945f, 0.870f);
    private static final String PREFS = "pnm_template_v1";
    private static final String KEY_MODE = "mode";
    private static final String KEY_LEFT = "left";
    private static final String KEY_TOP = "top";
    private static final String KEY_RIGHT = "right";
    private static final String KEY_BOTTOM = "bottom";
    private static final String MODE_BUILTIN = "builtin";
    private static final String MODE_CUSTOM = "custom";

    private TemplateManager() {
    }

    static File customFile(Context context) {
        File dir = new File(context.getFilesDir(), "templates");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, "template_custom.png");
    }

    static boolean isCustom(Context context) {
        return MODE_CUSTOM.equals(prefs(context).getString(KEY_MODE, MODE_BUILTIN))
                && customFile(context).exists();
    }

    static void useBuiltin(Context context) {
        prefs(context).edit()
                .putString(KEY_MODE, MODE_BUILTIN)
                .putFloat(KEY_LEFT, DEFAULT_REGION.left)
                .putFloat(KEY_TOP, DEFAULT_REGION.top)
                .putFloat(KEY_RIGHT, DEFAULT_REGION.right)
                .putFloat(KEY_BOTTOM, DEFAULT_REGION.bottom)
                .apply();
    }

    static RectF importCustom(Context context, Uri uri, int maxDimension)
            throws IOException {
        Bitmap bitmap = ImageUtils.decodeUri(context, uri, maxDimension);
        RectF detected;
        try {
            File target = customFile(context);
            ImageUtils.savePng(bitmap, target);
            detected = TemplateRegionDetector.detect(bitmap);
        } finally {
            bitmap.recycle();
        }
        prefs(context).edit().putString(KEY_MODE, MODE_CUSTOM).apply();
        saveRegion(context, detected);
        return detected;
    }

    static RectF region(Context context) {
        SharedPreferences p = prefs(context);
        float left = p.getFloat(KEY_LEFT, DEFAULT_REGION.left);
        float top = p.getFloat(KEY_TOP, DEFAULT_REGION.top);
        float right = p.getFloat(KEY_RIGHT, DEFAULT_REGION.right);
        float bottom = p.getFloat(KEY_BOTTOM, DEFAULT_REGION.bottom);
        RectF rect = new RectF(left, top, right, bottom);
        if (rect.width() < 0.1f || rect.height() < 0.05f) {
            return new RectF(DEFAULT_REGION);
        }
        return rect;
    }

    static void saveRegion(Context context, RectF region) {
        RectF safe = clamp(region);
        prefs(context).edit()
                .putFloat(KEY_LEFT, safe.left)
                .putFloat(KEY_TOP, safe.top)
                .putFloat(KEY_RIGHT, safe.right)
                .putFloat(KEY_BOTTOM, safe.bottom)
                .apply();
    }

    static RectF clamp(RectF region) {
        float left = Math.max(0f, Math.min(0.94f, region.left));
        float top = Math.max(0f, Math.min(0.94f, region.top));
        float right = Math.max(left + 0.06f, Math.min(1f, region.right));
        float bottom = Math.max(top + 0.04f, Math.min(1f, region.bottom));
        return new RectF(left, top, right, bottom);
    }

    static Bitmap loadPreview(Context context, int maxDimension) throws IOException {
        return isCustom(context)
                ? ImageUtils.decodeFile(customFile(context), maxDimension)
                : ImageUtils.decodeAsset(context, "template.png", maxDimension);
    }

    static Bitmap loadForEditing(Context context) throws IOException {
        return loadPreview(context, 2400);
    }

    static Bitmap loadForRender(Context context) throws IOException {
        if (isCustom(context)) {
            Bitmap bitmap = ImageUtils.decodeFile(customFile(context), 3200);
            int largest = Math.max(bitmap.getWidth(), bitmap.getHeight());
            if (largest < 1800) {
                float factor = 1800f / largest;
                bitmap = ImageUtils.scaleTo(bitmap,
                        Math.round(bitmap.getWidth() * factor),
                        Math.round(bitmap.getHeight() * factor));
            }
            return bitmap;
        }
        Bitmap original = ImageUtils.decodeAsset(context, "template.png", 0);
        int width = original.getWidth() * 2;
        int height = original.getHeight() * 2;
        return ImageUtils.scaleTo(original, width, height);
    }

    static void saveDetectedRegion(Context context, Bitmap bitmap) {
        saveRegion(context, TemplateRegionDetector.detect(bitmap));
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}