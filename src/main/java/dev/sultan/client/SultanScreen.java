package dev.sultan.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class SultanScreen extends Screen {
    private final long opened = System.currentTimeMillis();

    public SultanScreen() { super(Text.literal("SULTAN CLIENT")); }

    @Override
    protected void init() {
        int i = 0;
        for (Mod mod : Mod.values()) {
            add(label(mod), i++, b -> {
                Config.of(mod).on = !Config.of(mod).on;
                Config.save();
                b.setMessage(Text.literal(label(mod)));
            });
        }
        add("HUD EDITOR", i++, b -> client.setScreen(new HudEditorScreen()));
        add("Practice zombie", i++, b -> spawnTarget());
        add("Stash scan", i++, b -> SultanScanner.scanContainers(client));
        add("Base scan", i++, b -> SultanScanner.scanBaseCluster(client));
        add("Tripwire scan", i++, b -> SultanScanner.scanTripwire(client));
        add(scanLabel(), i++, b -> {
            Config.data.multiplayerScan = !Config.data.multiplayerScan;
            Config.save();
            b.setMessage(Text.literal(scanLabel()));
        });
        add("Reset settings", i++, b -> { Config.reset(); clearAndInit(); });
        add("Close", i, b -> close());
    }

    private String label(Mod mod) { return mod.title + ": " + (Config.of(mod).on ? "ON" : "OFF"); }

    private String scanLabel() { return "MP scans: " + (Config.data.multiplayerScan ? "ON" : "OFF"); }

    private void add(String text, int index, ButtonWidget.PressAction action) {
        int x = width / 2 - 196 + (index % 3) * 132;
        int y = 46 + (index / 3) * 22;
        addDrawableChild(ButtonWidget.builder(Text.literal(text), action).dimensions(x, y, 128, 20).build());
    }

    private void spawnTarget() {
        IntegratedServer server = client.getServer();
        if (server == null || client.player == null) {
            if (client.player != null) client.player.sendMessage(Text.literal("[SULTAN] Single-player only."), false);
            return;
        }
        var uuid = client.player.getUuid();
        server.execute(() -> {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(uuid);
            if (p != null) EntityType.ZOMBIE.spawn(p.getEntityWorld(),
                    p.getBlockPos().offset(p.getHorizontalFacing(), 4), SpawnReason.COMMAND);
        });
        close();
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        double t = System.currentTimeMillis() / 900.0;
        int glow = 40 + (int) (30 * Math.sin(t));
        int alpha = (int) Math.min(230, (System.currentTimeMillis() - opened));
        ctx.fillGradient(0, 0, width, height, alpha << 24 | 0x08060E, alpha << 24 | glow << 16 | (glow * 2));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "SULTAN CLIENT", width / 2, 14, 0xFFB58AFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "BUILT DIFFERENT.", width / 2, 28, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
