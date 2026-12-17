package ir.ms.head;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.TextView;

public class Pick extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        int mode = getIntent().getIntExtra("mode", 0);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0x33000000);
        TextView tv = new TextView(this);
        tv.setText(mode == 0 ? "دکمهٔ شلیک را لمس کن" : "دقیقاً مرکز نشانه را لمس کن");
        tv.setTextColor(Color.WHITE); tv.setTextSize(21); tv.setPadding(44, 44, 44, 44);
        root.addView(tv);
        root.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_UP) {
                setResult(RESULT_OK, new Intent().putExtra("x", (int) e.getRawX()).putExtra("y", (int) e.getRawY()));
                finish();
            }
            return true;
        });
        setContentView(root);
    }
}
