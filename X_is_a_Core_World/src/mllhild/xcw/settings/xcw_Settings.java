package mllhild.xcw.settings;

import lunalib.lunaSettings.LunaSettings;
import mllhild.xcw.ids.xcw_Ids;

/**
 * Reads the LunaLib settings once, with safe fallbacks so a missing or broken
 * setting can never crash new game creation with a NullPointerException.
 */
public final class xcw_Settings {
    public final String mode;
    public final int radiusMin;
    public final int radiusMax;
    public final int minDistanceInhabited;
    public final int minDistanceUninhabited;
    public final boolean accessBonusInhabited;
    public final boolean accessBonusAll;
    public final boolean decayEnabled;
    public final int decaySpeed;

    private xcw_Settings() {
        mode = getString(xcw_Ids.SETTING_MODE, xcw_Ids.MODE_MOVE_INHABITED_TO_CORE);
        int min = getInt(xcw_Ids.SETTING_RADIUS_MIN, 300);
        int max = getInt(xcw_Ids.SETTING_RADIUS_MAX, 13000);
        // The sliders allow min > max; swap instead of crashing in Random.nextInt.
        radiusMin = Math.min(min, max);
        radiusMax = Math.max(min, max);
        minDistanceInhabited = getInt(xcw_Ids.SETTING_MIN_DIST_INHABITED, 200);
        minDistanceUninhabited = getInt(xcw_Ids.SETTING_MIN_DIST_UNINHABITED, 200);
        accessBonusInhabited = getBoolean(xcw_Ids.SETTING_ACCESS_BONUS_INHABITED, false);
        accessBonusAll = getBoolean(xcw_Ids.SETTING_ACCESS_BONUS_ALL, false);
        decayEnabled = getBoolean(xcw_Ids.SETTING_DECAY_ENABLED, false);
        decaySpeed = getInt(xcw_Ids.SETTING_DECAY_SPEED, 50);
    }

    public static xcw_Settings load() {
        return new xcw_Settings();
    }

    @Override
    public String toString() {
        return "mode=" + mode
                + ", radius=" + radiusMin + ".." + radiusMax
                + ", minDistanceInhabited=" + minDistanceInhabited
                + ", minDistanceUninhabited=" + minDistanceUninhabited
                + ", accessBonusInhabited=" + accessBonusInhabited
                + ", accessBonusAll=" + accessBonusAll
                + ", decayEnabled=" + decayEnabled
                + ", decaySpeed=" + decaySpeed;
    }

    private static String getString(String key, String fallback) {
        String value = LunaSettings.getString(xcw_Ids.MOD_ID, key);
        return value == null ? fallback : value.trim();
    }

    private static int getInt(String key, int fallback) {
        Integer value = LunaSettings.getInt(xcw_Ids.MOD_ID, key);
        return value == null ? fallback : value;
    }

    private static boolean getBoolean(String key, boolean fallback) {
        Boolean value = LunaSettings.getBoolean(xcw_Ids.MOD_ID, key);
        return value == null ? fallback : value;
    }
}
