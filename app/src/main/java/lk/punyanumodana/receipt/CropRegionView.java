package lk.punyanumodana.receipt;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

/** Drag the box or any of its four corners to place the paragraph exactly. */
final class CropRegionView extends View {

    private static final int NONE = 0;
    private static final int MOVE = 1;
    private static final int TOP_LEFT = 2;
    private static final int TOP_RIGHT = 3;
    private static final int BOTTOM_LEFT = 4;
    private static final int BOTTOM_RIGHT = 5;

    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG
            | Paint.FILTER_BITMAP_FLAG);
    private final Paint dimPaint = new Paint();
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF imageRect = new RectF();
    private final RectF boxRect = new RectF();
    private final RectF region = new RectF(TemplateManager.DEFAULT_REGION);
    private Bitmap bitmap;
    private int dragMode = NONE;
    private float lastX;
    private float lastY;

    CropRegionView(Context context) {
        super(context);
        dimPaint.setColor(0x99000000);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Ui.dp(context, 2.5f));
        borderPaint.setColor(Palette.GOLD);
        handlePaint.setStyle(Paint.Style.FILL);
        handlePaint.setColor(Palette.GOLD);
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(Ui.dp(context, 0.7f));
        gridPaint.setColor(0x66FFFFFF);
        setBackgroundColor(0xFF160B07);
    }

    void setBitmap(Bitmap bitmap) {
        this.bitmap = bitmap;
        invalidate();
    }

    void setRegion(RectF value) {
        region.set(TemplateManager.clamp(value));
        invalidate();
    }

    RectF getRegion() {
        return new RectF(region);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (bitmap == null || bitmap.isRecycled()) {
            return;
        }
        float padding = Ui.dp(getContext(), 10);
        float scale = Math.min((getWidth() - padding * 2) / bitmap.getWidth(),
                (getHeight() - padding * 2) / bitmap.getHeight());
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

        canvas.drawRect(imageRect.left, imageRect.top, imageRect.right, boxRect.top, dimPaint);
        canvas.drawRect(imageRect.left, boxRect.bottom, imageRect.right, imageRect.bottom, dimPaint);
        canvas.drawRect(imageRect.left, boxRect.top, boxRect.left, boxRect.bottom, dimPaint);
        canvas.drawRect(boxRect.right, boxRect.top, imageRect.right, boxRect.bottom, dimPaint);

        canvas.drawRect(boxRect, borderPaint);
        float thirdW = boxRect.width() / 3f;
        float thirdH = boxRect.height() / 3f;
        canvas.drawLine(boxRect.left + thirdW, boxRect.top, boxRect.left + thirdW,
                boxRect.bottom, gridPaint);
        canvas.drawLine(boxRect.left + thirdW * 2f, boxRect.top,
                boxRect.left + thirdW * 2f, boxRect.bottom, gridPaint);
        canvas.drawLine(boxRect.left, boxRect.top + thirdH, boxRect.right,
                boxRect.top + thirdH, gridPaint);
        canvas.drawLine(boxRect.left, boxRect.top + thirdH * 2f, boxRect.right,
                boxRect.top + thirdH * 2f, gridPaint);

        float radius = Ui.dp(getContext(), 8);
        canvas.drawCircle(boxRect.left, boxRect.top, radius, handlePaint);
        canvas.drawCircle(boxRect.right, boxRect.top, radius, handlePaint);
        canvas.drawCircle(boxRect.left, boxRect.bottom, radius, handlePaint);
        canvas.drawCircle(boxRect.right, boxRect.bottom, radius, handlePaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (bitmap == null || imageRect.isEmpty()) {
            return false;
        }
        float x = event.getX();
        float y = event.getY();
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragMode = findMode(x, y);
                lastX = x;
                lastY = y;
                return dragMode != NONE;
            case MotionEvent.ACTION_MOVE:
                if (dragMode == NONE) {
                    return false;
                }
                float dx = (x - lastX) / imageRect.width();
                float dy = (y - lastY) / imageRect.height();
                lastX = x;
                lastY = y;
                moveRegion(dx, dy);
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                dragMode = NONE;
                return true;
            default:
                return false;
        }
    }

    private int findMode(float x, float y) {
        float touch = Ui.dp(getContext(), 36);
        if (distance(x, y, boxRect.left, boxRect.top) <= touch) return TOP_LEFT;
        if (distance(x, y, boxRect.right, boxRect.top) <= touch) return TOP_RIGHT;
        if (distance(x, y, boxRect.left, boxRect.bottom) <= touch) return BOTTOM_LEFT;
        if (distance(x, y, boxRect.right, boxRect.bottom) <= touch) return BOTTOM_RIGHT;
        if (boxRect.contains(x, y)) return MOVE;
        return NONE;
    }

    private void moveRegion(float dx, float dy) {
        float minWidth = 0.18f;
        float minHeight = 0.07f;
        switch (dragMode) {
            case MOVE:
                float width = region.width();
                float height = region.height();
                region.offset(dx, dy);
                if (region.left < 0f) region.offset(-region.left, 0f);
                if (region.top < 0f) region.offset(0f, -region.top);
                if (region.right > 1f) region.offset(1f - region.right, 0f);
                if (region.bottom > 1f) region.offset(0f, 1f - region.bottom);
                break;
            case TOP_LEFT:
                region.left = Math.min(region.right - minWidth, Math.max(0f, region.left + dx));
                region.top = Math.min(region.bottom - minHeight, Math.max(0f, region.top + dy));
                break;
            case TOP_RIGHT:
                region.right = Math.max(region.left + minWidth, Math.min(1f, region.right + dx));
                region.top = Math.min(region.bottom - minHeight, Math.max(0f, region.top + dy));
                break;
            case BOTTOM_LEFT:
                region.left = Math.min(region.right - minWidth, Math.max(0f, region.left + dx));
                region.bottom = Math.max(region.top + minHeight, Math.min(1f, region.bottom + dy));
                break;
            case BOTTOM_RIGHT:
                region.right = Math.max(region.left + minWidth, Math.min(1f, region.right + dx));
                region.bottom = Math.max(region.top + minHeight, Math.min(1f, region.bottom + dy));
                break;
            default:
                break;
        }
    }

    private static float distance(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2;
        float dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
