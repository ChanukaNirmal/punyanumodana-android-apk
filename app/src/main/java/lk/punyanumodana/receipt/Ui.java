package lk.punyanumodana.receipt;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

/** Programmatic UI kit: one place for the app's Sinhala typography and colors. */
final class Ui {

    private Ui() {
    }

    static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    static int sp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, value, context.getResources().getDisplayMetrics()));
    }

    static TextView text(Context context, String value, float sizeSp, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        view.setTypeface(bold ? Fonts.bold(context) : Fonts.regular(context));
        view.setLineSpacing(dp(context, 2), 1.07f);
        view.setIncludeFontPadding(false);
        return view;
    }

    static TextView title(Context context, String value, float sizeSp, int color) {
        return text(context, value, sizeSp, color, true);
    }

    static TextView body(Context context, String value) {
        return text(context, value, 15f, Palette.INK, false);
    }

    static TextView small(Context context, String value) {
        return text(context, value, 13f, Palette.INK_SOFT, false);
    }

    static TextView label(Context context, String value) {
        TextView view = text(context, value, 14f, Palette.MAROON, true);
        view.setPadding(0, 0, 0, dp(context, 6));
        return view;
    }

    static TextView badge(Context context, String value, int color) {
        TextView view = text(context, value, 12f, color, true);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 4));
        view.setBackground(roundRect(context, Palette.withAlpha(color, 24), 20f,
                Palette.withAlpha(color, 80), 1f));
        return view;
    }

    static View divider(Context context) {
        View view = new View(context);
        view.setBackgroundColor(Palette.LINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 0.7f)));
        lp.topMargin = dp(context, 12);
        lp.bottomMargin = dp(context, 12);
        view.setLayoutParams(lp);
        return view;
    }

    static LinearLayout vertical(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    static LinearLayout horizontal(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    static LinearLayout card(Context context) {
        LinearLayout card = vertical(context);
        card.setPadding(dp(context, 18), dp(context, 18), dp(context, 18), dp(context, 18));
        card.setBackground(roundRect(context, Palette.WHITE, 18f, Palette.LINE, 1f));
        card.setElevation(dp(context, 2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(context, 14);
        card.setLayoutParams(lp);
        return card;
    }

    static LinearLayout header(Context context, String heading, String subheading) {
        LinearLayout header = vertical(context);
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{Palette.MAROON_DARK, Palette.MAROON, Palette.MAROON_LIGHT});
        header.setBackground(bg);
        header.setPadding(dp(context, 22), dp(context, 22), dp(context, 22), dp(context, 22));

        TextView title = title(context, heading, 24f, Palette.WHITE);
        header.addView(title);

        if (!TextUtils.isEmpty(subheading)) {
            TextView sub = text(context, subheading, 13f, Palette.GOLD_LIGHT, false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(context, 6);
            header.addView(sub, lp);
        }

        View rule = new View(context);
        rule.setBackgroundColor(Palette.GOLD);
        LinearLayout.LayoutParams ruleLp = new LinearLayout.LayoutParams(
                dp(context, 54), Math.max(2, dp(context, 2)));
        ruleLp.topMargin = dp(context, 14);
        header.addView(rule, ruleLp);
        return header;
    }

    static TextView primaryButton(Context context, String label, View.OnClickListener listener) {
        TextView button = buttonBase(context, label, Palette.GOLD, Palette.MAROON_DARK, true);
        button.setOnClickListener(listener);
        return button;
    }

    static TextView darkButton(Context context, String label, View.OnClickListener listener) {
        TextView button = buttonBase(context, label, Palette.MAROON, Palette.WHITE, false);
        button.setOnClickListener(listener);
        return button;
    }

    static TextView secondaryButton(Context context, String label, View.OnClickListener listener) {
        TextView button = buttonBase(context, label, Palette.CREAM, Palette.MAROON, false);
        button.setBackground(ripple(roundRect(context, Palette.CREAM, 14f, Palette.GOLD, 1.5f),
                Palette.withAlpha(Palette.GOLD, 40)));
        button.setOnClickListener(listener);
        return button;
    }

    static TextView whatsappButton(Context context, String label, View.OnClickListener listener) {
        TextView button = buttonBase(context, label, Palette.GREEN, Palette.WHITE, true);
        button.setOnClickListener(listener);
        return button;
    }

    private static TextView buttonBase(Context context, String label, int fill,
                                       int textColor, boolean bold) {
        TextView button = text(context, label, 15f, textColor, bold);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(context, 50));
        button.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12));
        button.setBackground(ripple(roundRect(context, fill, 14f, Color.TRANSPARENT, 0f),
                Palette.withAlpha(Palette.WHITE, 55)));
        button.setClickable(true);
        button.setFocusable(true);
        return button;
    }

    static EditText input(Context context, String hint, boolean multiline) {
        EditText input = new EditText(context);
        input.setHint(hint);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        input.setTextColor(Palette.INK);
        input.setHintTextColor(0xFF9B8577);
        input.setTypeface(Fonts.regular(context));
        input.setBackground(roundRect(context, Palette.CREAM, 12f, 0xFFD9C8A8, 1f));
        input.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12));
        input.setMinHeight(dp(context, 50));
        input.setSingleLine(!multiline);
        if (multiline) {
            input.setGravity(Gravity.TOP | Gravity.START);
            input.setMinLines(3);
            input.setMaxLines(8);
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        } else {
            input.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        }
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(multiline ? 1400 : 160)});
        return input;
    }

    static void styleRadio(Context context, RadioButton radio) {
        radio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        radio.setTextColor(Palette.INK);
        radio.setTypeface(Fonts.regular(context));
        radio.setButtonTintList(new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{Palette.MAROON, Palette.INK_SOFT}));
        radio.setPadding(0, dp(context, 4), dp(context, 22), dp(context, 4));
    }

    static void addSpace(LinearLayout parent, float heightDp) {
        View view = new View(parent.getContext());
        parent.addView(view, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(parent.getContext(), heightDp)));
    }

    static void setTopMargin(View view, int marginDp) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) params).topMargin =
                    dp(view.getContext(), marginDp);
            view.setLayoutParams(params);
        }
    }

    static void setBottomMargin(View view, int marginDp) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) params).bottomMargin =
                    dp(view.getContext(), marginDp);
            view.setLayoutParams(params);
        }
    }

    static GradientDrawable roundRect(Context context, int fill, float radiusDp,
                                      int strokeColor, float strokeDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(context, radiusDp));
        if (strokeDp > 0f) {
            drawable.setStroke(Math.max(1, dp(context, strokeDp)), strokeColor);
        }
        return drawable;
    }

    static RippleDrawable ripple(GradientDrawable content, int rippleColor) {
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, null);
    }

    static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    static void copyToClipboard(Context context, String label, String value) {
        ClipboardManager manager =
                (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (manager != null) {
            manager.setPrimaryClip(ClipData.newPlainText(label, value));
        }
    }

    static String clipboardText(Context context) {
        ClipboardManager manager =
                (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (manager == null || manager.getPrimaryClip() == null
                || manager.getPrimaryClip().getItemCount() == 0) {
            return "";
        }
        CharSequence text = manager.getPrimaryClip().getItemAt(0).coerceToText(context);
        return text == null ? "" : text.toString();
    }

    static void hideKeyboard(Activity activity, View view) {
        InputMethodManager manager = (InputMethodManager) activity.getSystemService(
                Context.INPUT_METHOD_SERVICE);
        if (manager != null && view != null) {
            manager.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    static void shareText(Activity activity, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        activity.startActivity(Intent.createChooser(intent, "බෙදාගන්න"));
    }

    static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    static LinearLayout.LayoutParams weighted(float weight) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
    }

    static LinearLayout.LayoutParams weightMatch(float weight) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, weight);
    }

    static void setSelectable(TextView view) {
        view.setTextIsSelectable(true);
        view.setTypeface(Typeface.MONOSPACE);
    }
}