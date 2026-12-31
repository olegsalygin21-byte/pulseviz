package com.example.pulsevisuals;

import java.util.HashMap;
import java.util.Map;

/** Frame rate independent smoothing toward a target value. */
public final class Anim {
    private static final Map<String, float[]> VALUES = new HashMap<>();
    private static final Map<String, Long> TIMES = new HashMap<>();

    private Anim() {}

    public static float get(String key, float target, float start) {
        long now = System.nanoTime();
        float[] v = VALUES.computeIfAbsent(key, k -> new float[] {start});
        float dt = (now - TIMES.getOrDefault(key, now)) / 1_000_000_000f;
        TIMES.put(key, now);
        if (!Config.get("animations")) v[0] = target;
        else v[0] += (target - v[0]) * (1f - (float) Math.exp(-Math.min(dt, 0.1f) * Settings.get("anim_speed")));
        return v[0];
    }

    public static float get(String key, float target) {
        return get(key, target, target);
    }

    public static void reset(String key) {
        VALUES.remove(key);
        TIMES.remove(key);
    }

    public static int mix(int a, int b, float t) {
        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = (a >>> shift) & 0xFF;
            int to = (b >>> shift) & 0xFF;
            result |= (Math.round(from + (to - from) * Math.clamp(t, 0f, 1f)) & 0xFF) << shift;
        }
        return result;
    }
}
