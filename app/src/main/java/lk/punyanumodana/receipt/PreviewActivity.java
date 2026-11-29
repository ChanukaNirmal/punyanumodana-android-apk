package lk.punyanumodana.receipt;

import android.Manifest;
import android.app.AlertDialog;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.print.PrintManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Preview and export screen. */
public class PreviewActivity extends BaseActivity {

    public static final String EXTRA_IMAGE_PATH = "image_path";
    public static final String EXTRA_PIRITH = "include_pirith";
    public static final String EXTRA_DONOR_NAME = "donor_name";
    public static final String EXTRA_DONOR_FEMALE = "donor_female";
    private static final int REQ_WRITE = 201;
    private static final int ACTION_SAVE_PNG = 1;
    private static final int ACTION_SAVE_PDF = 2;
    private static final int ACTION_SHARE_PNG = 3;
    private static final int ACTION_SHARE_PDF = 4;
    private static final int ACTION_WHATSAPP_PNG = 5;
    private static final int ACTION_WHATSAPP_PDF = 6;

    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private Bitmap bitmap;
    private ZoomImageView zoomView;
    private TextView statusView;
    private boolean busy;
    private int pendingAction;
    private boolean includePirith;
    private String donorName = "";
    private boolean donorFemale;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String path = getIntent().getStringExtra(EXTRA_IMAGE_PATH);
        includePirith = getIntent().getBooleanExtra(EXTRA_PIRITH, false);
        donorName = getIntent().getStringExtra(EXTRA_DONOR_NAME);
        if (donorName == null) {
            donorName = "";
        }
        donorFemale = getIntent().getBooleanExtra(EXTRA_DONOR_FEMALE, false);
        if (path == null) {
            Ui.toast(this, "පත සොයාගත නොහැක");
            finish();
            return;
        }
        try {
            bitmap = ImageUtils.decodeFile(new File(path), 3200);
        } catch (Exception ex) {
            Ui.toast(this, "පත විවෘත කළ නොහැක");
            finish();
            return;
        }

        LinearLayout root = Ui.vertical(this);
        root.setBackgroundColor(Palette.CREAM);
        root.addView(buildToolbar());

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout content = Ui.vertical(this);
        content.setPadding(dp(16), dp(14), dp(16), dp(26));

        LinearLayout previewCard = Ui.card(this);
        TextView previewTitle = Ui.title(this, "සාදන ලද පුණ්‍යානුමෝදනා පත", 17f, Palette.MAROON);
        previewCard.addView(previewTitle);
        TextView hint = Ui.small(this, "පින්තූරය දෙවරක් tap කරන්න හෝ දෙඅඟිල්ලෙන් zoom කරන්න.");
        LinearLayout.LayoutParams hintLp = Ui.matchWrap();
        hintLp.topMargin = dp(4);
        previewCard.addView(hint, hintLp);

        zoomView = new ZoomImageView(this);
        zoomView.setContentDescription("සාදන ලද පුණ්‍යානුමෝදනා පත");
        zoomView.setBitmap(bitmap);
        LinearLayout.LayoutParams zoomLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(440));
        zoomLp.topMargin = dp(10);
        previewCard.addView(zoomView, zoomLp);
        content.addView(previewCard);

        LinearLayout saveCard = Ui.card(this);
        saveCard.addView(Ui.label(this, "සුරකින්න සහ බෙදාගන්න"));
        LinearLayout firstRow = Ui.horizontal(this);
        TextView savePng = Ui.primaryButton(this, "PNG සුරකින්න",
                v -> startAction(ACTION_SAVE_PNG));
        TextView savePdf = Ui.darkButton(this, "PDF සුරකින්න",
                v -> startAction(ACTION_SAVE_PDF));
        LinearLayout.LayoutParams pngLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        pngLp.rightMargin = dp(5);
        LinearLayout.LayoutParams pdfLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        pdfLp.leftMargin = dp(5);
        firstRow.addView(savePng, pngLp);
        firstRow.addView(savePdf, pdfLp);
        saveCard.addView(firstRow);

        LinearLayout secondRow = Ui.horizontal(this);
        TextView waPdf = Ui.whatsappButton(this, "WhatsApp PDF",
                v -> startAction(ACTION_WHATSAPP_PDF));
        TextView waPng = Ui.secondaryButton(this, "WhatsApp PNG",
                v -> startAction(ACTION_WHATSAPP_PNG));
        LinearLayout.LayoutParams waPdfLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        waPdfLp.rightMargin = dp(5);
        LinearLayout.LayoutParams waPngLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        waPngLp.leftMargin = dp(5);
        secondRow.addView(waPdf, waPdfLp);
        secondRow.addView(waPng, waPngLp);
        LinearLayout.LayoutParams secondLp = Ui.matchWrap();
        secondLp.topMargin = dp(9);
        saveCard.addView(secondRow, secondLp);

        LinearLayout thirdRow = Ui.horizontal(this);
        TextView share = Ui.secondaryButton(this, "වෙනත් යෙදුම්", v -> chooseShare());
        TextView print = Ui.secondaryButton(this, "Print කරන්න", v -> printReceipt());
        LinearLayout.LayoutParams shareLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        shareLp.rightMargin = dp(5);
        LinearLayout.LayoutParams printLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        printLp.leftMargin = dp(5);
        thirdRow.addView(share, shareLp);
        thirdRow.addView(print, printLp);
        LinearLayout.LayoutParams thirdLp = Ui.matchWrap();
        thirdLp.topMargin = dp(9);
        saveCard.addView(thirdRow, thirdLp);

        TextView tip = Ui.small(this,
                "PNG රූපය Pictures/Punyanumodana ලෙසත්, PDF එක Downloads/Punyanumodana ලෙසත් "
                        + "සුරැකේ. WhatsApp යෙදුමේ නොමැති නම් වෙනත් යෙදුම් ලැයිස්තුව විවෘත වේ.");
        LinearLayout.LayoutParams tipLp = Ui.matchWrap();
        tipLp.topMargin = dp(8);
        saveCard.addView(tip, tipLp);
        content.addView(saveCard);

        statusView = Ui.text(this, "", 13f, Palette.GREEN, true);
        statusView.setGravity(Gravity.CENTER);
        statusView.setPadding(dp(6), dp(8), dp(6), dp(8));
        content.addView(statusView);

        TextView back = Ui.secondaryButton(this, "නැවත සකසන්න", v -> finish());
        content.addView(back);

        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
        statusView.setText("පත සූදානම්. අවශ්‍ය ආකාරයට සුරකින්න හෝ බෙදාගන්න.");
    }

    private LinearLayout buildToolbar() {
        LinearLayout bar = Ui.horizontal(this);
        bar.setBackgroundColor(Palette.MAROON_DARK);
        bar.setPadding(dp(8), dp(10), dp(16), dp(10));
        TextView back = Ui.text(this, "‹", 34f, Palette.WHITE, false);
        back.setGravity(Gravity.CENTER);
        back.setTypeface(android.graphics.Typeface.SERIF);
        back.setContentDescription("ආපසු");
        back.setClickable(true);
        back.setFocusable(true);
        back.setOnClickListener(v -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(42), dp(42)));

        LinearLayout titles = Ui.vertical(this);
        titles.addView(Ui.title(this, "පත පෙරදසුන", 19f, Palette.WHITE));
        titles.addView(Ui.text(this, "අවසන් පත බලා export කරන්න", 11.5f,
                Palette.GOLD_LIGHT, false));
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleLp.leftMargin = dp(4);
        bar.addView(titles, titleLp);
        return bar;
    }

    private void chooseShare() {
        new AlertDialog.Builder(this)
                .setTitle("බෙදාගන්න")
                .setItems(new String[]{"PNG රූපය", "PDF ගොනුව"}, (dialog, which) ->
                        startAction(which == 0 ? ACTION_SHARE_PNG : ACTION_SHARE_PDF))
                .show();
    }

    private void printReceipt() {
        if (busy) {
            return;
        }
        PrintManager manager = (PrintManager) getSystemService(PRINT_SERVICE);
        if (manager == null) {
            Ui.toast(this, "Print සේවාව නොමැත");
            return;
        }
        manager.print("Punyanumodana_Receipt",
                new ReceiptPrintAdapter(bitmap, "Punyanumodana Receipt"), null);
    }

    private void startAction(int action) {
        if (busy) {
            return;
        }
        if ((action == ACTION_SAVE_PNG || action == ACTION_SAVE_PDF)
                && Build.VERSION.SDK_INT < 29
                && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            pendingAction = action;
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_WRITE);
            return;
        }
        performAction(action);
    }

    private void performAction(int action) {
        setBusy(true);
        worker.execute(() -> {
            Bitmap pirithPage = null;
            try {
                boolean pdfAction = action == ACTION_SAVE_PDF || action == ACTION_SHARE_PDF
                        || action == ACTION_WHATSAPP_PDF;
                if (pdfAction && includePirith) {
                    pirithPage = PirithPage.render(this, donorName, donorFemale);
                }
                if (action == ACTION_SAVE_PNG) {
                    String saved = ExportManager.savePng(this, bitmap);
                    onActionSuccess("PNG සුරකින ලදී: " + saved);
                } else if (action == ACTION_SAVE_PDF) {
                    String saved = ExportManager.savePdf(this, bitmap, pirithPage);
                    onActionSuccess("PDF සුරකින ලදී: " + saved);
                } else {
                    boolean whatsapp = action == ACTION_WHATSAPP_PNG
                            || action == ACTION_WHATSAPP_PDF;
                    boolean pdf = action == ACTION_SHARE_PDF
                            || action == ACTION_WHATSAPP_PDF;
                    String caption = whatsapp && includePirith
                            ? PirithPage.caption(donorName, donorFemale) : null;
                    Intent intent = pdf
                            ? ExportManager.createPdfShareIntent(this, bitmap, pirithPage,
                                    whatsapp, caption)
                            : ExportManager.createPngShareIntent(this, bitmap, whatsapp, caption);
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        setBusy(false);
                        try {
                            startActivity(intent);
                        } catch (Exception ex) {
                            Ui.toast(this, "බෙදාගැනීමට යෙදුමක් නොමැත");
                        }
                    });
                }
            } catch (Exception ex) {
                final String message = ex.getMessage() == null
                        ? "ක්‍රියාව අසාර්ථක විය" : ex.getMessage();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    setBusy(false);
                    statusView.setText(message);
                    statusView.setTextColor(Palette.RED);
                    Ui.toast(this, message);
                });
            } finally {
                if (pirithPage != null) {
                    pirithPage.recycle();
                }
            }
        });
    }

    private void onActionSuccess(String message) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            setBusy(false);
            statusView.setTextColor(Palette.GREEN);
            statusView.setText(message);
            Ui.toast(this, message);
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        if (statusView != null) {
            if (value) {
                statusView.setTextColor(Palette.MAROON);
                statusView.setText("සකසමින්...");
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_WRITE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                int action = pendingAction;
                pendingAction = 0;
                if (action != 0) {
                    performAction(action);
                }
            } else {
                Ui.toast(this, "ගොනු සුරැකීමට storage අවසරය අවශ්‍යයි");
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        worker.shutdownNow();
    }
}
