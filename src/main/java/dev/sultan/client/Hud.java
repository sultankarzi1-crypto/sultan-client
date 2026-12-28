package dev.sultan.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public final class Hud {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    static List<String> lines(Mod mod) {
        MinecraftClient c = MinecraftClient.getInstance();
        List<String> out = new ArrayList<>();
        switch (mod) {
            case FPS -> out.add(c.getCurrentFps() + " FPS");
            case COORDS -> out.add("XYZ " + c.player.getBlockX() + " " + c.player.getBlockY() + " " + c.player.getBlockZ());
            case KEYS -> {
                out.add("    " + key(c.options.forwardKey.isPressed(), "W"));
                out.add(key(c.options.leftKey.isPressed(), "A") + " " + key(c.options.backKey.isPressed(), "S")
                        + " " + key(c.options.rightKey.isPressed(), "D"));
                out.add(key(c.options.jumpKey.isPressed(), "SPACE"));
            }
            case CPS -> out.add("CPS " + SultanClient.cps(0) + " | " + SultanClient.cps(1));
            case ARMOR -> {
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                        EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    ItemStack s = c.player.getEquippedStack(slot);
                    if (!s.isEmpty()) out.add(s.getName().getString()
                            + (s.isDamageable() ? " " + (s.getMaxDamage() - s.getDamage()) : ""));
                }
            }
            case PING -> {
                PlayerListEntry e = c.getNetworkHandler().getPlayerListEntry(c.player.getUuid());
                out.add("Ping " + (e == null ? "?" : e.getLatency()) + " ms");
            }
            case DIRECTION -> out.add("Facing " + c.player.getHorizontalFacing().asString().toUpperCase());
            case CLOCK -> out.add(LocalTime.now().format(TIME));
            case POTION -> {
                for (StatusEffectInstance e : c.player.getStatusEffects()) {
                    int sec = e.getDuration() / 20;
                    out.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1)
                            + (e.isInfinite() ? "" : String.format(" %d:%02d", sec / 60, sec % 60)));
                }
            }
            case STOPWATCH -> {
                long t = SultanClient.stopwatchMillis();
                out.add(String.format("%02d:%02d.%d", t / 60000, t / 1000 % 60, t / 100 % 10));
            }
            case COOLDOWN -> out.add("Attack " + (int) (c.player.getAttackCooldownProgress(0f) * 100) + "%");
            default -> { }
        }
        return out;
    }

    private static String key(boolean pressed, String label) { return pressed ? "[" + label + "]" : " " + label + " "; }

    /** Returns {x, y, width, height} on screen. */
    static int[] bounds(Mod mod) {
        Config.State s = Config.of(mod);
        List<String> lines = lines(mod);
        int w = 60;
        for (String line : lines) w = Math.max(w, MinecraftClient.getInstance().textRenderer.getWidth(line));
        return new int[]{s.x, s.y, (int) ((w + 6) * s.scale), (int) ((Math.max(1, lines.size()) * 10 + 4) * s.scale)};
    }

    static void render(DrawContext ctx) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.options.hudHidden) return;
        for (Mod mod : Mod.values()) {
            Config.State s = Config.of(mod);
            if (!mod.isHud() || !s.on) continue;
            List<String> lines = lines(mod);
            if (lines.isEmpty()) continue;
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(s.x, s.y);
            ctx.getMatrices().scale(s.scale, s.scale);
            int y = 3;
            for (String line : lines) {
                ctx.drawTextWithShadow(c.textRenderer, line, 3, y, s.color);
                y += 10;
            }
            ctx.getMatrices().popMatrix();
        }
    }
}
