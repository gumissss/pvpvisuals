package com.example.pvpvisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class PvpVisualsClient implements ClientModInitializer {
    // Kolory ARGB - zmien na swoje
    static final int THEME_1 = 0xFFB400FF; // fioletowy
    static final int THEME_2 = 0xFF00E1FF; // cyan
    static final int BG      = 0xA0000000;

    static boolean enabled = true;
    static LivingEntity lastTarget;
    static long lastTargetTime;
    static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pvpvisuals.toggle", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.pvpvisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("PvP Visuals: " + (enabled ? "ON" : "OFF")), true);
                }
            }
            if (client.crosshairTarget != null
                    && client.crosshairTarget.getType() == HitResult.Type.ENTITY
                    && ((EntityHitResult) client.crosshairTarget).getEntity() instanceof LivingEntity le) {
                lastTarget = le;
                lastTargetTime = System.currentTimeMillis();
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (enabled && world.isClient && entity instanceof LivingEntity) {
                for (int i = 0; i < 12; i++) {
                    double dx = (world.random.nextDouble() - 0.5) * 0.6;
                    double dy = world.random.nextDouble() * 0.5;
                    double dz = (world.random.nextDouble() - 0.5) * 0.6;
                    world.addParticle(ParticleTypes.END_ROD,
                            entity.getX(), entity.getBodyY(0.6), entity.getZ(),
                            dx, dy, dz);
                }
            }
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register(PvpVisualsClient::render);
    }

    private static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!enabled || mc.player == null || mc.options.hudHidden) return;

        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        // Ring crosshair
        int cx = w / 2, cy = h / 2, r = 7;
        for (int i = 0; i < 32; i++) {
            double a = Math.PI * 2 * i / 32;
            int x = cx + (int) Math.round(Math.cos(a) * r);
            int y = cy + (int) Math.round(Math.sin(a) * r);
            ctx.fill(x, y, x + 1, y + 1, i % 2 == 0 ? THEME_1 : THEME_2);
        }

        // Target HUD (widoczny 3 s po ostatnim spojrzeniu na cel)
        LivingEntity t = lastTarget;
        if (t == null || !t.isAlive() || System.currentTimeMillis() - lastTargetTime > 3000) return;

        int bw = 120, bh = 34;
        int x = cx + 20, y = cy + 20;
        ctx.fill(x, y, x + bw, y + bh, BG);
        ctx.fill(x, y, x + bw, y + 1, THEME_1);

        ctx.drawText(mc.textRenderer, t.getName(), x + 4, y + 5, 0xFFFFFFFF, true);

        float hp = t.getHealth(), max = Math.max(1f, t.getMaxHealth());
        int barW = bw - 8;
        int filled = (int) (barW * Math.min(1f, hp / max));
        ctx.fill(x + 4, y + 20, x + 4 + barW, y + 26, 0xFF333333);
        ctx.fill(x + 4, y + 20, x + 4 + filled, y + 26, THEME_2);
        ctx.drawText(mc.textRenderer, String.format("%.1f HP", hp), x + 4, y + 26 - 1 + 1, 0xFFAAAAAA, false);
    }
}
