package com.xboxremap.app;

import android.accessibilityservice.AccessibilityService;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

/**
 * OPCIONAL. Só descarta os botões ORIGINAIS do controle enquanto o remap
 * está ativo, para o jogo não receber cada botão duas vezes (o original +
 * o injetado). Não lê nem grava nada da tela.
 */
public class KeyFilterService extends AccessibilityService {

    @Override
    protected boolean onKeyEvent(KeyEvent e) {
        if (!RemapService.active) return false;
        if (e.getDeviceId() == -1) return false; // evento injetado por nós: deixa passar
        if (!Pad.isPadSource(e.getSource())) return false;
        return Mapping.KEYS.containsKey(e.getScanCode()); // true = consome o original
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
}
