package dev.sultan.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class HudEditorScreen extends Screen {
    private static final int[] COLORS = {0xFFFFFFFF, 0xFFB58AFF, 0xFFFF6B8A, 0xFF6BFFB0, 0xFFFFD36E, 0xFF6BC8FF};
    private Mod dragging;
    private double offsetX, offsetY;

    public HudEditorScreen() { super(Text.literal("HUD Editor")); }

    private Mod at(double mx, double my) {
        for (Mod mod : Mod.values()) {
            if (!mod.isHud() || !Config.of(mod).on) continue;
            int[] b = Hud.bounds(mod);
            if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) return mod;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        Mod mod = at(click.x(), click.y());
        if (mod == null) return false;
        Config.State s = Config.of(mod);
        if (click.button() == 1) {
            int next = 0;
            for (int i = 0; i < COLORS.length; i++) if (COLORS[i] == s.color) next = (i + 1) % COLORS.length;
            s.color = COLORS[next];
        } else {
            dragging = mod;
            offsetX = click.x() - s.x;
            offsetY = click.y() - s.y;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging == null) return false;
        Config.State s = Config.of(dragging);
        s.x = Math.max(0, Math.min(width - 10, (int) (click.x() - offsetX)));
        s.y = Math.max(0, Math.min(height - 10, (int) (click.y() - offsetY)));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) { dragging = null; Config.save(); return true; }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        Mod mod = at(mx, my);
        if (mod == null) return false;
        Config.State s = Config.of(mod);
        s.scale = Math.max(0.5f, Math.min(3f, s.scale + (float) Math.signum(vertical) * 0.1f));
        return true;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) { }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        for (Mod mod : Mod.values()) {
            if (!mod.isHud() || !Config.of(mod).on) continue;
            int[] b = Hud.bounds(mod);
            ctx.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], 0x557447C9);
            if (Hud.lines(mod).isEmpty()) ctx.drawTextWithShadow(textRenderer, mod.title, b[0] + 3, b[1] + 3, 0xFFAAAAAA);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag: move | Scroll: size | Right click: color | Esc: save",
                width / 2, height - 60, 0xFFFFFFFF);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public void close() { Config.save(); super.close(); }

    @Override
    public boolean shouldPause() { return false; }
}
