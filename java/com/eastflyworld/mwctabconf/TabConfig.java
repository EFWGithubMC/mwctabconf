package com.eastflyworld.mwctabconf;

import net.minecraftforge.common.config.Configuration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TabConfig {

    private static final Logger LOG = LogManager.getLogger(MWCTabConf.MODID);

    private static final TabConfig INSTANCE = new TabConfig();

    private final TabLayout.Settings settings = new TabLayout.Settings();

    private Path path;
    private long lastModified = Long.MIN_VALUE;
    private long lastSize = -1L;

    private TabConfig() {
    }

    public static TabConfig get() {
        return INSTANCE;
    }

    public TabLayout.Settings settings() {
        return settings;
    }

//    public Path path() {
//        return path;
//    }

    public void init(File configDir) {
        this.path = new File(configDir, "mwctabfix.cfg").toPath();
        load();
    }

    public boolean poll() {
        if (path == null) {
            return false;
        }
        try {
            if (!Files.exists(path)) {
                load();
                return true;
            }
            long modified = Files.getLastModifiedTime(path).toMillis();
            long size = Files.size(path);
            if (modified != lastModified || size != lastSize) {
                load();
                return true;
            }
        } catch (IOException e) {
            LOG.warn("[{}] could not stat {}: {}", MWCTabConf.MODID, path, e.toString());
        }
        return false;
    }

    private void load() {
        try {
            Configuration config = new Configuration(path.toFile());
            config.load();

            settings.enabled = config.getBoolean("enabled", "general", true,
                    "Apply the tab repositioning. false = leave Modern Warfare Cubed's tabs exactly where it put them.");
            settings.posX = config.getInt("posX", "general", 28, -1024, 1024,
                    "X position of MWC tab, in pixels from the inventory GUI's left edge.");
            settings.posY = config.getInt("posY", "general", -28, -1024, 1024,
                    "Y position of MWC tabs, in pixels from the inventory GUI's top edge.");

            settings.debugLog = config.getBoolean("debugLog", "general", false,
                    "Log every inventory tab's class and position to the Forge log each time the inventory opens.");

            if (config.hasChanged()) {
                config.save();
            }
        } catch (Exception e) {
            LOG.warn("[{}] could not read/parse {}: {}", MWCTabConf.MODID, path, e.toString());
        }
        try {
            lastModified = Files.getLastModifiedTime(path).toMillis();
            lastSize = Files.size(path);
        } catch (IOException ignored) {
            lastModified = Long.MIN_VALUE;
            lastSize = -1L;
        }
    }
}
