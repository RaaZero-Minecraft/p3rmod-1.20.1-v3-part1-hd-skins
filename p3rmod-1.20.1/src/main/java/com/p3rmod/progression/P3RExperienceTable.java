package com.p3rmod.progression;

/**
 * Protagonist EXP curve. Entry n is the EXP needed to advance from level n to n+1.
 * Vanilla Minecraft XP is not used by this progression system.
 */
public final class P3RExperienceTable {
    public static final int MAX_LEVEL = 250;
    private static final int[] NEXT_EXP = new int[MAX_LEVEL + 1];

    static {
        NEXT_EXP[0] = 0;
        for (int level = 1; level < MAX_LEVEL; level++) {
            NEXT_EXP[level] = (int) Math.ceil(8.0 + 1.15 * level + 0.43 * level * level);
        }
        NEXT_EXP[MAX_LEVEL] = 0;
    }

    private P3RExperienceTable() {}

    public static int getNextExp(int level) {
        if (level >= MAX_LEVEL) return 0;
        return NEXT_EXP[Math.max(1, level)];
    }

    public static long getCumulativeExp(int targetLevel) {
        int target = Math.max(1, Math.min(MAX_LEVEL, targetLevel));
        long total = 0;
        for (int level = 1; level < target; level++) total += NEXT_EXP[level];
        return total;
    }

    /** Ordinary shadow award: one quarter of the next-level requirement at enemy level. */
    public static int getShadowExp(int enemyLevel) {
        int level = Math.max(1, Math.min(MAX_LEVEL - 1, enemyLevel));
        return Math.max(2, NEXT_EXP[level] / 4);
    }
}
