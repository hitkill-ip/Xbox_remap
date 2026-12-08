package com.xboxremap.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.hardware.input.InputManager;
import android.os.IBinder;
import android.os.RemoteException;
import android.view.InputDevice;

import rikka.shizuku.Shizuku;

/**
 * Serviço em primeiro plano (só a notificação, sem nada na tela).
 * Liga/desliga o remapeamento sozinho quando o controle é plugado/removido.
 */
public class RemapService extends Service {

    /** Texto da notificação quando o remapeamento está funcionando. */
    private static final String TEXT_ON = "Remap Xbox ativo";
    private static final String TEXT_WAIT = "Aguardando controle...";
    private static final String CHANNEL = "remap";
    private static final int NOTIF_ID = 1;

    public static volatile boolean running = false;
    public static volatile boolean active = false;
    public static volatile String status = "parado";

    private IGamepadService svc;
    private boolean binding = false;
    private boolean started = false;
    private Shizuku.UserServiceArgs args;
    private InputManager im;

    private final ServiceConnection conn = new ServiceConnection() {
        @Override public void onServiceConnected(ComponentName name, IBinder binder) {
            svc = IGamepadService.Stub.asInterface(binder);
            binding = false;
            evaluate();
        }
        @Override public void onServiceDisconnected(ComponentName name) {
            svc = null;
            binding = false;
            started = false;
            setActive(false, "serviço Shizuku desconectado");
        }
    };

    private final Shizuku.OnBinderReceivedListener binderL = this::tryBind;
    private final Shizuku.OnBinderDeadListener deadL = () -> {
        svc = null;
        binding = false;
        started = false;
        setActive(false, "Shizuku parou (inicie de novo)");
    };

    private final InputManager.InputDeviceListener devL = new InputManager.InputDeviceListener() {
        @Override public void onInputDeviceAdded(int id) { evaluate(); }
        @Override public void onInputDeviceRemoved(int id) { evaluate(); }
        @Override public void onInputDeviceChanged(int id) { evaluate(); }
    };

    @Override public IBinder onBind(Intent i) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        createChannel();
        startForeground(NOTIF_ID, buildNotification(TEXT_WAIT));
        args = new Shizuku.UserServiceArgs(new ComponentName(getPackageName(), GamepadUserService.class.getName()))
                .daemon(false).processNameSuffix("gamepad").debuggable(false).version(1);
        Shizuku.addBinderReceivedListenerSticky(binderL);
        Shizuku.addBinderDeadListener(deadL);
        im = (InputManager) getSystemService(INPUT_SERVICE);
        im.registerInputDeviceListener(devL, null);
        evaluate();
    }

    @Override
    public int onStartCommand(Intent i, int flags, int startId) {
        evaluate();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        active = false;
        status = "parado";
        try { if (svc != null) svc.stop(); } catch (Throwable ignored) {}
        try { Shizuku.unbindUserService(args, conn, true); } catch (Throwable ignored) {}
        try { Shizuku.removeBinderReceivedListener(binderL); } catch (Throwable ignored) {}
        try { Shizuku.removeBinderDeadListener(deadL); } catch (Throwable ignored) {}
        try { im.unregisterInputDeviceListener(devL); } catch (Throwable ignored) {}
        stopForeground(true);
        super.onDestroy();
    }

    private void tryBind() {
        if (svc != null || binding) return;
        try {
            if (!Shizuku.pingBinder()) { status = "Shizuku não está rodando"; return; }
            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                status = "Shizuku sem permissão (abra o app e toque em Ativar)";
                return;
            }
            binding = true;
            Shizuku.bindUserService(args, conn);
        } catch (Throwable t) {
            binding = false;
            status = "erro ao conectar: " + t;
        }
    }

    private void evaluate() {
        if (svc == null) { tryBind(); return; }
        InputDevice pad = Pad.find();
        try {
            if (pad != null && !started) {
                started = svc.start(pad.getName(), Pad.ranges(pad));
                setActive(started, started ? "remapeando " + pad.getName() : svc.status());
            } else if (pad == null && started) {
                svc.stop();
                started = false;
                setActive(false, "controle desconectado");
            } else if (pad == null) {
                setActive(false, "aguardando controle");
            }
        } catch (RemoteException e) {
            started = false;
            setActive(false, "erro: " + e);
        }
    }

    private void setActive(boolean a, String s) {
        active = a;
        status = s;
        getSystemService(NotificationManager.class)
                .notify(NOTIF_ID, buildNotification(a ? TEXT_ON : TEXT_WAIT));
    }

    private void createChannel() {
        NotificationChannel ch = new NotificationChannel(CHANNEL, "Remapeamento", NotificationManager.IMPORTANCE_LOW);
        ch.setShowBadge(false);
        getSystemService(NotificationManager.class).createNotificationChannel(ch);
    }

    private Notification buildNotification(String text) {
        PendingIntent pi = PendingIntent.getActivity(this, 0,
                new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(text)
                .setOngoing(true)
                .setContentIntent(pi)
                .build();
    }
}
