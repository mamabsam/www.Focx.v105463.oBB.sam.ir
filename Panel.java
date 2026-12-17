package ir.ms.head;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class Panel extends Activity {

    private MediaProjectionManager mpm;
    private TextView tel, go, state;
    private boolean running;

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        App.Cfg.load(this);
        mpm = getSystemService(MediaProjectionManager.class);
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 4);

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(0xFF06090B);
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(dp(20), dp(26), dp(20), dp(40));
        sc.addView(r);

        TextView cr = new TextView(this);
        cr.setText("محمد سام ملک زاده");
        cr.setTextColor(0xFF7E919D);
        cr.setTextSize(12.5f);
        cr.setPadding(0, 0, 0, dp(3));
        r.addView(cr);

        TextView t = new TextView(this);
        t.setText("محمد سام");
        t.setTextColor(0xFF35F0B4); t.setTextSize(34); t.setTypeface(Typeface.DEFAULT_BOLD);
        r.addView(t);

        View ln = new View(this);
        ln.setBackgroundColor(0xFF14312A);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(46), dp(2));
        lp.topMargin = dp(6); lp.bottomMargin = dp(10);
        ln.setLayoutParams(lp);
        r.addView(ln);

        state = new TextView(this);
        state.setTextColor(0xFF5A6C78); state.setTextSize(11.5f);
        state.setPadding(0, 0, 0, dp(10));
        r.addView(state);

        go = new Button(this);
        go.setAllCaps(false);
        go.setTextSize(17);
        go.setOnClickListener(v -> toggle());
        r.addView(go);

        Button ac = new Button(this);
        ac.setText("دسترسی‌ها"); ac.setAllCaps(false);
        ac.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this))
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            else startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
        });
        r.addView(ac);

        Button b1 = new Button(this);
        b1.setText("کالیبرهٔ دکمهٔ شلیک"); b1.setAllCaps(false);
        b1.setOnClickListener(v -> pick(0));
        r.addView(b1);

        Button b2 = new Button(this);
        b2.setText("کالیبرهٔ مرکز نشانه"); b2.setAllCaps(false);
        b2.setOnClickListener(v -> pick(1));
        r.addView(b2);

        Button b3 = new Button(this);
        b3.setText("کالیبرهٔ حساسیت"); b3.setAllCaps(false);
        b3.setOnClickListener(v -> {
            if (!acc()) { toast("اول سرویس دسترسی را روشن کن"); return; }
            App.Cfg.gArm = true;
            toast("برو بازی، هدف را جلوی نشانه بگیر");
        });
        r.addView(b3);

        Switch sw = new Switch(this);
        sw.setText("شلیک خودکار");
        sw.setChecked(App.Cfg.fire);
        sw.setTextColor(0xFFD6E3EA);
        sw.setPadding(0, dp(14), 0, 0);
        sw.setOnCheckedChangeListener((v, x) -> App.Cfg.fire = x);
        r.addView(sw);

        sl(r, "قدرت کشش", 20, 90, (int) (App.Cfg.kp * 100), v -> App.Cfg.kp = v / 100f);
        sl(r, "آفست سر", 20, 70, (int) (App.Cfg.off * 100), v -> App.Cfg.off = v / 100f);
        sl(r, "فاصلهٔ شلیک", 90, 600, (int) App.Cfg.burst, v -> App.Cfg.burst = v);

        tel = new TextView(this);
        tel.setTextColor(0xFF46585F); tel.setTextSize(11);
        tel.setPadding(0, dp(16), 0, dp(4));
        r.addView(tel);

        TextView h = new TextView(this);
        h.setTextColor(0xFF3B4B55); h.setTextSize(11);
        h.setText("۱ دسترسی‌ها · ۲ شلیک · ۳ نشانه · ۴ حساسیت · شروع\n"
                + "Aim Assist بازی را خاموش کن · حباب = خاموش/روشن");
        r.addView(h);

        setContentView(sc);
        paint();
        uiTick();
    }

    private void toggle() {
        if (running) {
            stopService(new Intent(this, App.Lock.class));
            running = false; paint();
            return;
        }
        if (!Settings.canDrawOverlays(this)) { toast("دسترسی نمایش"); return; }
        if (!acc()) { toast("سرویس دسترسی"); return; }
        if (App.Cfg.fx < 0) { toast("دکمهٔ شلیک کالیبره نشده"); return; }
        App.Cfg.save(this);
        startActivityForResult(mpm.createScreenCaptureIntent(), 11);
    }

    private void paint() {
        if (running) {
            go.setText("توقف");
            go.setBackgroundColor(0xFF8E2C2C);
            go.setTextColor(Color.WHITE);
            state.setText("فعال — برو بازی");
        } else {
            go.setText("شروع");
            go.setBackgroundColor(0xFF35F0B4);
            go.setTextColor(0xFF04100B);
            state.setText(acc() ? "دسترسی‌ها آماده" : "دسترسی دسترسی‌پذیری خاموش است");
        }
    }

    private void uiTick() {
        tel.postDelayed(() -> {
            if (!running) { tel.setText(""); uiTick(); return; }
            int hh = App.Lock.sHits, mm = App.Lock.sMiss;
            int pct = (hh + mm) == 0 ? 0 : hh * 100 / (hh + mm);
            tel.setText("اطمینان " + (int) App.Lock.sConf + " · خطا " + (int) App.Lock.sErr
                    + "px · هیت " + hh + " / میس " + mm + " → " + pct + "%");
            uiTick();
        }, 800);
    }

    private void pick(int m) {
        startActivityForResult(new Intent(this, Pick.class).putExtra("mode", m), 8 + m);
    }

    @Override protected void onActivityResult(int rq, int rs, Intent d) {
        super.onActivityResult(rq, rs, d);
        if (rs != RESULT_OK || d == null) return;
        if (rq == 8) { App.Cfg.fx = d.getIntExtra("x", -1); App.Cfg.fy = d.getIntExtra("y", -1); }
        else if (rq == 9) { App.Cfg.ax = d.getIntExtra("x", -1); App.Cfg.ay = d.getIntExtra("y", -1); }
        else if (rq == 11) {
            startForegroundService(new Intent(this, App.Lock.class)
                    .putExtra("code", rs).putExtra("data", d));
            running = true; paint();
            return;
        }
        App.Cfg.save(this);
        paint();
    }

    private void sl(LinearLayout p, String l, int mn, int mx, int cur, Int f) {
        LinearLayout w = new LinearLayout(this);
        w.setOrientation(LinearLayout.VERTICAL);
        w.setPadding(0, dp(10), 0, 0);
        TextView tv = new TextView(this);
        tv.setTextColor(0xFF8FA2AE); tv.setTextSize(12);
        tv.setText(l + "  " + cur);
        SeekBar sb = new SeekBar(this);
        sb.setMax(mx - mn);
        sb.setProgress(Math.max(0, Math.min(mx - mn, cur - mn)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int pr, boolean u) {
                int v = pr + mn; tv.setText(l + "  " + v); f.run(v);
            }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });
        w.addView(tv); w.addView(sb); p.addView(w);
    }

    private boolean acc() {
        String want = getPackageName() + "/" + App.Access.class.getName();
        String on = Settings.Secure.getString(getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (on == null) return false;
        for (String s : on.split(":")) if (s.equalsIgnoreCase(want)) return true;
        return false;
    }

    private void toast(String t) { Toast.makeText(this, t, Toast.LENGTH_SHORT).show(); }

    @Override protected void onResume() { super.onResume(); paint(); }
    @Override protected void onPause() { super.onPause(); App.Cfg.save(this); }

    interface Int { void run(int v); }
}
