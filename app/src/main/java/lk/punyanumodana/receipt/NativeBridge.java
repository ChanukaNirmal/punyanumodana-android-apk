package lk.punyanumodana.receipt;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.print.PrintManager;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

import java.io.IOException;
import java.util.Locale;

/**
 * Exposed to the web app as {@code window.PnmAndroid}. Methods are called on a
 * WebView background thread, so UI work is posted back to the activity.
 */
final class NativeBridge {

    static final String NAME = "PnmAndroid";
    private static final int REQUEST_LEGACY_WRITE = 2001;

    private final Activity activity;

    NativeBridge(Activity activity) {
        this.activity = activity;
    }

    @JavascriptInterface
    public void saveFile(String base64, String filename, String mime) {
        try {
            if (ExportManager.needsLegacyWritePermission()
                    && activity.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                activity.runOnUiThread(() -> activity.requestPermissions(
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_LEGACY_WRITE));
                toast("ගබඩා අවසරය ලබා දී නැවත සුරකින්න");
                return;
            }
            byte[] data = Base64.decode(base64, Base64.DEFAULT);
            String path = ExportManager.saveDownload(activity, data, filename, mimeOrDefault(mime));
            toast("සුරකින ලදී: " + path);
        } catch (Exception ex) {
            toast("සුරකින්න නොහැක: " + ex.getMessage());
        }
    }

    @JavascriptInterface
    public void shareFile(String base64, String filename, String mime, boolean whatsappOnly, String caption) {
        try {
            byte[] data = Base64.decode(base64, Base64.DEFAULT);
            Intent chooser = ExportManager.createBytesShareIntent(activity, data,
                    extensionOf(filename), mimeOrDefault(mime), whatsappOnly, caption);
            activity.runOnUiThread(() -> activity.startActivity(chooser));
        } catch (Exception ex) {
            toast("බෙදාගත නොහැක: " + ex.getMessage());
        }
    }

    @JavascriptInterface
    public void printJpeg(String base64) {
        try {
            byte[] data = Base64.decode(base64, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(data, 0, data.length);
            if (bitmap == null) {
                throw new IOException("රූපය කියවිය නොහැක");
            }
            activity.runOnUiThread(() -> {
                PrintManager manager = (PrintManager) activity.getSystemService(Context.PRINT_SERVICE);
                if (manager != null) {
                    manager.print("Punyanumodana", new ReceiptPrintAdapter(bitmap, "Punyanumodana"), null);
                }
            });
        } catch (Exception ex) {
            toast("මුද්‍රණය කළ නොහැක: " + ex.getMessage());
        }
    }

    private void toast(String message) {
        activity.runOnUiThread(() -> Toast.makeText(activity, message, Toast.LENGTH_LONG).show());
    }

    private static String mimeOrDefault(String mime) {
        return mime == null || mime.isEmpty() ? "application/octet-stream" : mime;
    }

    private static String extensionOf(String filename) {
        int dot = filename == null ? -1 : filename.lastIndexOf('.');
        if (dot < 0 || dot == filename.length() - 1) {
            return "bin";
        }
        return filename.substring(dot + 1).toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "");
    }
}
