package com.xboxremap.app;

import android.os.SystemClock;
import android.view.InputDevice;
import android.view.InputEvent;
import android.view.KeyEvent;
import android.view.MotionEvent;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Roda como usuário "shell" via Shizuku (sem root).
 * Lê /dev/input/eventX, remapeia e injeta KeyEvent/MotionEvent no sistema.
 */
public class GamepadUserService extends IGamepadService.Stub {

    private volatile boolean running = false;
    private volatile String status = "parado";
    private FileInputStream in;
    private Thread thread;
    private Object im;
    private Method injectMethod;

    private final Map<Integer, float[]> ranges = new HashMap<>();
    private final Map<Integer, Float> axisState = new HashMap<>();
    private final Set<Integer> downKeys = new HashSet<>();

    public GamepadUserService() {}

    @Override
    public void destroy() {
        stop();
        System.exit(0);
    }

    @Override
    public String listDevices() {
        File[] fs = new File("/dev/input").listFiles();
        if (fs == null) return "sem acesso a /dev/input";
        Arrays.sort(fs);
        StringBuilder sb = new StringBuilder();
        for (File f : fs) {
            if (!f.getName().startsWith("event")) continue;
            sb.append(f.getPath()).append(" | ").append(readName(f.getName())).append('\n');
        }
        return sb.toString();
    }

    @Override
    public synchronized boolean start(String nameHint, String rangeSpec) {
        stop();
        try {
            parseRanges(rangeSpec);
            initInjector();
            String path = findPath(nameHint);
            if (path == null) {
                status = "controle '" + nameHint + "' não encontrado em /dev/input";
                return false;
            }
            in = new FileInputStream(path);
            running = true;
            final FileInputStream s = in;
            thread = new Thread(() -> loop(s), "gamepad-loop");
            thread.start();
            status = "ativo em " + path;
            return true;
        } catch (Throwable t) {
            running = false;
            status = "erro: " + t;
            return false;
        }
    }

    @Override
    public synchronized void stop() {
        running = false;
        try { if (in != null) in.close(); } catch (Throwable ignored) {}
        in = null;
        if (injectMethod != null) {
            for (int kc : new HashSet<>(downKeys)) sendKey(kc, false);
        }
        downKeys.clear();
        axisState.clear();
        status = "parado";
    }

    @Override
    public String status() {
        return status;
    }

    // ---------- leitura ----------

    private void loop(FileInputStream s) {
        // struct input_event: timeval (2 longs) + u16 type + u16 code + s32 value
        final int size = android.os.Process.is64Bit() ? 24 : 16;
        byte[] buf = new byte[size];
        ByteBuffer bb = ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN);
        boolean dirty = false;
        try {
            while (running) {
                int off = 0;
                while (off < size) {
                    int n = s.read(buf, off, size - off);
                    if (n < 0) throw new EOFException();
                    off += n;
                }
                int type = bb.getShort(size - 8) & 0xFFFF;
                int code = bb.getShort(size - 6) & 0xFFFF;
                int value = bb.getInt(size - 4);
                if (type == 1) {
                    onKey(code, value);
                } else if (type == 3) {
                    if (onAbs(code, value)) dirty = true;
                } else if (type == 0 && code == 0 && dirty) {
                    sendMotion();
                    dirty = false;
                }
            }
        } catch (Throwable t) {
            if (running) status = "leitura parou: " + t;
        }
    }

    private void onKey(int code, int value) {
        Integer kc = Mapping.KEYS.get(code);
        if (kc == null || value == 2) return;
        boolean down = value == 1;
        if (down) downKeys.add(kc); else downKeys.remove(kc);
        sendKey(kc, down);
    }

    private boolean onAbs(int code, int value) {
        Integer axis = Mapping.AXES.get(code);
        if (axis == null) return false;
        axisState.put(axis, normalize(axis, code, value));
        return true;
    }

    private float normalize(int axis, int code, int value) {
        if (axis == MotionEvent.AXIS_HAT_X || axis == MotionEvent.AXIS_HAT_Y) {
            return Math.max(-1f, Math.min(1f, value));
        }
        float[] r = ranges.get(code);
        if (r == null) {
            r = new float[]{0f, 255f};
            ranges.put(code, r);
        }
        if (value < r[0]) r[0] = value;
        if (value > r[1]) r[1] = value;
        float span = r[1] - r[0];
        if (span <= 0) return 0f;
        float f = (value - r[0]) / span;
        if (axis == MotionEvent.AXIS_LTRIGGER || axis == MotionEvent.AXIS_RTRIGGER) {
            return Math.max(0f, Math.min(1f, f));
        }
        float v = f * 2f - 1f;
        if (Math.abs(v) < 0.06f) v = 0f;
        return Math.max(-1f, Math.min(1f, v));
    }

    // ---------- injeção ----------

    private void sendKey(int keyCode, boolean down) {
        long t = SystemClock.uptimeMillis();
        KeyEvent e = new KeyEvent(t, t,
                down ? KeyEvent.ACTION_DOWN : KeyEvent.ACTION_UP,
                keyCode, 0, 0, -1, 0, 0, InputDevice.SOURCE_GAMEPAD);
        inject(e);
    }

    private void sendMotion() {
        long t = SystemClock.uptimeMillis();
        MotionEvent.PointerProperties[] pp = {new MotionEvent.PointerProperties()};
        pp[0].id = 0;
        pp[0].toolType = MotionEvent.TOOL_TYPE_UNKNOWN;
        MotionEvent.PointerCoords[] pc = {new MotionEvent.PointerCoords()};
        for (Map.Entry<Integer, Float> en : axisState.entrySet()) {
            pc[0].setAxisValue(en.getKey(), en.getValue());
        }
        MotionEvent e = MotionEvent.obtain(t, t, MotionEvent.ACTION_MOVE, 1, pp, pc,
                0, 0, 1f, 1f, -1, 0, InputDevice.SOURCE_JOYSTICK, 0);
        inject(e);
        e.recycle();
    }

    private void inject(InputEvent e) {
        try {
            injectMethod.invoke(im, e, 0); // 0 = INJECT_INPUT_EVENT_MODE_ASYNC
        } catch (Throwable t) {
            status = "injeção falhou: " + t;
        }
    }

    private void initInjector() throws Exception {
        Class<?> c;
        try {
            c = Class.forName("android.hardware.input.InputManagerGlobal"); // Android 14+
        } catch (ClassNotFoundException e) {
            c = Class.forName("android.hardware.input.InputManager");
        }
        Method gi = c.getDeclaredMethod("getInstance");
        gi.setAccessible(true);
        im = gi.invoke(null);
        injectMethod = c.getDeclaredMethod("injectInputEvent", InputEvent.class, int.class);
        injectMethod.setAccessible(true);
    }

    // ---------- util ----------

    private void parseRanges(String spec) {
        ranges.clear();
        if (spec == null || spec.isEmpty()) return;
        for (String part : spec.split(";")) {
            String[] p = part.split(":");
            if (p.length != 3) continue;
            try {
                ranges.put(Integer.parseInt(p[0]),
                        new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2])});
            } catch (NumberFormatException ignored) {}
        }
    }

    private String findPath(String hint) {
        File[] fs = new File("/dev/input").listFiles();
        if (fs == null || hint == null) return null;
        Arrays.sort(fs);
        String h = hint.trim().toLowerCase();
        for (File f : fs) {
            if (!f.getName().startsWith("event")) continue;
            if (readName(f.getName()).trim().toLowerCase().equals(h)) return f.getPath();
        }
        for (File f : fs) {
            if (!f.getName().startsWith("event")) continue;
            if (readName(f.getName()).trim().toLowerCase().contains(h)) return f.getPath();
        }
        return null;
    }

    private String readName(String ev) {
        try (BufferedReader r = new BufferedReader(
                new FileReader("/sys/class/input/" + ev + "/device/name"))) {
            String s = r.readLine();
            return s == null ? "?" : s;
        } catch (Throwable t) {
            return "?";
        }
    }
}
