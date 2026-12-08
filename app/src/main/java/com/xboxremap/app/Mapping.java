package com.xboxremap.app;

import android.view.KeyEvent;
import android.view.MotionEvent;
import java.util.HashMap;
import java.util.Map;

/** Tabelas de mapeamento. Edite aqui se o teste mostrar códigos diferentes. */
public final class Mapping {
    private Mapping() {}

    /** código evdev (BTN_*) -> KeyEvent.KEYCODE_BUTTON_* */
    public static final Map<Integer, Integer> KEYS = new HashMap<>();
    /** código evdev (ABS_*) -> MotionEvent.AXIS_* */
    public static final Map<Integer, Integer> AXES = new HashMap<>();

    static {
        // Padrão gamepad do Linux
        KEYS.put(304, KeyEvent.KEYCODE_BUTTON_A);
        KEYS.put(305, KeyEvent.KEYCODE_BUTTON_B);
        KEYS.put(307, KeyEvent.KEYCODE_BUTTON_X);
        KEYS.put(308, KeyEvent.KEYCODE_BUTTON_Y);
        KEYS.put(310, KeyEvent.KEYCODE_BUTTON_L1);
        KEYS.put(311, KeyEvent.KEYCODE_BUTTON_R1);
        KEYS.put(312, KeyEvent.KEYCODE_BUTTON_L2);
        KEYS.put(313, KeyEvent.KEYCODE_BUTTON_R2);
        KEYS.put(314, KeyEvent.KEYCODE_BUTTON_SELECT);
        KEYS.put(315, KeyEvent.KEYCODE_BUTTON_START);
        KEYS.put(316, KeyEvent.KEYCODE_BUTTON_MODE);
        KEYS.put(317, KeyEvent.KEYCODE_BUTTON_THUMBL);
        KEYS.put(318, KeyEvent.KEYCODE_BUTTON_THUMBR);

        // Padrão "joystick" genérico (BTN_TRIGGER, BTN_THUMB, ...)
        KEYS.put(288, KeyEvent.KEYCODE_BUTTON_A);
        KEYS.put(289, KeyEvent.KEYCODE_BUTTON_B);
        KEYS.put(290, KeyEvent.KEYCODE_BUTTON_X);
        KEYS.put(291, KeyEvent.KEYCODE_BUTTON_Y);
        KEYS.put(292, KeyEvent.KEYCODE_BUTTON_L1);
        KEYS.put(293, KeyEvent.KEYCODE_BUTTON_R1);
        KEYS.put(294, KeyEvent.KEYCODE_BUTTON_L2);
        KEYS.put(295, KeyEvent.KEYCODE_BUTTON_R2);
        KEYS.put(296, KeyEvent.KEYCODE_BUTTON_SELECT);
        KEYS.put(297, KeyEvent.KEYCODE_BUTTON_START);
        KEYS.put(298, KeyEvent.KEYCODE_BUTTON_THUMBL);
        KEYS.put(299, KeyEvent.KEYCODE_BUTTON_THUMBR);

        // Analógicos
        AXES.put(0, MotionEvent.AXIS_X);          // ABS_X
        AXES.put(1, MotionEvent.AXIS_Y);          // ABS_Y
        AXES.put(3, MotionEvent.AXIS_Z);          // ABS_RX -> AXIS_Z
        AXES.put(4, MotionEvent.AXIS_RZ);         // ABS_RY -> AXIS_RZ
        AXES.put(2, MotionEvent.AXIS_LTRIGGER);   // ABS_Z  -> AXIS_LTRIGGER
        AXES.put(5, MotionEvent.AXIS_RTRIGGER);   // ABS_RZ -> AXIS_RTRIGGER
        AXES.put(16, MotionEvent.AXIS_HAT_X);     // ABS_HAT0X
        AXES.put(17, MotionEvent.AXIS_HAT_Y);     // ABS_HAT0Y
    }
}
