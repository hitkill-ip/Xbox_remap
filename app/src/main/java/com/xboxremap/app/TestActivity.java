package com.xboxremap.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Tela de teste: só aparece quando você abre. Nada de overlay. */
public class TestActivity extends Activity {

    private static final String[] LABELS = {
            "A", "B", "X", "Y", "LB", "RB", "LT", "RT",
            "VIEW", "MENU", "L3", "R3", "↑", "↓", "←", "→"};
    private static final int[] CODES = {
            KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_BUTTON_B,
            KeyEvent.KEYCODE_BUTTON_X, KeyEvent.KEYCODE_BUTTON_Y,
            KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_BUTTON_R1,
            KeyEvent.KEYCODE_BUTTON_L2, KeyEvent.KEYCODE_BUTTON_R2,
            KeyEvent.KEYCODE_BUTTON_SELECT, KeyEvent.KEYCODE_BUTTON_START,
            KeyEvent.KEYCODE_BUTTON_THUMBL, KeyEvent.KEYCODE_BUTTON_THUMBR,
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT};

    private TextView tvHead, tvAxes, tvLog;
    private final TextView[] chips = new TextView[LABELS.length];
    private final Set<Integer> pressed = new HashSet<>();
    private final ArrayDeque<String> logs = new ArrayDeque<>();
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            tvHead.setText((Pad.find() != null ? "Controle Genérico Detectado" : "Nenhum controle detectado")
                    + "\nRemap Xbox: " + (RemapService.active ? "ATIVO" : "inativo"));
            h.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(12);
        root.setPadding(p, p, p, p);
        sv.addView(root);

        tvHead = tv("", 18);
        root.addView(tvHead);

        LinearLayout row = null;
        for (int i = 0; i < LABELS.length; i++) {
            if (i % 4 == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                root.addView(row);
            }
            chips[i] = chip(LABELS[i]);
            row.addView(chips[i]);
        }

        root.addView(tv("Analógicos:", 16));
        tvAxes = tv("(mexa os analógicos)", 13);
        tvAxes.setTypeface(android.graphics.Typeface.MONOSPACE);
        root.addView(tvAxes);

        root.addView(tv("Log:", 16));
        tvLog = tv("", 11);
        tvLog.setTypeface(android.graphics.Typeface.MONOSPACE);
        root.addView(tvLog);

        setContentView(sv);
    }

    @Override protected void onResume() { super.onResume(); h.post(tick); }
    @Override protected void onPause() { super.onPause(); h.removeCallbacks(tick); }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int s = e.getSource();
        boolean pad = Pad.isPadSource(s)
                || (s & InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD
                || KeyEvent.isGamepadButton(e.getKeyCode());
        if (!pad) return super.dispatchKeyEvent(e);
        int code = e.getKeyCode();
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            if (e.getRepeatCount() == 0) {
                pressed.add(code);
                log("DOWN " + KeyEvent.keyCodeToString(code) + " scan=" + e.getScanCode() + " " + origin(e.getDeviceId(), e.getDevice()));
            }
        } else if (e.getAction() == KeyEvent.ACTION_UP) {
            pressed.remove(code);
            log("UP   " + KeyEvent.keyCodeToString(code) + " scan=" + e.getScanCode() + " " + origin(e.getDeviceId(), e.getDevice()));
        }
        for (int i = 0; i < CODES.length; i++) {
            chips[i].setBackgroundColor(pressed.contains(CODES[i]) ? 0xFF2E7D32 : 0xFF424242);
        }
        return true;
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent e) {
        if (Pad.isPadSource(e.getSource()) && e.getAction() == MotionEvent.ACTION_MOVE) {
            float lt = e.getAxisValue(MotionEvent.AXIS_LTRIGGER);
            float rt = e.getAxisValue(MotionEvent.AXIS_RTRIGGER);
            tvAxes.setText(String.format(Locale.US,
                    "Analógico esq: X %5.2f  Y %5.2f\nAnalógico dir: X %5.2f  Y %5.2f\nLT %5.2f   RT %5.2f\nHAT %2.0f , %2.0f\norigem: %s",
                    e.getAxisValue(MotionEvent.AXIS_X), e.getAxisValue(MotionEvent.AXIS_Y),
                    e.getAxisValue(MotionEvent.AXIS_Z), e.getAxisValue(MotionEvent.AXIS_RZ),
                    lt, rt,
                    e.getAxisValue(MotionEvent.AXIS_HAT_X), e.getAxisValue(MotionEvent.AXIS_HAT_Y),
                    origin(e.getDeviceId(), e.getDevice())));
            return true;
        }
        return super.dispatchGenericMotionEvent(e);
    }

    private static String origin(int id, InputDevice d) {
        if (id == -1) return "[INJETADO pelo remap]";
        return "[" + (d != null ? d.getName() : "id " + id) + "]";
    }

    private void log(String s) {
        logs.addFirst(s);
        while (logs.size() > 12) logs.removeLast();
        tvLog.setText(TextUtils.join("\n", logs));
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private TextView tv(String s, int sp) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setPadding(0, dp(6), 0, dp(2));
        return t;
    }

    private TextView chip(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setGravity(Gravity.CENTER);
        t.setTextSize(13);
        t.setTextColor(0xFFFFFFFF);
        t.setBackgroundColor(0xFF424242);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(44), 1f);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        t.setLayoutParams(lp);
        return t;
    }
}
