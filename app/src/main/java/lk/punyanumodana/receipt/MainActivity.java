package lk.punyanumodana.receipt;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.net.Uri;
import android.util.TypedValue;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Main receipt form. */
public class MainActivity extends BaseActivity {

    private static final int REQ_PICK_TEMPLATE = 101;
    private static final int REQ_REGION = 102;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private TemplatePreviewView templatePreview;
    private TextView templateStatus;
    private EditText nameInput;
    private EditText donationInput;
    private EditText manualInput;
    private RadioButton maleRadio;
    private RadioButton femaleRadio;
    private CheckBox pirithCheck;
    private TextView formError;
    private TextView generateButton;
    private Bitmap previewBitmap;
    private RectF currentRegion;
    private boolean busy;
    private TextView usageTitle;
    private TextView usageDetail;
    private TextView usageButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        currentRegion = TemplateManager.region(this);

        LinearLayout root = Ui.vertical(this);
        root.setBackgroundColor(Palette.CREAM);
        root.addView(Ui.header(this, "පුණ්‍යානුමෝදනා පත",
                "බෞද්ධ පිංකම් සඳහා දායකත්ව සහතිකය — offline"));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = Ui.vertical(this);
        content.setPadding(dp(16), dp(16), dp(16), dp(26));

        content.addView(buildUsageCard());
        content.addView(buildTemplateCard());
        content.addView(buildDetailsCard());
        content.addView(buildManualCard());
        content.addView(buildGenerateArea());

        TextView footer = Ui.small(this,
                "සාදන ලද පත ඔබගේ දුරකථනයේම රැඳේ. PDF / PNG ලෙස සුරකින්න, print කරන්න හෝ "
                        + "WhatsApp හරහා බෙදාගන්න පුළුවන්.");
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(dp(4), dp(10), dp(4), 0);
        content.addView(footer);

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        refreshTemplatePreview();
        refreshUsage();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUsage();
    }

    private LinearLayout buildUsageCard() {
        LinearLayout card = Ui.card(this);
        LinearLayout row = Ui.horizontal(this);
        LinearLayout texts = Ui.vertical(this);
        usageTitle = Ui.title(this, "", 16f, Palette.MAROON);
        usageDetail = Ui.small(this, "");
        texts.addView(usageTitle);
        texts.addView(usageDetail);
        row.addView(texts, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        usageButton = Ui.primaryButton(this, "සක්‍රීය කරන්න",
                v -> startActivity(new Intent(this, ActivationActivity.class)));
        LinearLayout.LayoutParams buttonLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonLp.leftMargin = dp(10);
        row.addView(usageButton, buttonLp);
        card.addView(row);
        return card;
    }

    private void refreshUsage() {
        if (usageTitle == null) {
            return;
        }
        if (ActivationStore.isActivated(this)) {
            usageTitle.setText("සක්‍රීය කර ඇත — අසීමිත පත්");
            usageDetail.setVisibility(View.GONE);
            usageButton.setVisibility(View.GONE);
            return;
        }
        usageDetail.setVisibility(View.VISIBLE);
        usageButton.setVisibility(View.VISIBLE);
        int remaining = UsageStore.remaining(this);
        if (remaining > 0) {
            usageTitle.setText("නොමිලේ පත් ඉතිරිය: " + remaining + " / " + UsageStore.FREE_LIMIT);
            usageDetail.setText("ඇප් එක සක්‍රීය කළ පසු පත් සීමාවකින් තොරව සෑදිය හැක.");
        } else {
            usageTitle.setText("නොමිලේ පත් " + UsageStore.FREE_LIMIT + " අවසන්");
            usageDetail.setText("දිගටම පත් සෑදීමට ඇප් එක සක්‍රීය කරන්න.");
        }
    }

    private LinearLayout buildTemplateCard() {
        LinearLayout card = Ui.card(this);
        LinearLayout titleRow = Ui.horizontal(this);
        titleRow.addView(Ui.badge(this, "1", Palette.MAROON));
        TextView title = Ui.title(this, "  පසුබිම් Template එක", 18f, Palette.MAROON);
        titleRow.addView(title);
        card.addView(titleRow);

        TextView intro = Ui.small(this,
                "සාමාන්‍ය පසුබිම භාවිත කරන්න, නැතහොත් ඔබේම පුණ්‍යානුමෝදනා පෝස්ටරයක් upload කරන්න. "
                        + "පෙළ යොදන හිස් තැන නිවැරදි කරගැනීමට පහළ button එක භාවිත කරන්න.");
        LinearLayout.LayoutParams introLp = Ui.matchWrap();
        introLp.topMargin = dp(8);
        card.addView(intro, introLp);

        templatePreview = new TemplatePreviewView(this);
        LinearLayout.LayoutParams previewLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(250));
        previewLp.topMargin = dp(12);
        card.addView(templatePreview, previewLp);

        templateStatus = Ui.small(this, "");
        LinearLayout.LayoutParams statusLp = Ui.matchWrap();
        statusLp.topMargin = dp(6);
        card.addView(templateStatus, statusLp);

        LinearLayout actions = Ui.horizontal(this);
        TextView builtin = Ui.secondaryButton(this, "සාමාන්‍ය", v -> confirmBuiltin());
        TextView upload = Ui.darkButton(this, "Upload කරන්න", v -> pickTemplate());
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.rightMargin = dp(5);
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightLp.leftMargin = dp(5);
        actions.addView(builtin, leftLp);
        actions.addView(upload, rightLp);
        LinearLayout.LayoutParams actionsLp = Ui.matchWrap();
        actionsLp.topMargin = dp(10);
        card.addView(actions, actionsLp);

        TextView adjust = Ui.secondaryButton(this, "පෙළ ස්ථානය සකසන්න", v -> openRegionEditor());
        LinearLayout.LayoutParams adjustLp = Ui.matchWrap();
        adjustLp.topMargin = dp(8);
        card.addView(adjust, adjustLp);
        return card;
    }

    private LinearLayout buildDetailsCard() {
        LinearLayout card = Ui.card(this);
        LinearLayout titleRow = Ui.horizontal(this);
        titleRow.addView(Ui.badge(this, "2", Palette.MAROON));
        titleRow.addView(Ui.title(this, "  දායකයාගේ තොරතුරු", 18f, Palette.MAROON));
        card.addView(titleRow);

        TextView nameLabel = Ui.label(this, "දායකයාගේ නම *");
        LinearLayout.LayoutParams nameLabelLp = Ui.matchWrap();
        nameLabelLp.topMargin = dp(12);
        card.addView(nameLabel, nameLabelLp);
        nameInput = Ui.input(this, "උදා: දයාරත්න", false);
        card.addView(nameInput);

        TextView donationLabel = Ui.label(this, "දායකත්වය *");
        LinearLayout.LayoutParams donationLabelLp = Ui.matchWrap();
        donationLabelLp.topMargin = dp(14);
        card.addView(donationLabel, donationLabelLp);
        donationInput = Ui.input(this, "උදා: රුපියල් 5000/=", false);
        donationInput.setMaxLines(2);
        donationInput.setSingleLine(false);
        donationInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        card.addView(donationInput);

        TextView examplesTitle = Ui.text(this, "දායකත්වය ලියන ආකාරය", 13f,
                Palette.MAROON, true);
        LinearLayout.LayoutParams examplesTitleLp = Ui.matchWrap();
        examplesTitleLp.topMargin = dp(10);
        card.addView(examplesTitle, examplesTitleLp);
        TextView examples = Ui.small(this,
                "මූල්‍යමය දායකත්වයක් නම් : රුපියල් 5000/=\n"
                        + "ද්‍රව්‍යමය දායකත්වයක් නම් : ගඩොල් 200\n"
                        + "ආධාර කිහිපයක් ලබා දෙනවානම්, රුපියල් 5000 කින් සහ ගඩොල් 200");
        examples.setPadding(dp(12), dp(10), dp(12), dp(10));
        examples.setBackground(Ui.roundRect(this, Palette.CREAM, 10f, Palette.LINE, 1f));
        LinearLayout.LayoutParams examplesLp = Ui.matchWrap();
        examplesLp.topMargin = dp(5);
        card.addView(examples, examplesLp);

        TextView genderLabel = Ui.label(this, "ස්ත්‍රී පුරුෂභාවය *");
        LinearLayout.LayoutParams genderLabelLp = Ui.matchWrap();
        genderLabelLp.topMargin = dp(14);
        card.addView(genderLabel, genderLabelLp);
        RadioGroup group = new RadioGroup(this);
        group.setOrientation(RadioGroup.HORIZONTAL);
        maleRadio = new RadioButton(this);
        maleRadio.setText("පිරිමි");
        maleRadio.setId(View.generateViewId());
        femaleRadio = new RadioButton(this);
        femaleRadio.setText("ගැහැණු");
        femaleRadio.setId(View.generateViewId());
        Ui.styleRadio(this, maleRadio);
        Ui.styleRadio(this, femaleRadio);
        group.addView(maleRadio, new RadioGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        group.addView(femaleRadio, new RadioGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(group);

        TextView genderHint = Ui.small(this,
                "පිරිමි තෝරාගත් විට \"මහතාටත් / එතුමාගේ\" ලෙසත්, ගැහැණු තෝරාගත් විට "
                        + "\"මහත්මියටත් / එතුමියගේ\" ලෙසත් පෙළ සකස් වේ.");
        LinearLayout.LayoutParams genderHintLp = Ui.matchWrap();
        genderHintLp.topMargin = dp(2);
        card.addView(genderHint, genderHintLp);
        LinearLayout.LayoutParams pirithLp = Ui.matchWrap();
        pirithLp.topMargin = dp(12);
        card.addView(buildPirithOption(), pirithLp);
        return card;
    }

    private View buildPirithOption() {
        pirithCheck = new CheckBox(this);
        pirithCheck.setText(PirithPage.TITLE + " පිටුව PDF එකට එක් කරන්න");
        pirithCheck.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        pirithCheck.setTextColor(Palette.MAROON);
        pirithCheck.setTypeface(Fonts.bold(this));
        pirithCheck.setButtonTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{Palette.MAROON, Palette.INK_SOFT}));
        LinearLayout box = Ui.vertical(this);
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        box.setBackground(Ui.roundRect(this, Palette.CREAM, 10f, Palette.GOLD, 1.5f));
        box.addView(pirithCheck);
        box.addView(Ui.small(this, "තෝරූ විට PDF එකේ දෙවන පිටුවක් එක් වේ. එහි පිරිත් පියස වෙබ් අඩවියට සබැඳි බොත්තමක් ඇත. WhatsApp විස්තරයේ ද එම පෙළ ඇතුළත් වේ."));
        return box;
    }

    private LinearLayout buildManualCard() {
        LinearLayout card = Ui.card(this);
        LinearLayout titleRow = Ui.horizontal(this);
        titleRow.addView(Ui.badge(this, "3", Palette.MAROON));
        titleRow.addView(Ui.title(this, "  අතිරේක පණිවිඩය", 18f, Palette.MAROON));
        card.addView(titleRow);
        TextView intro = Ui.small(this,
                "අවශ්‍ය නම් ඔබේම වචනවලින් අමතර පැතුමක් හෝ පණිවිඩයක් ලියන්න. මෙය සාදන පතේ "
                        + "ප්‍රධාන පුණ්‍යානුමෝදනා පෙළට පසුව එකතු වේ. (අවශ්‍ය නැත)");
        LinearLayout.LayoutParams introLp = Ui.matchWrap();
        introLp.topMargin = dp(8);
        card.addView(intro, introLp);
        manualInput = Ui.input(this,
                "උදා: ඔබ සැමට නිදුක් නිරෝගී සුවය පිළිබඳව පැතුම්!", true);
        LinearLayout.LayoutParams inputLp = Ui.matchWrap();
        inputLp.topMargin = dp(10);
        card.addView(manualInput, inputLp);
        return card;
    }

    private LinearLayout buildGenerateArea() {
        LinearLayout area = Ui.vertical(this);
        formError = Ui.text(this, "", 13f, Palette.RED, true);
        formError.setVisibility(View.GONE);
        formError.setPadding(dp(2), 0, dp(2), dp(6));
        area.addView(formError);

        generateButton = Ui.primaryButton(this, "පුණ්‍යානුමෝදනා පත සාදන්න", v -> generate());
        area.addView(generateButton);
        return area;
    }

    private void refreshTemplatePreview() {
        if (previewBitmap != null) {
            previewBitmap.recycle();
            previewBitmap = null;
        }
        try {
            previewBitmap = TemplateManager.loadPreview(this, 900);
            templatePreview.setBitmap(previewBitmap);
            templatePreview.setRegion(currentRegion);
            templateStatus.setText(TemplateManager.isCustom(this)
                    ? "දැනට: ඔබ upload කළ template එක"
                    : "දැනට: සාමාන්‍ය template එක");
        } catch (Exception ex) {
            templateStatus.setText("Template එක පූරණය කළ නොහැක");
            Ui.toast(this, "Template එක පූරණය කළ නොහැක");
        }
    }

    private void confirmBuiltin() {
        if (!TemplateManager.isCustom(this)) {
            currentRegion = TemplateManager.region(this);
            templatePreview.setRegion(currentRegion);
            Ui.toast(this, "දැනටමත් සාමාන්‍ය template එක භාවිත වේ");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("සාමාන්‍ය template එකට මාරු වෙන්නද?")
                .setMessage("ඔබ upload කළ template එක සහ එහි පෙළ ස්ථානය ඉවත් වේ.")
                .setPositiveButton("ඔව්", (dialog, which) -> {
                    TemplateManager.useBuiltin(this);
                    currentRegion = TemplateManager.region(this);
                    refreshTemplatePreview();
                })
                .setNegativeButton("නැත", null)
                .show();
    }

    private void pickTemplate() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(intent, REQ_PICK_TEMPLATE);
        } catch (Exception ex) {
            Ui.toast(this, "රූප තෝරන තිරය විවෘත කළ නොහැක");
        }
    }

    private void openRegionEditor() {
        Intent intent = new Intent(this, RegionEditorActivity.class);
        if (TemplateManager.isCustom(this)) {
            intent.putExtra(RegionEditorActivity.EXTRA_IMAGE_PATH,
                    TemplateManager.customFile(this).getAbsolutePath());
        }
        intent.putExtra(RegionEditorActivity.EXTRA_LEFT, currentRegion.left);
        intent.putExtra(RegionEditorActivity.EXTRA_TOP, currentRegion.top);
        intent.putExtra(RegionEditorActivity.EXTRA_RIGHT, currentRegion.right);
        intent.putExtra(RegionEditorActivity.EXTRA_BOTTOM, currentRegion.bottom);
        startActivityForResult(intent, REQ_REGION);
    }

    private void generate() {
        if (busy) {
            return;
        }
        final String name = nameInput.getText().toString().trim();
        final String donation = donationInput.getText().toString().trim();
        final String manual = manualInput.getText().toString().trim();
        final boolean female = femaleRadio.isChecked();
        final boolean includePirith = pirithCheck.isChecked();
        final boolean male = maleRadio.isChecked();

        String validation = null;
        if (name.isEmpty()) {
            validation = "කරුණාකර දායකයාගේ නම ඇතුළත් කරන්න.";
        } else if (donation.isEmpty()) {
            validation = "කරුණාකර දායකත්වය ඇතුළත් කරන්න.";
        } else if (!male && !female) {
            validation = "කරුණාකර ස්ත්‍රී පුරුෂභාවය තෝරන්න.";
        }
        if (validation != null) {
            showError(validation);
            return;
        }
        if (!UsageStore.canGenerate(this)) {
            showError("නොමිලේ පත් " + UsageStore.FREE_LIMIT
                    + " අවසන්. දිගටම පත් සෑදීමට ඇප් එක සක්‍රීය කරන්න.");
            refreshUsage();
            return;
        }
        showError(null);
        Ui.hideKeyboard(this, getCurrentFocus());
        setBusy(true);
        keepScreenAwake(true);

        final RectF region = TemplateManager.region(this);
        final String receiptText = ReceiptTextBuilder.build(name, donation, female, manual);
        worker.execute(() -> {
            Bitmap template = null;
            Bitmap receipt = null;
            try {
                template = TemplateManager.loadForRender(MainActivity.this);
                receipt = ReceiptRenderer.render(MainActivity.this, template, region, receiptText);
                File dir = new File(getCacheDir(), "preview");
                if (!dir.exists() && !dir.mkdirs()) {
                    throw new java.io.IOException("තාවකාලික ෆෝල්ඩරය සෑදිය නොහැක");
                }
                File output = new File(dir,
                        "receipt_" + System.currentTimeMillis() + ".png");
                ImageUtils.savePng(receipt, output);
                cleanupPreviewCache(dir, output);
                final File finalOutput = output;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    setBusy(false);
                    keepScreenAwake(false);
                    UsageStore.recordGeneration(MainActivity.this);
                    refreshUsage();
                    Intent intent = new Intent(MainActivity.this, PreviewActivity.class);
                    intent.putExtra(PreviewActivity.EXTRA_IMAGE_PATH,
                            finalOutput.getAbsolutePath());
                    intent.putExtra(PreviewActivity.EXTRA_PIRITH, includePirith);
                    intent.putExtra(PreviewActivity.EXTRA_DONOR_NAME, name);
                    intent.putExtra(PreviewActivity.EXTRA_DONOR_FEMALE, female);
                    startActivity(intent);
                });
            } catch (Exception ex) {
                final String message = ex.getMessage() == null
                        ? "පත සෑදීමේ දෝෂයක් සිදුවිය" : ex.getMessage();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    setBusy(false);
                    keepScreenAwake(false);
                    showError(message);
                    Ui.toast(MainActivity.this, message);
                });
            } finally {
                if (receipt != null) {
                    receipt.recycle();
                }
                if (template != null) {
                    template.recycle();
                }
            }
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        generateButton.setEnabled(!value);
        generateButton.setAlpha(value ? 0.65f : 1f);
        generateButton.setText(value ? "පත සාදමින්..." : "පුණ්‍යානුමෝදනා පත සාදන්න");
    }

    private void showError(String message) {
        if (message == null) {
            formError.setVisibility(View.GONE);
        } else {
            formError.setText(message);
            formError.setVisibility(View.VISIBLE);
        }
    }

    private static void cleanupPreviewCache(File dir, File newest) {
        File[] files = dir.listFiles((d, name) -> name.endsWith(".png"));
        if (files == null || files.length <= 8) {
            return;
        }
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        int deleteCount = files.length - 8;
        for (int i = 0; i < deleteCount; i++) {
            if (!files[i].equals(newest)) {
                //noinspection ResultOfMethodCallIgnored
                files[i].delete();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_TEMPLATE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) {
                return;
            }
            templateStatus.setText("Template එක copy කරමින්...");
            new Thread(() -> {
                try {
                    RectF detected = TemplateManager.importCustom(MainActivity.this, uri, 2800);
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        currentRegion = detected;
                        refreshTemplatePreview();
                        openRegionEditor();
                    });
                } catch (Exception ex) {
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        templateStatus.setText(TemplateManager.isCustom(MainActivity.this)
                                ? "දැනට: ඔබ upload කළ template එක"
                                : "දැනට: සාමාන්‍ය template එක");
                        Ui.toast(MainActivity.this, "Template එක upload කළ නොහැක");
                    });
                }
            }).start();
        } else if (requestCode == REQ_REGION && resultCode == RESULT_OK && data != null) {
            currentRegion = new RectF(
                    data.getFloatExtra(RegionEditorActivity.EXTRA_LEFT, currentRegion.left),
                    data.getFloatExtra(RegionEditorActivity.EXTRA_TOP, currentRegion.top),
                    data.getFloatExtra(RegionEditorActivity.EXTRA_RIGHT, currentRegion.right),
                    data.getFloatExtra(RegionEditorActivity.EXTRA_BOTTOM, currentRegion.bottom));
            TemplateManager.saveRegion(this, currentRegion);
            templatePreview.setRegion(currentRegion);
            Ui.toast(this, "පෙළ ස්ථානය සුරකින ලදී");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        worker.shutdownNow();
        if (previewBitmap != null) {
            previewBitmap.recycle();
            previewBitmap = null;
        }
    }
}