package lk.punyanumodana.receipt;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Sends the user flavor to the web app wrapper and the admin flavor to the admin tool. */
public class LauncherActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent next;
        if (BuildConfig.ADMIN_APP) {
            next = new Intent(this, AdminActivity.class);
        } else {
            next = new Intent(this, WebAppActivity.class);
        }
        startActivity(next);
        finish();
    }
}
