package dev.clownffa.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;

/**
 * Saturation on the hunger bar: the drumstick outline turns gold, one drumstick per 2 saturation
 * (same scale as the hunger bar, like AppleSkin).
 * Saturation is sent to every client by vanilla, so this works on any server.
 */
public final class SaturationHud {

    private static final int GOLD = 0xFFFFC83D;

    /** The drumstick's outline pixels (x, y) inside its 9x9 icon, taken from vanilla's food_empty sprite. */
    private static final int[][] OUTLINE = {
            {2, 0}, {3, 0}, {1, 1}, {4, 1}, {0, 2}, {5, 2}, {0, 3}, {6, 3}, {1, 4}, {6, 4}, {2, 5}, {6, 5},
            {3, 6}, {4, 6}, {5, 6}, {7, 6}, {8, 6}, {6, 7}, {8, 7}, {6, 8}, {7, 8}};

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
        // Each drumstick's own outline turns gold for every 2 saturation it covers (half the outline for 1).
        int right = ctx.getScaledWindowWidth() / 2 + 91;
        int y = ctx.getScaledWindowHeight() - 39;
        for (int i = 0; i < 10; i++) {
            float s = saturation - i * 2;
            if (s < 1f) {
                break;
            }
            int x = right - i * 8 - 9;
            boolean half = s < 2f;
            for (int[] px : OUTLINE) {
                if (half && px[0] < 4) {
                    continue;
                }
                ctx.fill(x + px[0], y + px[1], x + px[0] + 1, y + px[1] + 1, GOLD);
            }
        }
    }
}
