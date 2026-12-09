package com.xboxremap.app;

import android.view.KeyEvent;
import android.view.MotionEvent;

public class XboxVirtualPad {
    public float axisLT = 0f;
    public float axisRT = 0f;
    public float hatX = 0f;
    public float hatY = 0f;

    // Traduz TODOS os botões PS2 -> Xbox
    public static int translateButton(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_BUTTON_1: return KeyEvent.KEYCODE_BUTTON_A;
            case KeyEvent.KEYCODE_BUTTON_2: return KeyEvent.KEYCODE_BUTTON_B;
            case KeyEvent.KEYCODE_BUTTON_4: return KeyEvent.KEYCODE_BUTTON_X;
            case KeyEvent.KEYCODE_BUTTON_3: return KeyEvent.KEYCODE_BUTTON_Y;
            case KeyEvent.KEYCODE_BUTTON_5: return KeyEvent.KEYCODE_BUTTON_L1;
            case KeyEvent.KEYCODE_BUTTON_6: return KeyEvent.KEYCODE_BUTTON_R1;
            case KeyEvent.KEYCODE_BUTTON_9: return KeyEvent.KEYCODE_BUTTON_SELECT;
            case KeyEvent.KEYCODE_BUTTON_10: return KeyEvent.KEYCODE_BUTTON_START;
            case KeyEvent.KEYCODE_BUTTON_11: return KeyEvent.KEYCODE_BUTTON_THUMBL;
            case KeyEvent.KEYCODE_BUTTON_12: return KeyEvent.KEYCODE_BUTTON_THUMBR;
            default: return keyCode;
        }
    }

    public boolean onKeyDown(int keyCode) {
        // L2/R2 viram Axis, não botão
        if (keyCode == KeyEvent.KEYCODE_BUTTON_7) { axisLT = 1.0f; return true; }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_8) { axisRT = 1.0f; return true; }
        // Resto vira botão Xbox
        int xbox = translateButton(keyCode);
        // aqui você dispara o evento xbox
        return true;
    }

    public boolean onKeyUp(int keyCode) {
        if (keyCode == KeyEvent.KEYCODE_BUTTON_7) { axisLT = 0f; return true; }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_8) { axisRT = 0f; return true; }
        return true;
    }

    public boolean onGenericMotionEvent(MotionEvent event) {
        axisLT = event.getAxisValue(MotionEvent.AXIS_LTRIGGER);
        axisRT = event.getAxisValue(MotionEvent.AXIS_RTRIGGER);
        hatX = event.getAxisValue(MotionEvent.AXIS_HAT_X);
        hatY = event.getAxisValue(MotionEvent.AXIS_HAT_Y);
        return true;
    }

    public float getAxis(int axis) {
        if (axis == MotionEvent.AXIS_LTRIGGER) return axisLT;
        if (axis == MotionEvent.AXIS_RTRIGGER) return axisRT;
        if (axis == MotionEvent.AXIS_HAT_X) return hatX;
        if (axis == MotionEvent.AXIS_HAT_Y) return hatY;
        return 0f;
    }
}
