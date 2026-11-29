package lk.punyanumodana.receipt;

import android.os.Bundle;
import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Admin-only offline approval key generator. */
public class AdminActivity extends BaseActivity {

    private EditText requestInput;
    private TextView errorView;
    private LinearLayout resultCard;
    private TextView resultView;
    private TextView requestEcho;
    private String generatedCode;
    private ScrollView scrollView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!BuildConfig.ADMIN_APP) {
            finish();
            return;
        }

        LinearLayout root = Ui.vertical(this);
        root.setBackgroundColor(Palette.CREAM);
        root.addView(Ui.header(this, "පුණ්‍යානුමෝදනා Admin",
                "Request Key එකෙන් Approve Key එක සාදන්න — සම්පූර්ණයෙන්ම offline."));

        scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        LinearLayout content = Ui.vertical(this);
        content.setPadding(dp(18), dp(18), dp(18), dp(28));

        LinearLayout warning = Ui.card(this);
        TextView warningTitle = Ui.title(this, "රහසිගත Admin මෙවලම", 17f, Palette.MAROON);
        warning.addView(warningTitle);
        TextView warningBody = Ui.small(this,
                "මෙම APK එකේ ඇත්තේ Approve Key සෑදීමට අවශ්‍ය රහසිගත යතුරයි. "
                        + "මෙය වෙනත් අයට ලබා නොදෙන්න. සෑදෙන සෑම key එකක්ම අදාළ "
                        + "Request Key එකට පමණක් වලංගු වේ.");
        LinearLayout.LayoutParams warningLp = Ui.matchWrap();
        warningLp.topMargin = dp(6);
        warning.addView(warningBody, warningLp);
        content.addView(warning);

        LinearLayout generateCard = Ui.card(this);
        generateCard.addView(Ui.label(this, "1. දායකයාගේ Request Key එක"));
        TextView instruction = Ui.small(this,
                "දායකයාගේ ඇප් එකේ පෙන්වන PNM-... key එක මෙහි paste කරන්න. "
                        + "අකුරු, ඉලක්කම් සහ ඉරි ලකුණු පමණක් සහිත key එක සම්පූර්ණයෙන්ම අවශ්‍යයි.");
        LinearLayout.LayoutParams instructionLp = Ui.matchWrap();
        instructionLp.bottomMargin = dp(8);
        generateCard.addView(instruction, instructionLp);

        requestInput = Ui.input(this, "PNM-XXXXX-XXXXX-XXXXX-XXXXX", true);
        requestInput.setMinLines(2);
        requestInput.setMaxLines(4);
        requestInput.setTextSize(14f);
        requestInput.setTypeface(android.graphics.Typeface.MONOSPACE);
        requestInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        generateCard.addView(requestInput);

        TextView paste = Ui.secondaryButton(this, "Clipboard එකෙන් paste කරන්න", v -> {
            String text = Ui.clipboardText(this);
            if (text == null || text.trim().isEmpty()) {
                Ui.toast(this, "Clipboard එකේ key එකක් නැත");
            } else {
                requestInput.setText(text.trim());
                requestInput.setSelection(requestInput.getText().length());
            }
        });
        LinearLayout.LayoutParams pasteLp = Ui.matchWrap();
        pasteLp.topMargin = dp(8);
        generateCard.addView(paste, pasteLp);

        errorView = Ui.text(this, "", 13f, Palette.RED, true);
        errorView.setVisibility(View.GONE);
        LinearLayout.LayoutParams errorLp = Ui.matchWrap();
        errorLp.topMargin = dp(8);
        generateCard.addView(errorView, errorLp);

        TextView generate = Ui.primaryButton(this, "Approve Key සාදන්න", v -> generate());
        LinearLayout.LayoutParams generateLp = Ui.matchWrap();
        generateLp.topMargin = dp(12);
        generateCard.addView(generate, generateLp);
        content.addView(generateCard);

        resultCard = Ui.card(this);
        resultCard.setVisibility(View.GONE);
        resultCard.addView(Ui.label(this, "2. සාදන ලද Approve Key"));
        requestEcho = Ui.small(this, "");
        resultCard.addView(requestEcho);

        resultView = Ui.text(this, "", 12.5f, Palette.INK, false);
        resultView.setTypeface(android.graphics.Typeface.MONOSPACE);
        resultView.setTextIsSelectable(true);
        resultView.setPadding(dp(8), dp(10), dp(8), dp(10));
        resultView.setBackground(Ui.roundRect(this, Palette.CREAM, 10f, Palette.LINE, 1f));
        resultView.setBreakStrategy(Layout.BREAK_STRATEGY_SIMPLE);
        resultView.setHorizontallyScrolling(false);
        LinearLayout.LayoutParams resultLp = Ui.matchWrap();
        resultLp.topMargin = dp(8);
        resultCard.addView(resultView, resultLp);

        LinearLayout resultActions = Ui.horizontal(this);
        TextView copy = Ui.secondaryButton(this, "Copy කරන්න", v -> {
            if (generatedCode != null) {
                Ui.copyToClipboard(this, "Punyanumodana Approve Key", generatedCode);
                Ui.toast(this, "Approve Key copy කරන ලදී");
            }
        });
        TextView share = Ui.whatsappButton(this, "WhatsApp", v -> {
            if (generatedCode != null) {
                Ui.shareText(this, "පුණ්‍යානුමෝදනා Approve Key:\n" + generatedCode
                        + "\n\nමෙය ඔබගේ ඇප් එකේ 'Approve Key' කොටුවට paste කරන්න.");
            }
        });
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        copyLp.rightMargin = dp(5);
        LinearLayout.LayoutParams shareLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        shareLp.leftMargin = dp(5);
        resultActions.addView(copy, copyLp);
        resultActions.addView(share, shareLp);
        LinearLayout.LayoutParams resultActionsLp = Ui.matchWrap();
        resultActionsLp.topMargin = dp(10);
        resultCard.addView(resultActions, resultActionsLp);
        content.addView(resultCard);

        LinearLayout steps = Ui.card(this);
        steps.addView(Ui.title(this, "භාවිත කරන ආකාරය", 16f, Palette.MAROON));
        TextView stepsText = Ui.small(this,
                "1. දායකයා තම ඇප් එකේ Request Key එක copy කරයි.\n"
                        + "2. එය මෙම Admin App එකේ paste කර Approve Key සාදයි.\n"
                        + "3. Approve Key එක දායකයාට යවයි.\n"
                        + "4. දායකයා එය තම ඇප් එකේ paste කර සක්‍රීය කරගනී.");
        LinearLayout.LayoutParams stepsLp = Ui.matchWrap();
        stepsLp.topMargin = dp(6);
        steps.addView(stepsText, stepsLp);
        content.addView(steps);

        scrollView.addView(content);
        root.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private void generate() {
        Ui.hideKeyboard(this, requestInput);
        String canonical = ActivationKeys.canonicalRequest(requestInput.getText().toString());
        if (canonical == null) {
            showError("Request Key එක වැරදිය. PNM-... ආකාරයේ සම්පූර්ණ key එක paste කරන්න.");
            resultCard.setVisibility(View.GONE);
            return;
        }
        String code = AdminSigning.signRequest(canonical);
        if (code == null) {
            showError("Approve Key සෑදීමේ දෝෂයක් සිදුවිය.");
            return;
        }
        errorView.setVisibility(View.GONE);
        generatedCode = code;
        requestEcho.setText("Request: " + canonical);
        resultView.setText(chunk(code));
        resultCard.setVisibility(View.VISIBLE);
        scrollView.post(() -> scrollView.smoothScrollTo(0, resultCard.getTop()));
        Ui.toast(this, "Approve Key සාදන ලදී");
    }

    private void showError(String message) {
        errorView.setText(message);
        errorView.setVisibility(View.VISIBLE);
    }

    /** Chunk only for display; whitespace is ignored when the user pastes it. */
    private static String chunk(String value) {
        StringBuilder out = new StringBuilder(value.length() + value.length() / 28);
        for (int i = 0; i < value.length(); i += 28) {
            if (i > 0) {
                out.append('\n');
            }
            out.append(value, i, Math.min(value.length(), i + 28));
        }
        return out.toString();
    }
}