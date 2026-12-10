package com.xboxremap.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.InputDevice;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private static final int REQ = 1001;

    private TextView tvPad, tvMode, tvInfo;
    private Button btnToggle;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            refresh();
            h.postDelayed(this, 1000);
        }
    };

    private final Shizuku.OnRequestPermissionResultListener permL = (code, result) -> {
        if (result == PackageManager.PERMISSION_GRANTED) activate();
        refresh();
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        root.setPadding(p, p, p, p);

        root.addView(tv("Xbox Remap", 24));

        btnToggle = btn("Ativar", v -> {
            if (RemapService.running) stopService(new Intent(this, RemapService.class));
            else activate();
            refresh();
        });
        root.addView(btnToggle);

        tvPad = tv("", 16);
        root.addView(tvPad);
        tvMode = tv("", 16);
        root.addView(tvMode);

        root.addView(btn("Teste de botões", v -> startActivity(new Intent(this, TestActivity.class))));

        tvInfo = tv("", 12);
        root.addView(tvInfo);

        root.addView(btn("Acessibilidade (opcional: evita botão duplicado)",
                v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));

        setContentView(root);
        Shizuku.addRequestPermissionResultListener(permL);
    }

    @Override protected void onResume() { super.onResume(); h.post(tick); }
    @Override protected void onPause() { super.onPause(); h.removeCallbacks(tick); }

    @Override protected void onDestroy() {
        super.onDestroy();
        Shizuku.removeRequestPermissionResultListener(permL);
    }

    private void activate() {
        if (!Shizuku.pingBinder()) {
            toast("Abra o app Shizuku e inicie ele (depuração sem fio)");
            return;
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(REQ);
            return;
        }
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
        }
        startForegroundService(new Intent(this, RemapService.class));
    }

    private void refresh() {
        InputDevice d = Pad.find();
        tvPad.setText("Controle Detectado: " + (d != null ? "Sim (" + d.getName() + ")" : "Não"));
        tvMode.setText("Modo: Xbox X-Input (remapeamento)");
        btnToggle.setText(RemapService.running ? "Desativar" : "Ativar");

        String sh;
        if (!Shizuku.pingBinder()) sh = "Shizuku: NÃO está rodando";
        else if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) sh = "Shizuku: falta permissão";
        else sh = "Shizuku: OK";
        tvInfo.setText(sh + "\nServiço: " + RemapService.status);
    }

    private int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    private TextView tv(String s, int sp) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setPadding(0, dp(8), 0, dp(4));
        return t;
    }

    private Button btn(String s, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        return b;
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
