package lk.punyanumodana.receipt;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;

/**
 * Renders the paragraph inside the normalised template region. The font size is
 * fitted to the region so the text never runs past the placeholder border.
 */
final class ReceiptRenderer {

    private static final int TEXT_DARK = 0xFF4A2110;
    private static final int TEXT_LIGHT = 0xFFFFF8E8;
    private static final int MIN_TEXT_SIZE = 28;

    private ReceiptRenderer() {
    }

    static Bitmap render(Context context, Bitmap template, RectF normalizedRegion,
                         String receiptText) {
        Bitmap output = template.copy(Bitmap.Config.ARGB_8888, true);
        if (output == null) {
            throw new IllegalStateException("Template bitmap could not be copied");
        }
        RectF box = new RectF(
                normalizedRegion.left * output.getWidth(),
                normalizedRegion.top * output.getHeight(),
                normalizedRegion.right * output.getWidth(),
                normalizedRegion.bottom * output.getHeight());
        if (box.width() < 40 || box.height() < 40) {
            output.recycle();
            throw new IllegalArgumentException("පෙළ ස්ථානය කුඩා වැඩියි");
        }

        TextPaint paint = new TextPaint(TextPaint.ANTI_ALIAS_FLAG
                | TextPaint.SUBPIXEL_TEXT_FLAG);
        paint.setTypeface(Fonts.regular(context));
        paint.setColor(averageLuminance(output, box) > 145 ? TEXT_DARK : TEXT_LIGHT);
        paint.setElegantTextHeight(true);

        int maxSize = Math.min(140, Math.min(
                Math.round(box.width() * 0.088f),
                Math.round(box.height() * 0.23f)));
        maxSize = Math.max(maxSize, MIN_TEXT_SIZE);
        StaticLayout best = null;
        int bestSize = -1;
        int low = MIN_TEXT_SIZE;
        int high = maxSize;
        while (low <= high) {
            int mid = (low + high) / 2;
            StaticLayout layout = buildLayout(receiptText, paint, mid, box.width());
            if (layout.getHeight() <= box.height()) {
                best = layout;
                bestSize = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        if (best == null) {
            output.recycle();
            throw new IllegalArgumentException(
                    "පෙළ දිග වැඩියි. කරුණාකර අතිරේක පණිවිඩය කෙටි කරන්න.");
        }

        paint.setTextSize(bestSize);
        Canvas canvas = new Canvas(output);
        float y = box.top + (box.height() - best.getHeight()) / 2f;
        canvas.save();
        canvas.clipRect(box);
        canvas.translate(box.left, y);
        best.draw(canvas);
        canvas.restore();
        return output;
    }

    private static StaticLayout buildLayout(String text, TextPaint paint, int textSize,
                                            float width) {
        paint.setTextSize(textSize);
        return StaticLayout.Builder
                .obtain(text, 0, text.length(), paint, Math.max(1, Math.round(width)))
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setIncludePad(false)
                .setLineSpacing(0f, 1.14f)
                .setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY)
                .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE)
                .build();
    }

    private static int averageLuminance(Bitmap bitmap, RectF box) {
        int left = Math.max(0, (int) box.left);
        int top = Math.max(0, (int) box.top);
        int right = Math.min(bitmap.getWidth(), (int) box.right);
        int bottom = Math.min(bitmap.getHeight(), (int) box.bottom);
        if (right <= left || bottom <= top) {
            return 255;
        }
        long total = 0;
        int count = 0;
        int stepX = Math.max(1, (right - left) / 40);
        int stepY = Math.max(1, (bottom - top) / 40);
        for (int y = top; y < bottom; y += stepY) {
            for (int x = left; x < right; x += stepX) {
                int color = bitmap.getPixel(x, y);
                int r = (color >>> 16) & 0xFF;
                int g = (color >>> 8) & 0xFF;
                int b = color & 0xFF;
                total += (r * 299 + g * 587 + b * 114) / 1000;
                count++;
            }
        }
        return count == 0 ? 255 : (int) (total / count);
    }
}