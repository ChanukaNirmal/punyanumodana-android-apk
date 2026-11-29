package lk.punyanumodana.receipt;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Full-screen placement editor used after uploading a custom poster. */
public class RegionEditorActivity extends BaseActivity {

    public static final String EXTRA_IMAGE_PATH = "image_path";
    public static final String EXTRA_LEFT = "left";
    public static final String EXTRA_TOP = "top";
    public static final String EXTRA_RIGHT = "right";
    public static final String EXTRA_BOTTOM = "bottom";

    private CropRegionView cropView;
    private Bitmap bitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String imagePath = getIntent().getStringExtra(EXTRA_IMAGE_PATH);
        try {
            if (imagePath == null) {
                bitmap = ImageUtils.decodeAsset(this, "template.png", 2400);
            } else {
                bitmap = ImageUtils.decodeFile(new java.io.File(imagePath), 2400);
            }
        } catch (Exception ex) {
            Ui.toast(this, "පසුබිම් රූපය විවෘත කළ නොහැක");
            finish();
            return;
        }

        cropView = new CropRegionView(this);
        cropView.setBitmap(bitmap);
        RectF initial = new RectF(
                getIntent().getFloatExtra(EXTRA_LEFT, TemplateManager.DEFAULT_REGION.left),
                getIntent().getFloatExtra(EXTRA_TOP, TemplateManager.DEFAULT_REGION.top),
                getIntent().getFloatExtra(EXTRA_RIGHT, TemplateManager.DEFAULT_REGION.right),
                getIntent().getFloatExtra(EXTRA_BOTTOM, TemplateManager.DEFAULT_REGION.bottom));
        cropView.setRegion(initial);

        LinearLayout root = Ui.vertical(this);
        root.setBackgroundColor(Palette.CREAM);
        root.addView(Ui.header(this, "පෙළ ස්ථානය සකසන්න",
                "පුණ්‍යානුමෝදනා පෙළ යොදන හිස් තැන ඇඟිල්ලෙන් හරියටම සකසන්න."));

        FrameLayout imageHolder = new FrameLayout(this);
        imageHolder.setBackgroundColor(0xFF160B07);
        imageHolder.addView(cropView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(imageHolder, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        ScrollView bottomScroll = new ScrollView(this);
        bottomScroll.setFillViewport(true);
        LinearLayout bottom = Ui.vertical(this);
        bottom.setPadding(dp(18), dp(14), dp(18), dp(18));
        bottom.setBackgroundColor(Palette.CREAM);

        TextView hint = Ui.body(this,
                "• රාමුව මැදින් ඇදගෙන පෙළ ස්ථානය අවශ්‍ය තැනට ගෙනයන්න.\n"
                        + "• කොන් හතරේ රන්වන් තිත් ඇදගෙන පළල සහ උස වෙනස් කරන්න.\n"
                        + "• පෙළ ස්වයංක්‍රීයව රාමුව තුළට fit වේ; රාමුවෙන් පිටතට යන්නේ නැත.");
        bottom.addView(hint);

        TextView auto = Ui.secondaryButton(this, "ස්වයංක්‍රීයව හඳුනාගන්න", v -> {
            cropView.setRegion(TemplateRegionDetector.detect(bitmap));
            Ui.toast(this, "හිස් තැන නැවත හඳුනාගන්නා ලදී");
        });
        LinearLayout.LayoutParams autoLp = Ui.matchWrap();
        autoLp.topMargin = dp(12);
        bottom.addView(auto, autoLp);

        LinearLayout actions = Ui.horizontal(this);
        TextView cancel = Ui.secondaryButton(this, "අවලංගු", v -> finish());
        TextView save = Ui.primaryButton(this, "සුරකින්න", v -> save());
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.rightMargin = dp(5);
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightLp.leftMargin = dp(5);
        actions.addView(cancel, leftLp);
        actions.addView(save, rightLp);
        LinearLayout.LayoutParams actionLp = Ui.matchWrap();
        actionLp.topMargin = dp(10);
        bottom.addView(actions, actionLp);

        bottomScroll.addView(bottom);
        root.addView(bottomScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        keepScreenAwake(true);
    }

    private void save() {
        RectF region = cropView.getRegion();
        Intent result = new Intent();
        result.putExtra(EXTRA_LEFT, region.left);
        result.putExtra(EXTRA_TOP, region.top);
        result.putExtra(EXTRA_RIGHT, region.right);
        result.putExtra(EXTRA_BOTTOM, region.bottom);
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bitmap != null) {
            bitmap.recycle();
            bitmap = null;
        }
    }
}
