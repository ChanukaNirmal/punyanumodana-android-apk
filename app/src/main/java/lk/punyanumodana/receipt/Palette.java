package lk.punyanumodana.receipt;

final class Palette {
    static final int MAROON = 0xFF64121F;
    static final int MAROON_DARK = 0xFF3E0912;
    static final int MAROON_LIGHT = 0xFF8A2434;
    static final int GOLD = 0xFFD5A021;
    static final int GOLD_LIGHT = 0xFFF0D184;
    static final int CREAM = 0xFFFFF9EE;
    static final int CREAM_DARK = 0xFFF5E8CC;
    static final int INK = 0xFF2D1A12;
    static final int INK_SOFT = 0xFF6B5044;
    static final int WHITE = 0xFFFFFFFF;
    static final int LINE = 0xFFE8DCC4;
    static final int GREEN = 0xFF1F8A50;
    static final int RED = 0xFFB3261E;

    private Palette() {
    }

    static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
    }
}
