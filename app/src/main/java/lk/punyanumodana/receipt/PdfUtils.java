package lk.punyanumodana.receipt;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.pdf.PdfDocument;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Writes print-friendly A4 receipt PDFs, optionally with the Pirith Piyasa link page. */
final class PdfUtils {

    static final int A4_WIDTH = 595;
    static final int A4_HEIGHT = 842;
    private static final float MARGIN = 16f;

    private PdfUtils() {
    }

    /** Receipt only when {@code pirithPage} is null, otherwise receipt followed by the Pirith page. */
    static void write(Bitmap receipt, Bitmap pirithPage, OutputStream outputStream)
            throws IOException {
        if (pirithPage == null) {
            writeA4Pdf(receipt, outputStream);
        } else {
            writeA4PdfWithPirith(receipt, pirithPage, outputStream);
        }
    }

    static void writeA4Pdf(Bitmap bitmap, OutputStream outputStream) throws IOException {
        PdfDocument document = new PdfDocument();
        try {
            PdfDocument.PageInfo pageInfo =
                    new PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, 1).create();
            PdfDocument.Page page = document.startPage(pageInfo);
            Canvas canvas = page.getCanvas();
            canvas.drawColor(Color.WHITE);

            float availableWidth = A4_WIDTH - MARGIN * 2f;
            float availableHeight = A4_HEIGHT - MARGIN * 2f;
            float scale = Math.min(availableWidth / bitmap.getWidth(),
                    availableHeight / bitmap.getHeight());
            float drawWidth = bitmap.getWidth() * scale;
            float drawHeight = bitmap.getHeight() * scale;
            float left = (A4_WIDTH - drawWidth) / 2f;
            float top = (A4_HEIGHT - drawHeight) / 2f;
            RectF destination = new RectF(left, top, left + drawWidth, top + drawHeight);

            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(bitmap, null, destination, paint);
            document.finishPage(page);

            document.writeTo(outputStream);
        } finally {
            document.close();
        }
    }

    /**
     * Two-page PDF built from JPEG images, because PdfDocument cannot add link annotations.
     * Page 2's button opens {@link PirithPage#URL}.
     */
    static void writeA4PdfWithPirith(Bitmap receipt, Bitmap pirithPage, OutputStream outputStream)
            throws IOException {
        byte[] receiptJpeg = jpeg(receipt);
        byte[] pirithJpeg = jpeg(pirithPage);
        float[] receiptBox = fit(receipt.getWidth(), receipt.getHeight());
        float[] pirithBox = fit(pirithPage.getWidth(), pirithPage.getHeight());

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int[] offsets = new int[10];
        write(buffer, "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n");
        offsets[1] = buffer.size();
        write(buffer, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        offsets[2] = buffer.size();
        write(buffer, "2 0 obj\n<< /Type /Pages /Kids [3 0 R 6 0 R] /Count 2 >>\nendobj\n");
        writePage(buffer, offsets, 3, 4, 5, 0, receiptJpeg,
                receipt.getWidth(), receipt.getHeight(), receiptBox, null);
        writePage(buffer, offsets, 6, 7, 8, 9, pirithJpeg,
                pirithPage.getWidth(), pirithPage.getHeight(), pirithBox, PirithPage.linkRect());

        int xrefOffset = buffer.size();
        write(buffer, "xref\n0 10\n0000000000 65535 f \n");
        for (int n = 1; n <= 9; n++) {
            write(buffer, String.format(Locale.US, "%010d 00000 n \n", offsets[n]));
        }
        write(buffer, "trailer\n<< /Size 10 /Root 1 0 R >>\nstartxref\n"
                + xrefOffset + "\n%%EOF\n");
        buffer.writeTo(outputStream);
    }

    private static void writePage(ByteArrayOutputStream buffer, int[] offsets, int page,
                                  int image, int content, int annot, byte[] jpeg,
                                  int imageWidth, int imageHeight, float[] box,
                                  RectF link) throws IOException {
        float x = box[0];
        float y = box[1];
        float w = box[2];
        float h = box[3];

        offsets[page] = buffer.size();
        String annots = annot > 0 ? " /Annots [" + annot + " 0 R]" : "";
        write(buffer, page + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 "
                + A4_WIDTH + " " + A4_HEIGHT + "] /Resources << /XObject << /Im" + image + " "
                + image + " 0 R >> >> /Contents " + content + " 0 R" + annots + " >>\nendobj\n");

        offsets[image] = buffer.size();
        write(buffer, image + " 0 obj\n<< /Type /XObject /Subtype /Image /Width " + imageWidth
                + " /Height " + imageHeight + " /ColorSpace /DeviceRGB /BitsPerComponent 8"
                + " /Filter /DCTDecode /Length " + jpeg.length + " >>\nstream\n");
        buffer.write(jpeg);
        write(buffer, "\nendstream\nendobj\n");

        byte[] drawing = String.format(Locale.US,
                "q\n%.3f 0 0 %.3f %.3f %.3f cm\n/Im%d Do\nQ\n", w, h, x, y, image)
                .getBytes(StandardCharsets.ISO_8859_1);
        offsets[content] = buffer.size();
        write(buffer, content + " 0 obj\n<< /Length " + drawing.length + " >>\nstream\n");
        buffer.write(drawing);
        write(buffer, "endstream\nendobj\n");

        if (annot > 0 && link != null) {
            float left = x + link.left * w;
            float right = x + link.right * w;
            float bottom = y + (1f - link.bottom) * h;
            float top = y + (1f - link.top) * h;
            offsets[annot] = buffer.size();
            write(buffer, String.format(Locale.US,
                    "%d 0 obj\n<< /Type /Annot /Subtype /Link /Rect [%.3f %.3f %.3f %.3f]"
                            + " /Border [0 0 0] /A << /S /URI /URI (%s) >> >>\nendobj\n",
                    annot, left, bottom, right, escapePdfString(PirithPage.URL)));
        }
    }

    /** Fits an image inside the A4 margins, centred. Returns {x, y, width, height} in points. */
    private static float[] fit(int width, int height) {
        float scale = Math.min((A4_WIDTH - MARGIN * 2f) / width,
                (A4_HEIGHT - MARGIN * 2f) / height);
        float drawWidth = width * scale;
        float drawHeight = height * scale;
        return new float[]{
                (A4_WIDTH - drawWidth) / 2f,
                (A4_HEIGHT - drawHeight) / 2f,
                drawWidth,
                drawHeight
        };
    }

    /** Encodes the bitmap as an opaque JPEG; transparent pixels are flattened onto white. */
    private static byte[] jpeg(Bitmap bitmap) {
        Bitmap flat = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(),
                Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(flat);
            canvas.drawColor(Color.WHITE);
            canvas.drawBitmap(bitmap, 0f, 0f, null);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            flat.compress(Bitmap.CompressFormat.JPEG, 95, out);
            return out.toByteArray();
        } finally {
            flat.recycle();
        }
    }

    private static String escapePdfString(String value) {
        return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static void write(ByteArrayOutputStream buffer, String text) {
        byte[] bytes = text.getBytes(StandardCharsets.ISO_8859_1);
        buffer.write(bytes, 0, bytes.length);
    }
}
