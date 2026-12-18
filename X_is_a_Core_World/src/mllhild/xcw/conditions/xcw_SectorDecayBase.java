package mllhild.xcw.conditions;

import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MutableCommodityQuantity;
import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Economic decay: less income, accessibility, stability and output of key goods.
 * Each level is a tiny subclass; the class names are kept so existing saves still load.
 */
public abstract class xcw_SectorDecayBase extends BaseMarketConditionPlugin {
    private static final Set<String> AFFECTED_COMMODITIES = new HashSet<String>(Arrays.asList(
            Commodities.SHIPS,
            Commodities.FUEL,
            Commodities.HEAVY_MACHINERY,
            Commodities.RARE_METALS));

    // Values per level; index 0 is level 1. Level 3 income/accessibility are kept as they were
    // (-20% income, -40% accessibility) even though they break the pattern; see SUGGESTIONS.md.
    private static final float[] INCOME_MULT = {-0.10f, -0.20f, -0.20f};
    private static final float[] ACCESSIBILITY_MOD = {-0.10f, -0.20f, -0.40f};
    private static final int[] STABILITY_MOD = {-1, -2, -3};
    private static final int[] SUPPLY_MOD = {-1, -2, -3};

    // No instance fields on purpose: condition plugins can be saved, and fields that old saves
    // don't have would load as 0. Everything is derived from level() instead.

    /** 1 to 3. */
    protected abstract int level();

    private int index() {
        return Math.max(1, Math.min(level(), INCOME_MULT.length)) - 1;
    }

    @Override
    public void apply(String id) {
        int i = index();
        String label = "Sector Decay Lv" + level();
        for (Industry industry : market.getIndustries()) {
            for (MutableCommodityQuantity supply : industry.getAllSupply()) {
                if (AFFECTED_COMMODITIES.contains(supply.getCommodityId())) {
                    supply.getQuantity().modifyFlat(id, SUPPLY_MOD[i], label);
                }
            }
        }
        market.getIncomeMult().modifyMult(id, 1f + INCOME_MULT[i], label);
        market.getAccessibilityMod().modifyFlat(id, ACCESSIBILITY_MOD[i], label);
        market.getStability().modifyFlat(id, STABILITY_MOD[i], label);
    }

    @Override
    public void unapply(String id) {
        // Remove exactly what apply() added (the old code removed the wrong modifier and leaked supply penalties).
        for (Industry industry : market.getIndustries()) {
            for (MutableCommodityQuantity supply : industry.getAllSupply()) {
                supply.getQuantity().unmodify(id);
            }
        }
        market.getIncomeMult().unmodify(id);
        market.getAccessibilityMod().unmodify(id);
        market.getStability().unmodify(id);
    }

    @Override
    protected void createTooltipAfterDescription(TooltipMakerAPI tooltip, boolean expanded) {
        int i = index();
        tooltip.addSpacer(8f);
        tooltip.addPara("%s income", 0f, Misc.getHighlightColor(), Math.round(INCOME_MULT[i] * 100f) + "%");
        tooltip.addSpacer(8f);
        tooltip.addPara("%s accessibility", 0f, Misc.getHighlightColor(), Math.round(ACCESSIBILITY_MOD[i] * 100f) + "%");
        tooltip.addSpacer(8f);
        tooltip.addPara("%s stability", 0f, Misc.getHighlightColor(), String.valueOf(STABILITY_MOD[i]));
        tooltip.addSpacer(8f);
        tooltip.addPara("%s production of ship hulls, heavy machinery, rare metals and fuel", 0f,
                Misc.getHighlightColor(), String.valueOf(SUPPLY_MOD[i]));
    }
}
