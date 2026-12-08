package dev.clownffa.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;

/**
 * Saturation on the hunger bar: a thin gold frame around each drumstick, one drumstick per 2 saturation
 * (same scale as the hunger bar, like AppleSkin).
 * Saturation is sent to every client by vanilla, so this works on any server.
 */
public final class SaturationHud {

    private static final int GOLD = 0xC0FFC83D;

    private SaturationHud() {
    }

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.options.hudHidden || mc.interactionManager == null
                || !mc.interactionManager.hasStatusBars()) {
            return;
        }
        if (player.getVehicle() instanceof LivingEntity) {
            return; // vanilla shows the mount's health instead of the hunger bar
        }
        float saturation = player.getHungerManager().getSaturationLevel();

        // hunger bar: 10 icons of 9x9 px, 8 px apart, drawn right to left from centre + 91, top at height - 39.
        // Each drumstick gets a thin gold frame for every 2 saturation it covers (half frame for 1).
        int right = ctx.getScaledWindowWidth() / 2 + 91;
        int y = ctx.getScaledWindowHeight() - 39;
        for (int i = 0; i < 10; i++) {
            float s = saturation - i * 2;
            if (s < 1f) {
                break;
            }
            int x = right - i * 8 - 9;
            int w = s >= 2f ? 9 : 5;
            ctx.fill(x, y, x + w, y + 1, GOLD);
            ctx.fill(x, y + 8, x + w, y + 9, GOLD);
            ctx.fill(x, y, x + 1, y + 9, GOLD);
            ctx.fill(x + w - 1, y, x + w, y + 9, GOLD);
        }
    }
}
