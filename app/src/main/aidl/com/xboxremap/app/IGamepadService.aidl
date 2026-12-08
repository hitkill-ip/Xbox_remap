package com.xboxremap.app;

interface IGamepadService {
    void destroy() = 16777114;
    String listDevices() = 1;
    boolean start(String nameHint, String ranges) = 2;
    void stop() = 3;
    String status() = 4;
}
