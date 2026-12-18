package mllhild.xcw.conditions;

import com.fs.starfarer.api.impl.campaign.econ.BaseMarketConditionPlugin;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

/**
 * Flat accessibility bonus that offsets a market being moved away from the core.
 * Each level is a tiny subclass; the class names are kept so existing saves still load.
 */
public abstract class xcw_AccessBonusBase extends BaseMarketConditionPlugin {
    // No instance fields on purpose: condition plugins can be saved, and fields that old saves
    // don't have would load as 0. Everything is derived from level() instead.

    /** 1 to 7. Each level adds 10% accessibility. */
    protected abstract int level();

    private float accessibilityBonus() {
        return level() * 0.10f;
    }

    @Override
    public void apply(String id) {
        market.getAccessibilityMod().modifyFlat(id, accessibilityBonus(), "X Core Access Bonus Lv " + level());
    }

    @Override
    public void unapply(String id) {
        market.getAccessibilityMod().unmodify(id);
    }

    @Override
    protected void createTooltipAfterDescription(TooltipMakerAPI tooltip, boolean expanded) {
        tooltip.addSpacer(8f);
        tooltip.addPara("Adds accessibility to offset the distance from the core caused by the reshuffle.", 10f);
        tooltip.addSpacer(8f);
        tooltip.addPara("%s accessibility", 0f, Misc.getHighlightColor(), "+" + Math.round(accessibilityBonus() * 100f) + "%");
        tooltip.addSpacer(8f);
    }
}
