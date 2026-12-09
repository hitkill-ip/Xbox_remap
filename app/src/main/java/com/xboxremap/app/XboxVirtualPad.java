package com.xboxremap.app;

import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.view.KeyEvent;
import java.io.FileDescriptor;

public class XboxVirtualPad {
    private FileDescriptor fd = null;

    private static final int BTN_A = 0x130;
    private static final int BTN_B = 0x131;
    private static final int BTN_X = 0x133;
    private static final int BTN_Y = 0x134;
    private static final int BTN_TL = 0x136;
    private static final int BTN_TR = 0x137;
    private static final int BTN_SELECT = 0x13A;
    private static final int BTN_START = 0x13B;
    private static final int BTN_THUMBL = 0x13D;
    private static final int BTN_THUMBR = 0x13E;

    public boolean open() {
        try {
            fd = Os.open("/dev/uinput", OsConstants.O_RDWR, 0);
            return fd != null;
        } catch (ErrnoException e) {
            return false;
        }
    }

    public static int translate(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_BUTTON_1: return BTN_A;
            case KeyEvent.KEYCODE_BUTTON_2: return BTN_B;
            case KeyEvent.KEYCODE_BUTTON_4: return BTN_X;
            case KeyEvent.KEYCODE_BUTTON_3: return BTN_Y;
            case KeyEvent.KEYCODE_BUTTON_5: return BTN_TL;
            case KeyEvent.KEYCODE_BUTTON_6: return BTN_TR;
            case KeyEvent.KEYCODE_BUTTON_7: return BTN_TL;
            case KeyEvent.KEYCODE_BUTTON_8: return BTN_TR;
            case KeyEvent.KEYCODE_BUTTON_9: return BTN_SELECT;
            case KeyEvent.KEYCODE_BUTTON_10: return BTN_START;
            case KeyEvent.KEYCODE_BUTTON_11: return BTN_THUMBL;
            case KeyEvent.KEYCODE_BUTTON_12: return BTN_THUMBR;
            case KeyEvent.KEYCODE_BUTTON_A: return BTN_A;
            case KeyEvent.KEYCODE_BUTTON_B: return BTN_B;
            case KeyEvent.KEYCODE_BUTTON_X: return BTN_X;
            case KeyEvent.KEYCODE_BUTTON_Y: return BTN_Y;
            default: return -1;
        }
    }

    public void close() {
        try { if (fd != null) Os.close(fd); } catch (Exception ignored) {}
        fd = null;
    }
}
