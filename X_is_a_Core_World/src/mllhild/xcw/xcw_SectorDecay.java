package mllhild.xcw;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import mllhild.xcw.ids.xcw_Ids;

/**
 * Work in progress: economic decay of the sector over time.
 * Nothing calls this yet, and the "decay" settings in LunaLib have no effect until it is wired up.
 * See SUGGESTIONS.md for a sketch of how to finish it.
 */
public final class xcw_SectorDecay {
    private static final String[] LEVELS = {
            xcw_Ids.SECTOR_DECAY_LV1,
            xcw_Ids.SECTOR_DECAY_LV2,
            xcw_Ids.SECTOR_DECAY_LV3,
    };

    private xcw_SectorDecay() {}

    /** Sets every market in the economy to the given decay level (0 removes decay). */
    public static void setDecayLevelForAllMarkets(int level) {
        for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
            setDecayLevel(market, level);
        }
    }

    /** Replaces any existing decay condition on the market with the given level (0 removes decay). */
    public static void setDecayLevel(MarketAPI market, int level) {
        for (String conditionId : LEVELS) {
            if (market.hasCondition(conditionId)) market.removeCondition(conditionId);
        }
        if (level >= 1 && level <= LEVELS.length) {
            market.addCondition(LEVELS[level - 1]);
        }
    }
}
