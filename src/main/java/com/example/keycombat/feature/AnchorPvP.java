package com.example.keycombat.feature;

import com.example.keycombat.KeyCombatClient;
import com.example.keycombat.mixin.MinecraftClientAccessor;
import com.example.keycombat.util.TimerUtil;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Port tu module KeyAnchor (Meteor Client addon) sang mod Fabric doc lap.
 * Giu phim ANCHOR_KEY (mac dinh X, doi trong Options > Controls) de bat/tat.
 *
 * Co che: nhin vao Respawn Anchor -
 *   - neu charges == 0 -> click bang Glowstone de nap charge
 *   - neu charges > 0  -> click bang kiem (khong dat block/khong dung item)
 *                         de kich no thay vi nap them charge
 * Neu chua co anchor tai vi tri do -> dat 1 cai (yeu cau nhin vao Obsidian/Bedrock
 * cho tuong tu KeyCrystal, o day dat truc tiep tren block dang nhin).
 */
public class AnchorPvP {

    public int delayMs = 50;
    public int restoreDelayTicks = 2;

    private final TimerUtil timer = new TimerUtil();

    private boolean keyPressed = false;
    private boolean isActive = false;
    private int originalSlot = -1;
    private boolean hasPlacedThisCycle = false;
    private boolean pendingRestoreSlot = false;
    private int pendingRestoreTicksLeft = 0;

    public void tick(MinecraftClient client) {
        if (client.currentScreen != null) {
            return;
        }

        boolean currentKeyState = KeyCombatClient.ANCHOR_KEY.isPressed();
        if (currentKeyState && !keyPressed) {
            start(client);
        } else if (!currentKeyState && keyPressed) {
            stop(client);
        } else if (!currentKeyState) {
            hasPlacedThisCycle = false;
        }
        keyPressed = currentKeyState;

        if (isActive && timer.hasElapsedTime(delayMs)) {
            process(client);
            timer.reset();
        }

        if (pendingRestoreSlot) {
            if (pendingRestoreTicksLeft <= 0) {
                restoreOriginalSlot(client);
                pendingRestoreSlot = false;
            } else {
                pendingRestoreTicksLeft--;
            }
        }
    }

    private void start(MinecraftClient client) {
        if (isActive) return;
        isActive = true;
        originalSlot = client.player.getInventory().getSelectedSlot();
        hasPlacedThisCycle = false;
        timer.reset();
    }

    private void stop(MinecraftClient client) {
        if (!isActive) return;
        if (originalSlot != -1) {
            client.player.getInventory().setSelectedSlot(originalSlot);
        }
        isActive = false;
        originalSlot = -1;
        pendingRestoreSlot = false;
        pendingRestoreTicksLeft = 0;
    }

    private void process(MinecraftClient client) {
        World world = client.world;
        PlayerEntity player = client.player;
        if (world == null || player == null) return;

        HitResult hit = client.crosshairTarget;
        if (!(hit instanceof BlockHitResult blockHit)) {
            return;
        }

        BlockPos targetBlock = blockHit.getBlockPos();
        BlockState blockState = world.getBlockState(targetBlock);
        if (blockState.isAir()) {
            return;
        }

        if (blockState.getBlock() == Blocks.RESPAWN_ANCHOR) {
            int charges = blockState.get(RespawnAnchorBlock.CHARGES);
            if (charges > 0) {
                if (swapToSword(client) ) {
                    ((MinecraftClientAccessor) client).invokeDoItemUse();
                    scheduleRestoreOriginalSlot();
                    hasPlacedThisCycle = true;
                }
            } else if (swapToItem(client, Items.GLOWSTONE)) {
                ((MinecraftClientAccessor) client).invokeDoItemUse();
                hasPlacedThisCycle = true;
            }
            return;
        }

        BlockPos placementPos = targetBlock.offset(blockHit.getSide());
        if (isValidAnchorPosition(client, placementPos) && !hasPlacedThisCycle && swapToItem(client, Items.RESPAWN_ANCHOR)) {
            hasPlacedThisCycle = true;
            ((MinecraftClientAccessor) client).invokeDoItemUse();
        }
    }

    private boolean isValidAnchorPosition(MinecraftClient client, BlockPos pos) {
        World world = client.world;
        PlayerEntity player = client.player;
        if (world == null || player == null) return false;
        if (player.getEntityPos().distanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) > 4.5) return false;
        if (!world.getBlockState(pos).isAir()) return false;
        BlockPos playerPos = player.getBlockPos();
        return !pos.equals(playerPos) && !pos.equals(playerPos.up());
    }

    private boolean swapToItem(MinecraftClient client, Item item) {
        PlayerEntity player = client.player;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                player.getInventory().setSelectedSlot(i);
                return true;
            }
        }
        return false;
    }

    private boolean swapToSword(MinecraftClient client) {
        PlayerEntity player = client.player;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.isIn(ItemTags.SWORDS)) {
                player.getInventory().setSelectedSlot(i);
                return true;
            }
        }
        return false;
    }

    private void restoreOriginalSlot(MinecraftClient client) {
        if (originalSlot != -1) {
            client.player.getInventory().setSelectedSlot(originalSlot);
        }
    }

    private void scheduleRestoreOriginalSlot() {
        if (originalSlot != -1) {
            pendingRestoreSlot = true;
            pendingRestoreTicksLeft = restoreDelayTicks;
        }
    }
}
