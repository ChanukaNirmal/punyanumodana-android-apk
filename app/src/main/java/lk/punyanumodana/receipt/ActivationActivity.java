package lk.punyanumodana.receipt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Offline activation: show a request key, then verify the admin's signature. */
public class ActivationActivity extends BaseActivity {

    private TextView errorView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (ActivationStore.isActivated(this)) {
            openMain();
            return;
        }
        final String requestKey = ActivationStore.getOrCreateRequestKey(this);

        LinearLayout root = Ui.vertical(this);
        root.setBackgroundColor(Palette.CREAM);
        root.addView(Ui.header(this, "ඇප් එක සක්‍රීය කරගන්න",
                "එක් වරක් පමණක් කළ යුතු offline අනුමැතියකි."));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = Ui.vertical(this);
        content.setPadding(dp(18), dp(18), dp(18), dp(28));

        LinearLayout intro = Ui.card(this);
        TextView introTitle = Ui.title(this, "ඔබගේ උපාංගයට අනන්‍ය Request Key එක", 17f, Palette.MAROON);
        intro.addView(introTitle);
        TextView introBody = Ui.body(this,
                "පහත key එක copy කර Admin App එකට යවන්න. Admin App එකෙන් ලැබෙන "
                        + "Approve Key එක පහත paste කර ඇප් එක සක්‍රීය කරගන්න. "
                        + "මෙම ඇප් එකට අන්තර්ජාල සම්බන්ධතාවයක් අවශ්‍ය නැත.");
        LinearLayout.LayoutParams introLp = Ui.matchWrap();
        introLp.topMargin = dp(6);
        intro.addView(introBody, introLp);
        content.addView(intro);

        LinearLayout keyCard = Ui.card(this);
        keyCard.addView(Ui.label(this, "1. ඔබගේ Request Key"));
        TextView requestView = Ui.text(this, requestKey, 19f, Palette.INK, true);
        Ui.setSelectable(requestView);
        requestView.setGravity(android.view.Gravity.CENTER);
        requestView.setPadding(dp(8), dp(14), dp(8), dp(14));
        requestView.setBackground(Ui.roundRect(this, Palette.CREAM, 10f, Palette.LINE, 1f));
        requestView.setLetterSpacing(0.06f);
        keyCard.addView(requestView);

        LinearLayout keyActions = Ui.horizontal(this);
        TextView copy = Ui.secondaryButton(this, "Copy කරන්න", v -> {
            Ui.copyToClipboard(this, "Punyanumodana Request Key", requestKey);
            Ui.toast(this, "Request Key copy කරන ලදී");
        });
        TextView share = Ui.darkButton(this, "Admin වෙත යවන්න", v -> Ui.shareText(this,
                "පුණ්‍යානුමෝදනා ඇප් Request Key:\n" + requestKey
                        + "\n\nකරුණාකර මෙය Admin App එකට ලබා දී Approve Key එක ලබාගන්න."));
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        copyLp.rightMargin = dp(5);
        LinearLayout.LayoutParams shareLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        shareLp.leftMargin = dp(5);
        keyActions.addView(copy, copyLp);
        keyActions.addView(share, shareLp);
        LinearLayout.LayoutParams keyActionLp = Ui.matchWrap();
        keyActionLp.topMargin = dp(10);
        keyCard.addView(keyActions, keyActionLp);

        TextView hint = Ui.small(this,
                "මෙම key එක ඔබගේ දුරකථනයට පමණක් අදාළය. ඇප් එක අලුතින් install කළොත් නව key එකක් සෑදේ.");
        LinearLayout.LayoutParams hintLp = Ui.matchWrap();
        hintLp.topMargin = dp(8);
        keyCard.addView(hint, hintLp);
        content.addView(keyCard);

        LinearLayout approveCard = Ui.card(this);
        approveCard.addView(Ui.label(this, "2. Admin App එකෙන් ලැබුණු Approve Key"));
        EditText approveInput = Ui.input(this,
                "Approve Key එක මෙහි paste කරන්න", true);
        approveInput.setMinLines(3);
        approveInput.setMaxLines(5);
        approveInput.setTextSize(12.5f);
        approveInput.setTypeface(android.graphics.Typeface.MONOSPACE);
        approveInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        approveCard.addView(approveInput);

        TextView paste = Ui.secondaryButton(this, "Clipboard එකෙන් paste කරන්න", v -> {
            String text = Ui.clipboardText(this);
            if (text == null || text.trim().isEmpty()) {
                Ui.toast(this, "Clipboard එකේ යතුරක් නැත");
            } else {
                approveInput.setText(text.trim());
                approveInput.setSelection(approveInput.getText().length());
            }
        });
        LinearLayout.LayoutParams pasteLp = Ui.matchWrap();
        pasteLp.topMargin = dp(8);
        approveCard.addView(paste, pasteLp);

        errorView = Ui.text(this, "", 13f, Palette.RED, true);
        errorView.setVisibility(View.GONE);
        LinearLayout.LayoutParams errorLp = Ui.matchWrap();
        errorLp.topMargin = dp(8);
        approveCard.addView(errorView, errorLp);

        TextView activate = Ui.primaryButton(this, "සක්‍රීය කරන්න", v -> {
            Ui.hideKeyboard(this, approveInput);
            String code = approveInput.getText().toString().trim();
            if (code.isEmpty()) {
                showError("කරුණාකර Approve Key එක ඇතුළත් කරන්න.");
                return;
            }
            if (ActivationStore.activate(this, code)) {
                Ui.toast(this, "ඇප් එක සක්‍රීය කරන ලදී");
                openMain();
            } else {
                showError("Approve Key එක වැරදිය. Admin App එකෙන් ලැබුණු සම්පූර්ණ key එක paste කරන්න.");
            }
        });
        LinearLayout.LayoutParams activateLp = Ui.matchWrap();
        activateLp.topMargin = dp(14);
        approveCard.addView(activate, activateLp);
        content.addView(approveCard);

        LinearLayout note = Ui.card(this);
        TextView noteTitle = Ui.title(this, "මෙය සම්පූර්ණයෙන්ම offline", 16f, Palette.MAROON);
        note.addView(noteTitle);
        TextView noteBody = Ui.small(this,
                "ඔබ ඇතුළත් කරන දත්ත, template රූප සහ සාදන පත් අන්තර්ජාලයට යවන්නේ නැත. "
                        + "Request Key එක සහ Approve Key එක නැති වුවහොත් ඇප් එක සක්‍රීය කළ නොහැක.");
        LinearLayout.LayoutParams noteLp = Ui.matchWrap();
        noteLp.topMargin = dp(6);
        note.addView(noteBody, noteLp);
        content.addView(note);

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private void showError(String message) {
        errorView.setText(message);
        errorView.setVisibility(View.VISIBLE);
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
