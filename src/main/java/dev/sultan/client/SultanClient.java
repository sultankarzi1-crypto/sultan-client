package dev.sultan.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;

public final class SultanClient implements ClientModInitializer {
    private static KeyBinding menu, zoom, stash, wire, watch, watchReset;
    private static final ArrayDeque<Long> leftClicks = new ArrayDeque<>(), rightClicks = new ArrayDeque<>();
    private static long watchStart = -1, watchTotal = 0;

    private static KeyBinding key(String id, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.sultan_client." + id,
                InputUtil.Type.KEYSYM, code, KeyBinding.Category.MISC));
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        menu = key("open_menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoom = key("zoom", GLFW.GLFW_KEY_C);
        stash = key("stash_scan", GLFW.GLFW_KEY_O);
        wire = key("tripwire_scan", GLFW.GLFW_KEY_I);
        watch = key("stopwatch", GLFW.GLFW_KEY_K);
        watchReset = key("stopwatch_reset", GLFW.GLFW_KEY_J);
        HudElementRegistry.addLast(Identifier.of("sultan_client", "hud"), (ctx, tick) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient client) {
        if (client.player == null) return;
        while (menu.wasPressed()) client.setScreen(new SultanScreen());
        while (stash.wasPressed()) SultanScanner.scanContainers(client);
        while (wire.wasPressed()) SultanScanner.scanTripwire(client);
        while (watch.wasPressed()) {
            if (watchStart < 0) watchStart = System.currentTimeMillis();
            else { watchTotal += System.currentTimeMillis() - watchStart; watchStart = -1; }
        }
        while (watchReset.wasPressed()) { watchTotal = 0; watchStart = -1; }

        if (Config.of(Mod.SPRINT).on && client.options.forwardKey.isPressed()
                && !client.player.isSneaking() && !client.player.isUsingItem()
                && !client.player.horizontalCollision
                && client.player.getHungerManager().getFoodLevel() > 6) {
            client.player.setSprinting(true);
        }
    }

    public static boolean zooming() { return zoom != null && zoom.isPressed() && Config.of(Mod.ZOOM).on; }

    public static long stopwatchMillis() {
        return watchTotal + (watchStart < 0 ? 0 : System.currentTimeMillis() - watchStart);
    }

    public static void click(int button) {
        if (button == 0) leftClicks.add(System.currentTimeMillis());
        if (button == 1) rightClicks.add(System.currentTimeMillis());
        cps(0); cps(1);
    }

    public static int cps(int button) {
        ArrayDeque<Long> q = button == 0 ? leftClicks : rightClicks;
        long limit = System.currentTimeMillis() - 1000;
        while (!q.isEmpty() && q.peekFirst() < limit) q.pollFirst();
        return q.size();
    }

    public static boolean scanBlocked(MinecraftClient client) {
        if (client.isInSingleplayer() || Config.data.multiplayerScan) return false;
        client.player.sendMessage(Text.literal("[SULTAN] Scans are off in multiplayer. Enable only with the owner's permission."), false);
        return true;
    }
}
