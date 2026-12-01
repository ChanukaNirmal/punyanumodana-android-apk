package lk.punyanumodana.receipt;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Saves and shares generated receipt files using scoped storage where possible. */
final class ExportManager {

    static final String WHATSAPP_PACKAGE = "com.whatsapp";
    private static final String FOLDER = "Punyanumodana";

    private ExportManager() {
    }

    static boolean needsLegacyWritePermission() {
        return Build.VERSION.SDK_INT < 29;
    }

    static String savePng(Context context, android.graphics.Bitmap bitmap) throws IOException {
        String name = fileName("png");
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            values.put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/" + FOLDER);
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = resolver.insert(
                    MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                    values);
            if (uri == null) {
                throw new IOException("ගැලරියේ ගොනුවක් සෑදිය නොහැක");
            }
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null || !bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)) {
                    throw new IOException("රූපය සුරකින්න නොහැක");
                }
            } catch (IOException ex) {
                resolver.delete(uri, null, null);
                throw ex;
            }
            values.clear();
            values.put(MediaStore.Images.Media.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
            return "Pictures/" + FOLDER + "/" + name;
        }

        File folder = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_PICTURES), FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("ගැලරි ෆෝල්ඩරය සෑදිය නොහැක");
        }
        File target = new File(folder, name);
        ImageUtils.savePng(bitmap, target);
        MediaScannerConnection.scanFile(context,
                new String[]{target.getAbsolutePath()}, new String[]{"image/png"}, null);
        return target.getAbsolutePath();
    }

    static String savePdf(Context context, android.graphics.Bitmap bitmap,
                          android.graphics.Bitmap pirithPage) throws IOException {
        String name = fileName("pdf");
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Files.FileColumns.DISPLAY_NAME, name);
            values.put(MediaStore.Files.FileColumns.MIME_TYPE, "application/pdf");
            values.put(MediaStore.Files.FileColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER);
            values.put(MediaStore.Files.FileColumns.IS_PENDING, 1);
            Uri uri = resolver.insert(
                    MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values);
            if (uri == null) {
                throw new IOException("Downloads ෆෝල්ඩරයේ ගොනුවක් සෑදිය නොහැක");
            }
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) {
                    throw new IOException("PDF ගොනුව සෑදිය නොහැක");
                }
                PdfUtils.write(bitmap, pirithPage, out);
            } catch (IOException ex) {
                resolver.delete(uri, null, null);
                throw ex;
            }
            values.clear();
            values.put(MediaStore.Files.FileColumns.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
            return "Downloads/" + FOLDER + "/" + name;
        }

        File folder = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Downloads ෆෝල්ඩරය සෑදිය නොහැක");
        }
        File target = new File(folder, name);
        try (FileOutputStream out = new FileOutputStream(target)) {
            PdfUtils.write(bitmap, pirithPage, out);
        }
        MediaScannerConnection.scanFile(context,
                new String[]{target.getAbsolutePath()}, new String[]{"application/pdf"}, null);
        return target.getAbsolutePath();
    }

    static Intent createPngShareIntent(Context context,
                                       android.graphics.Bitmap bitmap,
                                       boolean whatsappOnly, String caption) throws IOException {
        File file = shareFile(context, "png");
        ImageUtils.savePng(bitmap, file);
        return createShareIntent(context, file, "image/png", whatsappOnly, caption);
    }

    static Intent createPdfShareIntent(Context context,
                                       android.graphics.Bitmap bitmap,
                                       android.graphics.Bitmap pirithPage,
                                       boolean whatsappOnly, String caption) throws IOException {
        File file = shareFile(context, "pdf");
        try (FileOutputStream out = new FileOutputStream(file)) {
            PdfUtils.write(bitmap, pirithPage, out);
        }
        return createShareIntent(context, file, "application/pdf", whatsappOnly, caption);
    }

    /** Saves bytes handed over by the web app (WebView bridge) to Downloads. */
    static String saveDownload(Context context, byte[] data, String name, String mime) throws IOException {
        String safe = safeName(name);
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.Files.FileColumns.DISPLAY_NAME, safe);
            values.put(MediaStore.Files.FileColumns.MIME_TYPE, mime);
            values.put(MediaStore.Files.FileColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER);
            values.put(MediaStore.Files.FileColumns.IS_PENDING, 1);
            Uri uri = resolver.insert(
                    MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values);
            if (uri == null) {
                throw new IOException("Downloads ෆෝල්ඩරයේ ගොනුවක් සැදිය නොහැක");
            }
            try (OutputStream out = resolver.openOutputStream(uri)) {
                if (out == null) {
                    throw new IOException("ගොනුව සුරැකින්න නොහැක");
                }
                out.write(data);
            } catch (IOException ex) {
                resolver.delete(uri, null, null);
                throw ex;
            }
            values.clear();
            values.put(MediaStore.Files.FileColumns.IS_PENDING, 0);
            resolver.update(uri, values, null, null);
            return "Downloads/" + FOLDER + "/" + safe;
        }

        File folder = new File(Environment.getExternalStoragePublicDirectory(
                Environment.DIRECTORY_DOWNLOADS), FOLDER);
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Downloads ෆෝල්ඩරය සැදිය නොහැක");
        }
        File target = new File(folder, safe);
        try (FileOutputStream out = new FileOutputStream(target)) {
            out.write(data);
        }
        MediaScannerConnection.scanFile(context,
                new String[]{target.getAbsolutePath()}, new String[]{mime}, null);
        return target.getAbsolutePath();
    }

    /** Shares bytes handed over by the web app (WebView bridge). */
    static Intent createBytesShareIntent(Context context, byte[] data, String extension,
                                         String mime, boolean whatsappOnly, String caption) throws IOException {
        File file = shareFile(context, extension);
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(data);
        }
        return createShareIntent(context, file, mime, whatsappOnly, caption);
    }

    private static String safeName(String name) {
        String cleaned = name == null ? "" : name.replaceAll("[^A-Za-z0-9._-]", "_");
        return cleaned.isEmpty() ? fileName("bin") : cleaned;
    }

    private static Intent createShareIntent(Context context, File file, String mime,
                                            boolean whatsappOnly, String caption) {
        Uri uri = ReceiptFileProvider.uriFor(context, file);
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType(mime);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.putExtra(Intent.EXTRA_TEXT, caption != null ? caption : "පුණ්‍යානුමෝදනා පත");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setClipData(android.content.ClipData.newUri(
                context.getContentResolver(), "පුණ්‍යානුමෝදනා පත", uri));

        if (whatsappOnly) {
            try {
                context.getPackageManager().getPackageInfo(WHATSAPP_PACKAGE, 0);
                intent.setPackage(WHATSAPP_PACKAGE);
            } catch (Exception ignored) {
                // WhatsApp is not installed; let the chooser decide.
            }
        }
        Intent chooser = Intent.createChooser(intent,
                whatsappOnly ? "WhatsApp හරහා බෙදාගන්න" : "බෙදාගන්න");
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return chooser;
    }

    private static File shareFile(Context context, String extension) throws IOException {
        File dir = new File(context.getCacheDir(), "share");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("තාවකාලික ෆෝල්ඩරය සෑදිය නොහැක");
        }
        String name = "Punyanumodana_share_" + System.currentTimeMillis() + "." + extension;
        File file = new File(dir, name);
        if (!file.createNewFile() && !file.exists()) {
            throw new IOException("ගොනුව සෑදිය නොහැක");
        }
        return file;
    }

    private static String fileName(String extension) {
        String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        return "Punyanumodana_" + stamp + "." + extension;
    }
}