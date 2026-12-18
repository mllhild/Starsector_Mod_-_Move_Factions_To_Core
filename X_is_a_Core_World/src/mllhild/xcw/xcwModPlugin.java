package mllhild.xcw;

import com.fs.starfarer.api.BaseModPlugin;
import mllhild.xcw.settings.xcw_Settings;
import org.apache.log4j.Logger;

public class xcwModPlugin extends BaseModPlugin {
    private static final Logger log = Logger.getLogger(xcwModPlugin.class);

    @Override
    public void onNewGameAfterEconomyLoad() {
        xcw_Settings settings = xcw_Settings.load();
        log.info("X is a Core World: relocating star systems with settings: " + settings);
        new xcw_SystemRelocator(settings).run();
    }
}
