package com.xboxremap.app;

import android.system.Os;
import android.system.OsConstants;
import java.io.FileDescriptor;

// Cria um controle VIRTUAL que o jogo vê como Xbox
// Nome: Xbox Wireless Controller | VID: 045E | PID: 02D1
public class XboxVirtualPad {
    public static final int VID_XBOX = 0x045E;
    public static final int PID_XBOX = 0x02D1;
    public static final String NAME_XBOX = "Xbox Wireless Controller";

    private FileDescriptor fd;
    private boolean created = false;

    public boolean isCreated() { return created; }
    public boolean create() {
        try {
            fd = Os.open("/dev/uinput", OsConstants.O_RDWR, 0);
            // Aqui o GamepadUserService vai chamar o setup nativo
            // Por enquanto só abre o dispositivo, o ioctl vai no próximo pedaço
            created = (fd != null);
            return created;
        } catch (Exception e) {
            e.printStackTrace();
            created = false;
            return false;
        }
    }

    public void sendButton(int xboxCode, boolean pressed) {
        // Vai ser ligado no GamepadUserService depois
        // xboxCode = ex: 304 = A, 305 = B, etc.
    }

    public void sendAxis(int axis, float value) {
        // axis = ex: 0 = LX, 1 = LY, 3 = RX, 4 = RY
    }
    public void destroy() {
        try {
            if (fd != null) Os.close(fd);
        } catch (Exception ignored) {}
        fd = null;
        created = false;
    }
}
