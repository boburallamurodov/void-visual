package dev.voidvisual.modules.hud;

import dev.voidvisual.setting.BoolSetting;
import dev.voidvisual.setting.ModeSetting;
import dev.voidvisual.ui.HudEditScreen;
import dev.voidvisual.util.Colors;
import dev.voidvisual.util.Draw;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public final class ArmorHud extends HudModule {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final int ROW = 20, BAR_W = 44;

    private final ModeSetting text = add(new ModeSetting("Text", "Numeric", "Numeric", "Percent", "Both", "None"));
    private final BoolSetting background = add(new BoolSetting("Background", true));

    private final int[] lastRem = {-1, -1, -1, -1}, lastMax = {-1, -1, -1, -1}, lastMode = {-1, -1, -1, -1};
    private final String[] cache = {"", "", "", ""};

    public ArmorHud() { super("ArmorHUD", "Armor icons with durability bars at the screen edge.", 4, 90); }

    @Override public int contentW() {
        return switch (text.index) { case 0 -> 76; case 1 -> 58; case 2 -> 104; default -> 50; };
    }
    @Override public int contentH() { return ROW * 4 + 4; }

    @Override
    protected void draw(DrawContext c, float a) {
        boolean editing = mc.currentScreen instanceof HudEditScreen;
        boolean any = false;
        for (EquipmentSlot s : SLOTS) if (!mc.player.getEquippedStack(s).isEmpty()) any = true;
        if (!any && !editing) return;
        int w = contentW();
        if (background.on()) {
            Draw.roundRect(c, 0, 0, w, contentH(), 5, Colors.alpha(Colors.PANEL, 0.82f * a));
            Draw.roundRect(c, 0, 4, 2, contentH() - 4, 1, Colors.alpha(Colors.ACCENT, a));
        }
        for (int i = 0; i < 4; i++) {
            ItemStack st = mc.player.getEquippedStack(SLOTS[i]);
            int ry = 2 + i * ROW;
            if (st.isEmpty()) continue;
            c.drawItem(st, 5, ry + 1);
            int max = st.getMaxDamage();
            if (max <= 0) continue;
            int rem = max - st.getDamage();
            int pct = Math.max(0, Math.min(100, Math.round(rem * 100f / max)));
            int col = Colors.alpha(Colors.DURABILITY[pct], a);
            if (text.index != 3) {
                if (rem != lastRem[i] || max != lastMax[i] || text.index != lastMode[i]) {
                    lastRem[i] = rem; lastMax[i] = max; lastMode[i] = text.index;
                    cache[i] = switch (text.index) {
                        case 0 -> rem + "/" + max;
                        case 1 -> pct + "%";
                        default -> pct + "%  " + rem + "/" + max;
                    };
                }
                c.drawText(mc.textRenderer, cache[i], 26, ry + 2, col, false);
            }
            int bw = Math.min(BAR_W, w - 30);
            Draw.roundRect(c, 26, ry + 13, 26 + bw, ry + 16, 1, Colors.alpha(0xFF0F1117, 0.9f * a));
            int fw = Math.max(1, bw * pct / 100);
            Draw.roundRect(c, 26, ry + 13, 26 + fw, ry + 16, 1, col);
        }
    }
}
