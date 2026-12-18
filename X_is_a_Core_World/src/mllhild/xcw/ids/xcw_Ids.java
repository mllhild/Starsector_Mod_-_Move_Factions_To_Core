package mllhild.xcw.ids;

/** Central place for every id string the mod uses, so typos cannot creep in. */
public final class xcw_Ids {
    private xcw_Ids() {}

    public static final String MOD_ID = "xcw";

    // Market conditions (must match data/campaign/market_conditions.csv)
    public static final String SECTOR_DECAY_LV1 = "xcw_sector_decay_lv1";
    public static final String SECTOR_DECAY_LV2 = "xcw_sector_decay_lv2";
    public static final String SECTOR_DECAY_LV3 = "xcw_sector_decay_lv3";

    /** Index 0 is access bonus level 1, index 6 is level 7. */
    public static final String[] SECTOR_ACCESS = {
            "xcw_access_lv1",
            "xcw_access_lv2",
            "xcw_access_lv3",
            "xcw_access_lv4",
            "xcw_access_lv5",
            "xcw_access_lv6",
            "xcw_access_lv7",
    };

    // LunaLib setting ids (must match data/config/LunaSettings.csv)
    public static final String SETTING_MODE = "xcwRadio";
    public static final String SETTING_RADIUS_MAX = "radiusMax";
    public static final String SETTING_RADIUS_MIN = "radiusMin";
    public static final String SETTING_MIN_DIST_INHABITED = "interInhabitedSystemDistanceMin";
    public static final String SETTING_MIN_DIST_UNINHABITED = "interNonInhabitedSystemDistanceMin";
    public static final String SETTING_DECAY_ENABLED = "decayBoolean";
    public static final String SETTING_DECAY_SPEED = "decayInt";
    public static final String SETTING_ACCESS_BONUS_INHABITED = "accessbonusBoolean";
    public static final String SETTING_ACCESS_BONUS_ALL = "accessbonusallBoolean";

    // Values of the distribution radio setting
    public static final String MODE_NONE = "None";
    public static final String MODE_MOVE_INHABITED_TO_CORE = "Move_Inhabited_To_Core";
    public static final String MODE_ALL_RANDOM_TO_CORE = "All_Random_To_Core";
    public static final String MODE_ALL_RANDOM = "All_Random";
}
