package lk.punyanumodana.receipt;

import android.content.Context;
import android.graphics.Typeface;

/** Loads the bundled Noto Serif Sinhala face. */
final class Fonts {
    private static Typeface regular;
    private static Typeface bold;

    private Fonts() {
    }

    static synchronized Typeface regular(Context context) {
        if (regular == null) {
            try {
                regular = Typeface.createFromAsset(context.getAssets(),
                        "fonts/NotoSerifSinhala.ttf");
            } catch (Exception ex) {
                regular = Typeface.SERIF;
            }
        }
        return regular;
    }

    static synchronized Typeface bold(Context context) {
        if (bold == null) {
            bold = Typeface.create(regular(context), Typeface.BOLD);
        }
        return bold;
    }
}
