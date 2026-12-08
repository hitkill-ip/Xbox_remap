package com.xboxremap.app;

import android.view.InputDevice;
import android.view.MotionEvent;

/** Utilitários para achar o controle físico. */
final class Pad {
    private Pad() {}

    static boolean isPadSource(int s) {
        return (s & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                || (s & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK;
    }

    static InputDevice find() {
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice d = InputDevice.getDevice(id);
            if (d == null || d.isVirtual()) continue;
            if (isPadSource(d.getSources())) return d;
        }
        return null;
    }

    /** "evCode:min:max;..." para ABS_X,Y,Z,RX,RY,RZ (0..5) */
    static String ranges(InputDevice d) {
        int[] axes = {MotionEvent.AXIS_X, MotionEvent.AXIS_Y, MotionEvent.AXIS_Z,
                MotionEvent.AXIS_RX, MotionEvent.AXIS_RY, MotionEvent.AXIS_RZ};
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < axes.length; i++) {
            InputDevice.MotionRange r = d.getMotionRange(axes[i], InputDevice.SOURCE_JOYSTICK);
            if (r != null) {
                sb.append(i).append(':').append((int) r.getMin()).append(':')
                        .append((int) r.getMax()).append(';');
            }
        }
        return sb.toString();
    }
}
