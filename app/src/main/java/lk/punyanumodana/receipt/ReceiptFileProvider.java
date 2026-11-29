package lk.punyanumodana.receipt;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.webkit.MimeTypeMap;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

/**
 * Small FileProvider replacement (the project intentionally has no AndroidX
 * dependency). Only read-only files under this app's private roots are exposed.
 */
public class ReceiptFileProvider extends ContentProvider {

    private static final String AUTHORITY_SUFFIX = ".files";

    static Uri uriFor(Context context, File file) {
        String encoded = Base64.encodeToString(
                file.getAbsolutePath().getBytes(java.nio.charset.StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
        return Uri.parse("content://" + context.getPackageName()
                + AUTHORITY_SUFFIX + "/" + encoded);
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        File file = resolve(uri);
        if (file == null) {
            return null;
        }
        String[] columns = projection != null ? projection
                : new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        MatrixCursor cursor = new MatrixCursor(columns, 1);
        Object[] row = new Object[columns.length];
        for (int i = 0; i < columns.length; i++) {
            if (OpenableColumns.DISPLAY_NAME.equals(columns[i])) {
                row[i] = file.getName();
            } else if (OpenableColumns.SIZE.equals(columns[i])) {
                row[i] = file.length();
            } else {
                row[i] = null;
            }
        }
        cursor.addRow(row);
        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        File file = resolve(uri);
        if (file == null) {
            return null;
        }
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        String extension = dot >= 0 ? name.substring(dot + 1) : "";
        String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        return mime == null ? "application/octet-stream" : mime;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection,
                      String[] selectionArgs) {
        return 0;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode)
            throws FileNotFoundException {
        File file = resolve(uri);
        if (file == null || !file.isFile()) {
            throw new FileNotFoundException("Not a shared receipt file");
        }
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    private File resolve(Uri uri) {
        String segment = uri.getLastPathSegment();
        if (segment == null || getContext() == null) {
            return null;
        }
        try {
            byte[] decoded = Base64.decode(segment, Base64.URL_SAFE | Base64.NO_PADDING);
            String path = new String(decoded, java.nio.charset.StandardCharsets.UTF_8);
            File file = new File(path).getCanonicalFile();
            Context context = getContext();
            List<File> roots = new ArrayList<>();
            roots.add(context.getCacheDir().getCanonicalFile());
            roots.add(context.getFilesDir().getCanonicalFile());
            File external = context.getExternalFilesDir(null);
            if (external != null) {
                roots.add(external.getCanonicalFile());
            }
            File externalCache = context.getExternalCacheDir();
            if (externalCache != null) {
                roots.add(externalCache.getCanonicalFile());
            }
            for (File root : roots) {
                String rootPath = root.getAbsolutePath() + File.separator;
                if (file.getAbsolutePath().startsWith(rootPath)) {
                    return file;
                }
            }
        } catch (Exception ignored) {
            // Fall through to null.
        }
        return null;
    }
}
