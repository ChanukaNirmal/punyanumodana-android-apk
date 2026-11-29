package lk.punyanumodana.receipt;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Draws the current template and a visible guide over the chosen text area. */
final class TemplatePreviewView extends View {

    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG
            | Paint.FILTER_BITMAP_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tagTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF imageRect = new RectF();
    private final RectF boxRect = new RectF();
    private Bitmap bitmap;
    private RectF region = new RectF(TemplateManager.DEFAULT_REGION);

    TemplatePreviewView(Context context) {
        super(context);
        fillPaint.setColor(Palette.withAlpha(Palette.GOLD, 40));
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Ui.dp(context, 2));
        borderPaint.setColor(Palette.GOLD);
        borderPaint.setPathEffect(new DashPathEffect(
                new float[]{Ui.dp(context, 7), Ui.dp(context, 5)}, 0));
        tagTextPaint.setColor(Palette.WHITE);
        tagTextPaint.setTextSize(Ui.dp(context, 11));
        tagTextPaint.setTypeface(Fonts.bold(context));
        setBackgroundColor(Palette.CREAM_DARK);
    }

    void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
        invalidate();
    }

    void setRegion(RectF region) {
        this.region = new RectF(region);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (bitmap == null || bitmap.isRecycled()) {
            return;
        }
        float padding = Ui.dp(getContext(), 8);
        float availableWidth = getWidth() - padding * 2;
        float availableHeight = getHeight() - padding * 2;
        float scale = Math.min(availableWidth / bitmap.getWidth(),
                availableHeight / bitmap.getHeight());
        float width = bitmap.getWidth() * scale;
        float height = bitmap.getHeight() * scale;
        float left = (getWidth() - width) / 2f;
        float top = (getHeight() - height) / 2f;
        imageRect.set(left, top, left + width, top + height);
        canvas.drawBitmap(bitmap, null, imageRect, bitmapPaint);

        boxRect.set(
                imageRect.left + region.left * imageRect.width(),
                imageRect.top + region.top * imageRect.height(),
                imageRect.left + region.right * imageRect.width(),
                imageRect.top + region.bottom * imageRect.height());
        canvas.drawRect(boxRect, fillPaint);
        canvas.drawRect(boxRect, borderPaint);

        float tagWidth = tagTextPaint.measureText("පෙළ ස්ථානය") + Ui.dp(getContext(), 12);
        float tagHeight = Ui.dp(getContext(), 20);
        float tagTop = Math.max(imageRect.top, boxRect.top - tagHeight - Ui.dp(getContext(), 3));
        RectF tag = new RectF(boxRect.left, tagTop, boxRect.left + tagWidth, tagTop + tagHeight);
        fillPaint.setColor(Palette.MAROON);
        canvas.drawRoundRect(tag, Ui.dp(getContext(), 5), Ui.dp(getContext(), 5), fillPaint);
        fillPaint.setColor(Palette.withAlpha(Palette.GOLD, 40));
        canvas.drawText("පෙළ ස්ථානය", tag.left + Ui.dp(getContext(), 6),
                tag.centerY() + Ui.dp(getContext(), 4), tagTextPaint);
    }
}
