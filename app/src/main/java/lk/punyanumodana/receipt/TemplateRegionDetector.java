package lk.punyanumodana.receipt;

import android.graphics.Bitmap;
import android.graphics.RectF;

/** Finds the largest pale rectangular writing area in an uploaded poster. */
final class TemplateRegionDetector {

    private TemplateRegionDetector() {
    }

    static RectF detect(Bitmap source) {
        if (source == null || source.getWidth() < 20 || source.getHeight() < 20) {
            return new RectF(TemplateManager.DEFAULT_REGION);
        }
        int targetWidth = 360;
        float scale = targetWidth / (float) source.getWidth();
        int width = targetWidth;
        int height = Math.max(1, Math.round(source.getHeight() * scale));
        Bitmap small = Bitmap.createScaledBitmap(source, width, height, true);
        int[] pixels = new int[width * height];
        small.getPixels(pixels, 0, width, 0, 0, width, height);
        if (small != source) {
            small.recycle();
        }

        boolean[] pale = new boolean[pixels.length];
        for (int i = 0; i < pixels.length; i++) {
            int color = pixels[i];
            int r = (color >>> 16) & 0xFF;
            int g = (color >>> 8) & 0xFF;
            int b = color & 0xFF;
            int max = Math.max(r, Math.max(g, b));
            int min = Math.min(r, Math.min(g, b));
            pale[i] = r >= 198 && g >= 194 && b >= 180 && (max - min) <= 58;
        }

        boolean[] visited = new boolean[pixels.length];
        int[] queue = new int[pixels.length];
        int bestArea = 0;
        RectF best = null;
        int minArea = Math.round(pixels.length * 0.018f);

        for (int start = 0; start < pixels.length; start++) {
            if (!pale[start] || visited[start]) {
                continue;
            }
            int head = 0;
            int tail = 0;
            queue[tail++] = start;
            visited[start] = true;
            int count = 0;
            int minX = width;
            int maxX = 0;
            int minY = height;
            int maxY = 0;
            while (head < tail) {
                int index = queue[head++];
                int x = index % width;
                int y = index / width;
                count++;
                if (x < minX) minX = x;
                if (x > maxX) maxX = x;
                if (y < minY) minY = y;
                if (y > maxY) maxY = y;
                if (x > 0) {
                    int n = index - 1;
                    if (pale[n] && !visited[n]) {
                        visited[n] = true;
                        queue[tail++] = n;
                    }
                }
                if (x + 1 < width) {
                    int n = index + 1;
                    if (pale[n] && !visited[n]) {
                        visited[n] = true;
                        queue[tail++] = n;
                    }
                }
                if (y > 0) {
                    int n = index - width;
                    if (pale[n] && !visited[n]) {
                        visited[n] = true;
                        queue[tail++] = n;
                    }
                }
                if (y + 1 < height) {
                    int n = index + width;
                    if (pale[n] && !visited[n]) {
                        visited[n] = true;
                        queue[tail++] = n;
                    }
                }
            }
            int boxWidth = maxX - minX + 1;
            int boxHeight = maxY - minY + 1;
            boolean usable = count >= minArea
                    && boxWidth >= width * 0.30f
                    && boxHeight >= height * 0.12f;
            if (usable && count > bestArea) {
                bestArea = count;
                best = new RectF(
                        minX / (float) width,
                        minY / (float) height,
                        (maxX + 1) / (float) width,
                        (maxY + 1) / (float) height);
            }
        }

        if (best == null) {
            return new RectF(TemplateManager.DEFAULT_REGION);
        }
        float insetX = Math.max(0.012f, best.width() * 0.035f);
        float insetY = Math.max(0.018f, best.height() * 0.045f);
        RectF result = new RectF(
                clamp(best.left + insetX, 0f, 0.95f),
                clamp(best.top + insetY, 0f, 0.95f),
                clamp(best.right - insetX, 0.05f, 1f),
                clamp(best.bottom - insetY, 0.05f, 1f));
        if (result.width() < 0.25f || result.height() < 0.08f) {
            return new RectF(TemplateManager.DEFAULT_REGION);
        }
        return result;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}