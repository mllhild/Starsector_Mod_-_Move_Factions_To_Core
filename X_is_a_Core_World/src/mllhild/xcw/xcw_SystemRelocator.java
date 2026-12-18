package mllhild.xcw;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.impl.campaign.procgen.NebulaEditor;
import com.fs.starfarer.api.impl.campaign.procgen.StarSystemGenerator;
import com.fs.starfarer.api.impl.campaign.terrain.BaseTiledTerrain;
import com.fs.starfarer.api.impl.campaign.terrain.HyperspaceTerrainPlugin;
import com.fs.starfarer.api.util.Misc;
import mllhild.xcw.ids.xcw_Ids;
import mllhild.xcw.settings.xcw_Settings;
import org.apache.log4j.Logger;

import java.util.List;
import java.util.Random;

/**
 * Moves star systems around hyperspace right after a new sector is generated,
 * then (optionally) gives markets an accessibility bonus based on their new
 * distance from the centre of the map.
 */
public class xcw_SystemRelocator {
    private static final Logger log = Logger.getLogger(xcw_SystemRelocator.class);

    /** Centre of the ring used by Move_Inhabited_To_Core (roughly the vanilla core). */
    private static final float CORE_CENTER_X = -5000f;
    private static final float CORE_CENTER_Y = -5000f;

    /** Half width / half height of the area All_Random scatters systems into. */
    private static final float RANDOM_HALF_WIDTH = 80000f;
    private static final float RANDOM_HALF_HEIGHT = 40000f;

    /** How many positions to try before accepting one that is too close to a neighbour. */
    private static final int MAX_PLACEMENT_ATTEMPTS = 10;

    /** Access bonus level n is used below (n + 1) * 10000 distance; below 5000 there is none. */
    private static final float NO_BONUS_DISTANCE = 5000f;
    private static final float BONUS_STEP_DISTANCE = 10000f;

    private final xcw_Settings settings;
    // Seeded by the sector generator, so the same sector seed gives the same layout.
    private final Random random = StarSystemGenerator.random != null ? StarSystemGenerator.random : new Random();

    public xcw_SystemRelocator(xcw_Settings settings) {
        this.settings = settings;
    }

    public void run() {
        String mode = settings.mode;
        if (xcw_Ids.MODE_MOVE_INHABITED_TO_CORE.equals(mode)) {
            moveInhabitedToRing(CORE_CENTER_X, CORE_CENTER_Y);
        } else if (xcw_Ids.MODE_ALL_RANDOM_TO_CORE.equals(mode)) {
            moveInhabitedToRing(0f, 0f);
        } else if (xcw_Ids.MODE_ALL_RANDOM.equals(mode)) {
            scatterAllSystems();
        } else {
            log.info("X is a Core World: distribution is '" + mode + "', leaving the sector unchanged.");
            return;
        }
        addAccessBonusToMarkets();
    }

    // ------------------------------------------------------------------
    // Distribution modes
    // ------------------------------------------------------------------

    private void moveInhabitedToRing(float centerX, float centerY) {
        int moved = 0;
        for (StarSystemAPI system : Global.getSector().getStarSystems()) {
            if (!isInhabited(system)) continue;
            placeInRing(system, centerX, centerY, settings.minDistanceInhabited);
            clearHyperspaceNebula(system);
            moved++;
        }
        log.info("X is a Core World: moved " + moved + " inhabited systems.");
    }

    private void scatterAllSystems() {
        List<StarSystemAPI> systems = Global.getSector().getStarSystems();
        for (StarSystemAPI system : systems) {
            system.getLocation().set(randomX(), randomY());
        }
        for (StarSystemAPI system : systems) {
            int minDistance = isInhabited(system) ? settings.minDistanceInhabited : settings.minDistanceUninhabited;
            for (int attempt = 0; attempt < MAX_PLACEMENT_ATTEMPTS
                    && distanceToClosestSystem(system) < minDistance; attempt++) {
                system.getLocation().set(randomX(), randomY());
            }
        }
        for (StarSystemAPI system : systems) {
            clearHyperspaceNebula(system);
        }
        log.info("X is a Core World: scattered " + systems.size() + " systems.");
    }

    private void placeInRing(StarSystemAPI system, float centerX, float centerY, float minDistance) {
        for (int attempt = 0; attempt < MAX_PLACEMENT_ATTEMPTS; attempt++) {
            float radius = settings.radiusMin + random.nextFloat() * (settings.radiusMax - settings.radiusMin);
            double angle = random.nextDouble() * Math.PI * 2.0;
            float x = centerX + (float) Math.cos(angle) * radius;
            float y = centerY + (float) Math.sin(angle) * radius;
            system.getLocation().set(x, y);
            if (distanceToClosestSystem(system) >= minDistance) return;
        }
        // Gave up: keep the last position even though it is a bit crowded.
    }

    // ------------------------------------------------------------------
    // Accessibility bonus
    // ------------------------------------------------------------------

    private void addAccessBonusToMarkets() {
        if (!settings.accessBonusInhabited && !settings.accessBonusAll) return;

        for (StarSystemAPI system : Global.getSector().getStarSystems()) {
            String conditionId = accessBonusConditionFor(system);
            if (conditionId == null) continue;

            for (PlanetAPI planet : system.getPlanets()) {
                MarketAPI market = planet.getMarket();
                if (market == null) continue;
                boolean inhabited = !market.isPlanetConditionMarketOnly();
                if (inhabited && !settings.accessBonusInhabited) continue;
                if (!inhabited && !settings.accessBonusAll) continue;
                if (market.hasCondition(conditionId)) continue;
                market.addCondition(conditionId);
            }
        }
    }

    /** Returns the access bonus condition for a system's distance from the map centre, or null for none. */
    private static String accessBonusConditionFor(StarSystemAPI system) {
        float distance = system.getLocation().length();
        if (distance < NO_BONUS_DISTANCE) return null;
        int level = (int) (distance / BONUS_STEP_DISTANCE); // 5000-9999 -> 0, 10000-19999 -> 1, ...
        level = Math.min(level, xcw_Ids.SECTOR_ACCESS.length - 1);
        return xcw_Ids.SECTOR_ACCESS[level];
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** A system counts as inhabited when at least one planet has a real (non condition-only) market. */
    private static boolean isInhabited(StarSystemAPI system) {
        for (PlanetAPI planet : system.getPlanets()) {
            MarketAPI market = planet.getMarket();
            if (market != null && !market.isPlanetConditionMarketOnly()) return true;
        }
        return false;
    }

    private static float distanceToClosestSystem(StarSystemAPI system) {
        float closest = Float.MAX_VALUE;
        for (StarSystemAPI other : Global.getSector().getStarSystems()) {
            if (other == system) continue;
            float distance = Misc.getDistance(system.getLocation(), other.getLocation());
            if (distance < closest) closest = distance;
        }
        return closest;
    }

    private float randomX() {
        return (random.nextFloat() - 0.5f) * 2f * RANDOM_HALF_WIDTH;
    }

    private float randomY() {
        return (random.nextFloat() - 0.5f) * 2f * RANDOM_HALF_HEIGHT;
    }

    /** Clears the hyperspace nebula around a system's new position so its jump points are not buried. */
    private static void clearHyperspaceNebula(StarSystemAPI system) {
        HyperspaceTerrainPlugin plugin = (HyperspaceTerrainPlugin) Misc.getHyperspaceTerrain().getPlugin();
        NebulaEditor editor = new NebulaEditor((BaseTiledTerrain) plugin);
        float minRadius = plugin.getTileSize() * 0.5f;
        float radius = system.getMaxRadiusInHyperspace();
        float x = system.getLocation().x;
        float y = system.getLocation().y;
        editor.clearArc(x, y, 0f, radius + minRadius * 0.5f, 0f, 360f);
        editor.clearArc(x, y, 0f, radius + minRadius, 0f, 360f, 0.25f);
    }
}
