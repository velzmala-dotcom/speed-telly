package dev.sprintbridge.client;

/** Small numeric helpers shared by the screens. */
final class Compat {
    private Compat() {}
    static double clamp(double value, double min, double max) { return Math.min(max, Math.max(value, min)); }
    static float clamp(float value, float min, float max) { return Math.min(max, Math.max(value, min)); }
    static int clamp(long value, int min, int max) { return (int) Math.min(max, Math.max(value, min)); }
    static long clamp(long value, long min, long max) { return Math.min(max, Math.max(value, min)); }
}
