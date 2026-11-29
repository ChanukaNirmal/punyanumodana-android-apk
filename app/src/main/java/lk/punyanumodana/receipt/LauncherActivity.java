package lk.punyanumodana.receipt;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Sends each flavor to the correct first screen. */
public class LauncherActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent next;
        if (BuildConfig.ADMIN_APP) {
            next = new Intent(this, AdminActivity.class);
        } else if (ActivationStore.isActivated(this)) {
            next = new Intent(this, MainActivity.class);
        } else {
            next = new Intent(this, ActivationActivity.class);
        }
        startActivity(next);
        finish();
    }
}
