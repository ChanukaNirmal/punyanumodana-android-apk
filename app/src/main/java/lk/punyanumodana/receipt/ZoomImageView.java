package lk.punyanumodana.receipt;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

/** Lightweight pinch/pan receipt preview (no third-party dependency). */
final class ZoomImageView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Matrix matrix = new Matrix();
    private final ScaleGestureDetector scaleDetector;
    private final GestureDetector gestureDetector;
    private Bitmap bitmap;
    private float baseScale = 1f;

    ZoomImageView(Context context) {
        super(context);
        scaleDetector = new ScaleGestureDetector(context,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {
                        if (bitmap == null) {
                            return false;
                        }
                        float factor = detector.getScaleFactor();
                        float current = currentScale();
                        if (current * factor < baseScale * 0.9f
                                || current * factor > baseScale * 8f) {
                            return true;
                        }
                        matrix.postScale(factor, factor,
                                detector.getFocusX(), detector.getFocusY());
                        clamp();
                        invalidate();
                        return true;
                    }
                });
        gestureDetector = new GestureDetector(context,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onScroll(MotionEvent e1, MotionEvent e2,
                                            float distanceX, float distanceY) {
                        if (bitmap == null) {
                            return false;
                        }
                        matrix.postTranslate(-distanceX, -distanceY);
                        clamp();
                        invalidate();
                        return true;
                    }

                    @Override
                    public boolean onDoubleTap(MotionEvent e) {
                        if (bitmap == null) {
                            return false;
                        }
                        if (currentScale() > baseScale * 1.5f) {
                            reset();
                        } else {
                            matrix.postScale(2.5f, 2.5f, e.getX(), e.getY());
                            clamp();
                            invalidate();
                        }
                        return true;
                    }
                });
        setBackgroundColor(Palette.CREAM_DARK);
    }

    void setBitmap(Bitmap value) {
        bitmap = value;
        post(this::reset);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        reset();
    }

    private void reset() {
        if (bitmap == null || getWidth() == 0 || getHeight() == 0) {
            return;
        }
        float scale = Math.min(getWidth() / (float) bitmap.getWidth(),
                getHeight() / (float) bitmap.getHeight());
        baseScale = scale;
        matrix.reset();
        matrix.postScale(scale, scale);
        matrix.postTranslate((getWidth() - bitmap.getWidth() * scale) / 2f,
                (getHeight() - bitmap.getHeight() * scale) / 2f);
        invalidate();
    }

    private float currentScale() {
        float[] values = new float[9];
        matrix.getValues(values);
        return values[Matrix.MSCALE_X];
    }

    private void clamp() {
        if (bitmap == null) {
            return;
        }
        RectF rect = new RectF(0, 0, bitmap.getWidth(), bitmap.getHeight());
        matrix.mapRect(rect);
        float dx = 0f;
        float dy = 0f;
        if (rect.width() <= getWidth()) {
            dx = getWidth() / 2f - rect.centerX();
        } else if (rect.left > 0) {
            dx = -rect.left;
        } else if (rect.right < getWidth()) {
            dx = getWidth() - rect.right;
        }
        if (rect.height() <= getHeight()) {
            dy = getHeight() / 2f - rect.centerY();
        } else if (rect.top > 0) {
            dy = -rect.top;
        } else if (rect.bottom < getHeight()) {
            dy = getHeight() - rect.bottom;
        }
        if (dx != 0f || dy != 0f) {
            matrix.postTranslate(dx, dy);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (bitmap != null && !bitmap.isRecycled()) {
            canvas.drawBitmap(bitmap, matrix, paint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (bitmap == null) {
            return false;
        }
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);
        return true;
    }
}
