package com.example.keycombat.util;

public class TimerUtil {
    private long lastTime = System.currentTimeMillis();

    public void reset() {
        lastTime = System.currentTimeMillis();
    }

    public boolean hasElapsedTime(long millis) {
        return System.currentTimeMillis() - lastTime >= millis;
    }
}
