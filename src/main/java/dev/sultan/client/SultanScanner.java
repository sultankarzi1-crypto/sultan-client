package dev.sultan.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

/** Manual, nearby scans only. No background world-wide scanning. */
public final class SultanScanner {
    private SultanScanner() {}

    public static void scanContainers(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        if (SultanClient.scanBlocked(client)) return;
        int x = client.player.getBlockX();
        int y = client.player.getBlockY();
        int z = client.player.getBlockZ();
        List<BlockPos> found = new ArrayList<>();

        for (BlockPos pos : BlockPos.iterate(x - 16, y - 8, z - 16,
                x + 16, y + 8, z + 16)) {
            BlockState state = client.world.getBlockState(pos);
            Block block = state.getBlock();
            if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST
                    || block == Blocks.BARREL || block == Blocks.ENDER_CHEST
                    || block instanceof ShulkerBoxBlock) {
                found.add(pos.toImmutable());
                if (found.size() >= 20) break;
            }
        }

        client.player.sendMessage(Text.literal("§d[SULTAN] §fNearby containers: " + found.size()
                + (found.size() == 20 ? "+ (display limit)" : "")), false);
        for (BlockPos pos : found) {
            client.player.sendMessage(Text.literal("§7• " + pos.getX() + ", "
                    + pos.getY() + ", " + pos.getZ()), false);
        }
    }

    public static void scanBaseCluster(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        if (SultanClient.scanBlocked(client)) return;
        int x = client.player.getBlockX();
        int y = client.player.getBlockY();
        int z = client.player.getBlockZ();
        List<BlockPos> found = new ArrayList<>();

        for (BlockPos pos : BlockPos.iterate(x - 16, y - 8, z - 16,
                x + 16, y + 8, z + 16)) {
            Block block = client.world.getBlockState(pos).getBlock();
            if (block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST
                    || block == Blocks.BARREL || block == Blocks.ENDER_CHEST
                    || block instanceof ShulkerBoxBlock) {
                found.add(pos.toImmutable());
                if (found.size() >= 20) break;
            }
        }

        String assessment = found.size() >= 3 ? "possible container cluster" : "no obvious cluster";
        client.player.sendMessage(Text.literal("§d[SULTAN] §fBase scan: " + assessment
                + " (" + found.size() + (found.size() == 20 ? "+" : "") + " containers listed)"), false);
        for (BlockPos pos : found) {
            client.player.sendMessage(Text.literal("§7• " + pos.getX() + ", "
                    + pos.getY() + ", " + pos.getZ()), false);
        }
    }

    public static void scanTripwire(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        if (SultanClient.scanBlocked(client)) return;
        int x = client.player.getBlockX();
        int y = client.player.getBlockY();
        int z = client.player.getBlockZ();
        List<BlockPos> found = new ArrayList<>();

        for (BlockPos pos : BlockPos.iterate(x - 16, y - 8, z - 16,
                x + 16, y + 8, z + 16)) {
            Block block = client.world.getBlockState(pos).getBlock();
            if (block == Blocks.TRIPWIRE || block == Blocks.TRIPWIRE_HOOK) {
                found.add(pos.toImmutable());
                if (found.size() >= 20) break;
            }
        }

        client.player.sendMessage(Text.literal("§d[SULTAN] §fNearby tripwire blocks: " + found.size()
                + (found.size() == 20 ? "+ (display limit)" : "")), false);
        for (BlockPos pos : found) {
            client.player.sendMessage(Text.literal("§7• " + pos.getX() + ", "
                    + pos.getY() + ", " + pos.getZ()), false);
        }
    }
}
