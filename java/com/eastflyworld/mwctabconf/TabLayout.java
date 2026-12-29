package com.eastflyworld.mwctabconf;

import net.minecraft.client.gui.GuiButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class TabLayout {

    public static final int TAB_WIDTH = 28;

    public static final int TAB_HEIGHT = 32;

    public static final String MWC_TAB_CLASS = "com.paneedah.weaponlib.inventory.InventoryTab";

    private TabLayout() {
    }


    public static final class Settings {

        public boolean enabled = true;

        public int manualX = 56;

        public int manualY = -28;

        public int extraX = 0;

        public int extraY = 0;

        public boolean moveSelectedTab = false;

        public boolean debugLog = false;
    }

    public static boolean inherits(Class<?> type, String fqn) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            if (c.getName().equals(fqn)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isMwcTab(GuiButton button) {
        return inherits(button.getClass(), MWC_TAB_CLASS);
    }

    public static int layout(List<GuiButton> buttons, Map<GuiButton, int[]> basePositions,
                             int guiLeft, int guiTop, Settings cfg) {
        List<GuiButton> mwcTabs = new ArrayList<>();
        for (GuiButton button : buttons) {
            if (isMwcTab(button)) {
                mwcTabs.add(button);
            }
        }
        if (mwcTabs.isEmpty()) {
            return -1;
        }

        for (GuiButton tab : mwcTabs) {
            int[] base = basePositions.get(tab);
            if (base != null) {
                tab.x = base[0];
                tab.y = base[1];
            }
        }
        if (!cfg.enabled) {
            return 0;
        }

        int anchorX;
        int anchorY;

        anchorX = guiLeft + cfg.manualX + cfg.extraX;
        anchorY = guiTop + cfg.manualY + cfg.extraY;

        int moved = 0;
        for (GuiButton tab : mwcTabs) {
            if (!cfg.moveSelectedTab && !tab.enabled) {
                continue; // the selected ("you are here") tab keeps the vanilla tab slot at guiLeft
            }
            tab.x = anchorX + moved * TAB_WIDTH;
            tab.y = anchorY;
            moved++;
        }
        return moved;
    }
}
