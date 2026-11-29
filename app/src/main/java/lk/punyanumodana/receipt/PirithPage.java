package lk.punyanumodana.receipt;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.ArrayList;
import java.util.List;

/** Pirith Piyasa page: text, caption and bitmap layout. Mirrors web app/js/pirith.js. */
final class PirithPage {

    static final String URL = "https://punyanumodana-pirith-piyasa.vercel.app/";
    static final String TITLE = "පුණ්‍යානුමෝදනා පිරිත් පියස";
    static final String PARAGRAPH_ONE = "බුදුරජාණන් වහන්සේ විසින් දේශිත මහා බලගතු පිරිත් සජ්ඣායනා රාශියක් ඒකරාශී කරමින් නිමවා ඇති \"මෙම පුණ්‍යානුමෝදනා පිරිත් පියස\" වෙබ් අඩවියේ ඇති පිරිත් ඔබට ජීවිතයේ අවශ්‍ය ඕනෑම අවස්ථාවක ශ්‍රවණය කළ හැකිය.";
    static final String PARAGRAPH_TWO = "පිරිතේ සැබෑ අර්ථය හා වටිනාකම මැනවින් අවබෝධ කරගෙන, ශ්‍රද්ධාවෙන් යුතුව පිරිත් ශ්‍රවණය කරන ලෙස කාරුණිකව සිහිපත් කරමු.";
    static final String INSTRUCTION = "පුණ්‍යානුමෝදනා පිරිත් පියස වෙත පිවිසීමට පහත බොත්තම ක්ලික් කරන්න.";
    static final String THANKS = "🙏 තෙරුවන් සරණයි!";

    static final int WIDTH = 1240;
    static final int HEIGHT = 1754;
    private static final float BUTTON_LEFT = 240f;
    private static final float BUTTON_TOP = 1238f;
    private static final float BUTTON_RIGHT = 1000f;
    private static final float BUTTON_BOTTOM = 1352f;

    private static final int CREAM = 0xFFFFF9EE;
    private static final int CREAM_DEEP = 0xFFF7EDDA;
    private static final int MAROON = 0xFF64121F;
    private static final int MAROON_DARK = 0xFF3E0912;
    private static final int GOLD = 0xFFD5A021;
    private static final int GOLD_LIGHT = 0xFFF0D184;
    private static final int INK = 0xFF2D1A12;
    private static final int INK_SOFT = 0xFF6B5044;

    private PirithPage() {
    }

    /** Link area of the button as fractions of the page, from the top-left corner. */
    static RectF linkRect() {
        return new RectF(BUTTON_LEFT / WIDTH, BUTTON_TOP / HEIGHT,
                BUTTON_RIGHT / WIDTH, BUTTON_BOTTOM / HEIGHT);
    }

    static String honorific(boolean female) {
        return female ? "මහත්මියනි" : "මහත්මයාණෙනි";
    }

    static String greeting(String name, boolean female) {
        return "පින්වත් " + (name == null ? "" : name.trim()) + " " + honorific(female) + ",";
    }

    /** Share caption with the same text as the PDF page, ending with the web link. */
    static String caption(String name, boolean female) {
        return TITLE + "\n\n"
                + greeting(name, female) + "\n\n"
                + PARAGRAPH_ONE + "\n\n"
                + PARAGRAPH_TWO + "\n\n"
                + INSTRUCTION + "\n\n"
                + THANKS + "\n\n"
                + URL;
    }

    static Bitmap render(Context context, String name, boolean female) {
        Typeface regular = Fonts.regular(context);
        Typeface bold = Fonts.bold(context);
        Bitmap bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        float cx = WIDTH / 2f;
        float w = WIDTH;
        float h = HEIGHT;

        canvas.drawColor(CREAM);

        Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        glowPaint.setShader(new RadialGradient(cx, 720f, 760f,
                new int[]{0xEBFFFAEC, 0xEBFFFAEC, 0x8CF7EDDA, 0x00F7EDDA},
                new float[]{0f, 80f / 760f, (80f + 0.62f * 680f) / 760f, 1f},
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, 120, w, h, glowPaint);

        fill(canvas, MAROON, 0, 0, w, 118);
        fill(canvas, MAROON_DARK, 0, 0, w, 10);
        fill(canvas, GOLD, 0, 118, w, 122);
        fill(canvas, GOLD_LIGHT, 0, 126, w, 127.2f);
        fill(canvas, MAROON, 0, h - 66, w, h);
        fill(canvas, GOLD, 0, h - 70, w, h - 66);

        canvas.drawRect(30, 154, w - 30, h - 92, stroke(0x3864121F, 2f));
        canvas.drawRect(40, 164, w - 40, h - 102, stroke(0xD1D5A021, 1.4f));
        drawCornerFlourish(canvas, 54, 178, 1, 1);
        drawCornerFlourish(canvas, w - 54, 178, -1, 1);
        drawCornerFlourish(canvas, 54, h - 94, 1, -1);
        drawCornerFlourish(canvas, w - 54, h - 94, -1, -1);

        Paint medallionShadow = new Paint(Paint.ANTI_ALIAS_FLAG);
        medallionShadow.setColor(CREAM_DEEP);
        medallionShadow.setShadowLayer(13f, 0f, 0f, 0x2E3E0912);
        canvas.drawCircle(cx, 188f, 84f, medallionShadow);
        canvas.drawCircle(cx, 188f, 84f, stroke(GOLD, 3f));
        canvas.drawCircle(cx, 188f, 73f, stroke(0x80D5A021, 1.5f));
        drawLotus(canvas, cx, 188f, 52f, MAROON, GOLD);
        drawWheel(canvas, cx, 188f, 35f, GOLD_LIGHT);

        drawCentered(canvas, TITLE, cx, 344f, bold, 67f, MAROON_DARK);
        drawCentered(canvas, "පිරිත් ශ්‍රවණය · සිත් සැනසුම · තෙරුවන් සරණයි",
                cx, 398f, regular, 25f, INK_SOFT);
        canvas.drawLine(cx - 160f, 428f, cx + 160f, 428f, stroke(GOLD, 2f));
        fillCircle(canvas, cx, 428f, 5f, GOLD);

        drawCentered(canvas, greeting(name, female), cx, 500f, bold, 38f, MAROON);

        float bodyWidth = w - 280f;
        int bodySize = 33;
        Block one = layout(PARAGRAPH_ONE, bodySize, bodyWidth, regular);
        Block two = layout(PARAGRAPH_TWO, bodySize, bodyWidth, regular);
        Block instruction = layout(INSTRUCTION, bodySize, bodyWidth - 40f, regular);
        float blockGap = 34f;
        float available = BUTTON_TOP - 552f - 42f;
        while (bodySize > 25
                && one.height() + two.height() + instruction.height() + blockGap * 2f > available) {
            bodySize -= 1;
            one = layout(PARAGRAPH_ONE, bodySize, bodyWidth, regular);
            two = layout(PARAGRAPH_TWO, bodySize, bodyWidth, regular);
            instruction = layout(INSTRUCTION, bodySize, bodyWidth - 40f, regular);
        }
        float y = 548f;
        drawBlock(canvas, one, cx, y, regular, INK);
        y += one.height() + blockGap;
        drawBlock(canvas, two, cx, y, regular, INK);
        y += two.height() + blockGap;
        drawBlock(canvas, instruction, cx, y, regular, MAROON);

        Paint buttonShadow = new Paint(Paint.ANTI_ALIAS_FLAG);
        buttonShadow.setShadowLayer(12f, 0f, 10f, 0x3D3E0912);
        buttonShadow.setShader(new LinearGradient(BUTTON_LEFT, BUTTON_TOP, BUTTON_RIGHT, BUTTON_BOTTOM,
                new int[]{MAROON_DARK, MAROON, 0xFF7A1C2A},
                new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(BUTTON_LEFT, BUTTON_TOP, BUTTON_RIGHT, BUTTON_BOTTOM),
                26f, 26f, buttonShadow);
        canvas.drawRoundRect(new RectF(BUTTON_LEFT + 5f, BUTTON_TOP + 5f,
                        BUTTON_RIGHT - 5f, BUTTON_BOTTOM - 5f),
                22f, 22f, stroke(GOLD_LIGHT, 3f));
        drawCentered(canvas, "පිරිත් පියස වෙත පිවිසෙන්න  ›", cx, BUTTON_TOP + 76f,
                bold, 35f, CREAM);
        drawCentered(canvas, URL, cx, BUTTON_BOTTOM + 52f, regular, 23f, MAROON);

        drawCentered(canvas, THANKS, cx, 1516f, bold, 33f, MAROON_DARK);
        drawCentered(canvas, "සාධු! සාධු!! සාධු!!!", cx, 1570f, regular, 24f, INK_SOFT);
        drawCentered(canvas, "පුණ්‍යානුමෝදනා පත · පිරිත් පියස", cx, h - 28f, regular, 19f, GOLD_LIGHT);
        return bitmap;
    }

    private static final class Block {
        final List<String> lines;
        final float size;
        final int lineHeight;

        Block(List<String> lines, float size, int lineHeight) {
            this.lines = lines;
            this.size = size;
            this.lineHeight = lineHeight;
        }

        float height() {
            return lines.size() * lineHeight;
        }
    }

    private static Block layout(String text, float size, float maxWidth, Typeface face) {
        Paint paint = textPaint(face, size, INK);
        return new Block(wrap(paint, text, maxWidth), size, Math.round(size * 1.58f));
    }

    private static List<String> wrap(Paint paint, String text, float maxWidth) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.trim().split("\\s+")) {
            if (word.isEmpty()) {
                continue;
            }
            String next = line.isEmpty() ? word : line + " " + word;
            if (line.isEmpty() || paint.measureText(next) <= maxWidth) {
                line = next;
            } else {
                lines.add(line);
                line = word;
            }
        }
        if (!line.isEmpty()) {
            lines.add(line);
        }
        return lines;
    }

    private static void drawBlock(Canvas canvas, Block block, float cx, float y,
                                  Typeface face, int color) {
        Paint paint = textPaint(face, block.size, color);
        paint.setTextAlign(Paint.Align.CENTER);
        float baseline = y + block.size;
        for (String line : block.lines) {
            canvas.drawText(line, cx, baseline, paint);
            baseline += block.lineHeight;
        }
    }

    private static void drawCentered(Canvas canvas, String text, float cx, float y,
                                     Typeface face, float size, int color) {
        Paint paint = textPaint(face, size, color);
        paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(text, cx, y, paint);
    }

    private static Paint textPaint(Typeface face, float size, int color) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTypeface(face);
        paint.setTextSize(size);
        paint.setColor(color);
        return paint;
    }

    private static void fill(Canvas canvas, int color, float left, float top,
                             float right, float bottom) {
        Paint paint = new Paint();
        paint.setColor(color);
        canvas.drawRect(left, top, right, bottom, paint);
    }

    private static void fillCircle(Canvas canvas, float cx, float cy, float radius, int color) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        canvas.drawCircle(cx, cy, radius, paint);
    }

    private static Paint stroke(int color, float width) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        paint.setStrokeWidth(width);
        return paint;
    }

    private static void drawCornerFlourish(Canvas canvas, float x, float y,
                                           float flipX, float flipY) {
        canvas.save();
        canvas.translate(x, y);
        canvas.scale(flipX, flipY);
        Paint paint = stroke(0xDBD5A021, 3f);
        Path outer = new Path();
        outer.moveTo(0, 58);
        outer.quadTo(0, 0, 58, 0);
        canvas.drawPath(outer, paint);
        Path inner = new Path();
        inner.moveTo(18, 58);
        inner.quadTo(18, 18, 58, 18);
        canvas.drawPath(inner, paint);
        fillCircle(canvas, 27f, 27f, 5f, 0xE6D5A021);
        canvas.restore();
    }

    private static void drawLotus(Canvas canvas, float cx, float cy, float radius,
                                  int petalColor, int centerColor) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < 12; i++) {
            canvas.save();
            canvas.translate(cx, cy);
            canvas.rotate(360f * i / 12f);
            Path petal = new Path();
            petal.moveTo(0, 0);
            petal.cubicTo(-radius * 0.58f, -radius * 0.34f, -radius * 0.3f, -radius,
                    0, -radius * 1.18f);
            petal.cubicTo(radius * 0.3f, -radius, radius * 0.58f, -radius * 0.34f, 0, 0);
            petal.close();
            boolean even = i % 2 == 0;
            paint.setColor(even ? petalColor : centerColor);
            paint.setAlpha(even ? 240 : 140);
            canvas.drawPath(petal, paint);
            canvas.restore();
        }
        fillCircle(canvas, cx, cy, radius * 0.24f, centerColor);
    }

    private static void drawWheel(Canvas canvas, float cx, float cy, float radius, int color) {
        Paint paint = stroke(color, 3.5f);
        canvas.save();
        canvas.translate(cx, cy);
        canvas.drawCircle(0, 0, radius, paint);
        paint.setStrokeWidth(2.2f);
        canvas.drawCircle(0, 0, radius * 0.78f, paint);
        for (int i = 0; i < 8; i++) {
            canvas.save();
            canvas.rotate(360f * i / 8f);
            canvas.drawLine(0, -radius * 0.12f, 0, -radius * 0.76f, paint);
            canvas.restore();
        }
        fillCircle(canvas, 0, 0, radius * 0.11f, color);
        canvas.restore();
    }
}
