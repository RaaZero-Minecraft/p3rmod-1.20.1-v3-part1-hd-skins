package com.p3rmod.client;

import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.core.PersonaInstance;
import com.p3rmod.core.PersonaSkill;
import com.p3rmod.item.EvokerItem;
import com.p3rmod.world.TartarusManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class PersonaHudOverlay {
    public static final IGuiOverlay HUD_PERSONA = (gui, guiGraphics, partialTick, screenWidth, screenHeight) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        boolean inTartarus = TartarusManager.isInTartarus(mc.player.level());

        if (!EvokerItem.hasEvoker(mc.player)) {
            Font font = mc.font;
            int x = 12;
            int y = screenHeight - 36;
            guiGraphics.fill(x - 4, y - 4, x + 195, y + 24, 0xBB140A14);
            guiGraphics.fill(x - 4, y - 4, x + 195, y - 2, 0xFFFF4466);
            guiGraphics.drawString(font, "§c§l[PERSONA LOCKED] 召喚器未所持", x, y, 0xFF5577);
            guiGraphics.drawString(font, "§7作業台で召喚器をクラフトすると解放されます", x, y + 11, 0xCCCCCC);
            return;
        }

        mc.player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            Font font = mc.font;
            PersonaInstance active = data.getActivePersona();
            PersonaSkill skill = data.getSelectedSkill();

            int x = 12;
            int y = screenHeight - 96;

            guiGraphics.fill(x - 4, y - 4, x + 195, y + 86, 0xBB081426);
            guiGraphics.fill(x - 4, y - 4, x + 195, y - 2, 0xFF22CCFF);

            if (inTartarus) {
                int fl = data.getCurrentTartarusFloor();
                String floorStr = fl == 100 ? "§6§lTARTARUS 100F [屋上・最上層]" : ("§b§lTARTARUS " + fl + "F §7(記録:" + data.getSavedTartarusFloor() + "F)");
                guiGraphics.fill(x - 4, y - 18, x + 195, y - 5, 0xCC061E36);
                guiGraphics.drawString(font, floorStr, x, y - 15, 0x33EEFF);
            }

            String statusTag = data.isSummoned() ? "§b[召喚中]" : "§7[待機]";
            guiGraphics.drawString(font, statusTag + " §f" + active.getSpecies().getJapaneseName()
                    + " §eLv." + active.getLevel(), x, y, 0xFFFFFF);

            guiGraphics.drawString(font, "§3アルカナ: §f" + active.getSpecies().getArcana()
                    + " §7(" + (data.getActiveIndex() + 1) + "/" + data.getStock().size() + ")", x, y + 11, 0xAADDFF);

            guiGraphics.drawString(font, "§e[主人公強化] §f力" + active.getStr() + " 魔" + active.getMag()
                    + " 耐" + active.getEnd() + " 速" + active.getAgi() + " 運" + active.getLuk(), x, y + 22, 0xFFE680);

            int spWidth = (int) (120.0 * data.getCurrentSp() / Math.max(1, data.getMaxSp()));
            guiGraphics.drawString(font, "§bSP", x, y + 34, 0x33DDFF);
            guiGraphics.fill(x + 22, y + 35, x + 142, y + 42, 0xFF10253F);
            guiGraphics.fill(x + 22, y + 35, x + 22 + spWidth, y + 42, 0xFF22CCFF);
            guiGraphics.drawString(font, "§f" + data.getCurrentSp() + "/" + data.getMaxSp(), x + 145, y + 34, 0xFFFFFF);

            int th = data.getTheurgyGauge();
            int thWidth = (int) (120.0 * th / 100.0);
            int thColor = th >= 100 ? 0xFFFFDD33 : 0xFF3388FF;
            guiGraphics.drawString(font, th >= 100 ? "§e§lTH!" : "§9TH", x, y + 45, 0x88CCFF);
            guiGraphics.fill(x + 22, y + 46, x + 142, y + 53, 0xFF10253F);
            guiGraphics.fill(x + 22, y + 46, x + 22 + thWidth, y + 53, thColor);
            guiGraphics.drawString(font, (th >= 100 ? "§e" : "§f") + th + "%", x + 145, y + 45, 0xFFFFFF);

            String costText = skill.isPhysical() ? ("§cHP " + skill.getCost() + "%") : ("§bSP " + skill.getCost());
            guiGraphics.drawString(font, "§e▶ §f" + skill.getJapaneseName() + " §7[" + skill.getElement().getJapaneseName() + "] " + costText, x, y + 58, 0xFFFFFF);

            if (data.getOneMoreTicks() > 0) {
                guiGraphics.drawString(font, "§e§l★ 1 MORE!! [R]で即座に追撃可能！", x, y + 71, 0xFFEE33);
            } else {
                guiGraphics.drawString(font, "§7[G]召喚 [R]技 [X]技切替 [C]ペルソナ [V]必殺", x, y + 71, 0x88AACC);
            }
        });
    };
}
