package com.eastflyworld.mwctabconf;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class TabHandler {

    public static final TabHandler INSTANCE = new TabHandler();

    private static final Logger LOG = LogManager.getLogger(MWCTabConf.MODID);

    private final Map<GuiButton, int[]> basePositions = new IdentityHashMap<>();

    private TabHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.getGui() instanceof GuiInventory)) {
            return;
        }
        GuiInventory gui = (GuiInventory) event.getGui();
        captureBasePositions(event.getButtonList());
        TabConfig.get().poll();
        apply(gui, event.getButtonList());
    }

    @SubscribeEvent
    public void onDrawScreenPre(GuiScreenEvent.DrawScreenEvent.Pre event) {
        if (!(event.getGui() instanceof GuiInventory)) {
            return;
        }
        if (!TabConfig.get().poll()) {
            return;
        }
        List<GuiButton> buttons = getButtonList(event.getGui());
        if (buttons != null && !basePositions.isEmpty()) {
            apply((GuiInventory) event.getGui(), buttons);
        }
    }

    private void captureBasePositions(List<GuiButton> buttons) {
        basePositions.clear();
        for (GuiButton button : buttons) {
            if (TabLayout.isMwcTab(button)) {
                basePositions.put(button, new int[]{button.x, button.y});
            }
        }
    }

    private void apply(GuiInventory gui, List<GuiButton> buttons) {
        TabLayout.Settings cfg = TabConfig.get().settings();
        try {
            int moved = TabLayout.layout(buttons, basePositions, gui.getGuiLeft(), gui.getGuiTop(), cfg);
            if (cfg.debugLog) {
                logLayout(buttons, gui, moved);
            }
        } catch (Throwable t) {
            LOG.error("[{}] tab layout failed", MWCTabConf.MODID, t);
        }
    }

    private static void logLayout(List<GuiButton> buttons, GuiInventory gui, int moved) {
        StringBuilder sb = new StringBuilder();
        sb.append("inventory guiLeft=").append(gui.getGuiLeft())
                .append(" guiTop=").append(gui.getGuiTop())
                .append(" moved=").append(moved);
        for (GuiButton button : buttons) {
            if (TabLayout.isMwcTab(button)) {
                sb.append("\n  ").append(button.getClass().getSimpleName())
                        .append(" x=").append(button.x)
                        .append(" y=").append(button.y)
                        .append(" w=").append(button.width)
                        .append(" h=").append(button.height)
                        .append(" enabled=").append(button.enabled);
            }
        }
        LOG.info("[{}] {}", MWCTabConf.MODID, sb);
    }

    private static List<GuiButton> getButtonList(GuiScreen gui) {
        try {
            return ObfuscationReflectionHelper.getPrivateValue(GuiScreen.class, gui, "buttonList", "field_146292_n");
        } catch (Throwable t) {
            LOG.warn("[{}] could not read GuiScreen.buttonList: {}", MWCTabConf.MODID, t.toString());
            return null;
        }
    }
}
