package com.example.keycombat.feature;

import com.example.keycombat.KeyCombatClient;
import com.example.keycombat.mixin.MinecraftClientAccessor;
import com.example.keycombat.util.TimerUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Port tu module KeyCrystal (Meteor Client addon) sang mod Fabric doc lap.
 * Giu phim CRYSTAL_KEY (mac dinh C, doi trong Options > Controls) de bat/tat.
 */
public class CrystalPvP {

    // ---- "settings" - chinh truc tiep o day, hoac tu lam config json sau ----
    public boolean antiSuicide = true;
    public boolean antiWeakness = true;
    public boolean stopOnKill = false;
    public int placeChancePercent = 100;
    public int breakChancePercent = 100;
    public int minBreakDelayMs = 50;
    public int maxBreakDelayMs = 100;
    public int minPlaceDelayMs = 30;
    public int maxPlaceDelayMs = 80;
    // --------------------------------------------------------------------

    private final TimerUtil breakTimer = new TimerUtil();
    private final TimerUtil placeTimer = new TimerUtil();
    private final Random random = new Random();

    private boolean keyPressed = false;
    private boolean isActive = false;
    private int originalSlot = -1;
    private boolean hasPlacedObsidian = false;
    private long currentBreakDelay;
    private long currentPlaceDelay;

    public void tick(MinecraftClient client) {
        if (client.currentScreen != null) {
            return;
        }
        if (minBreakDelayMs >= maxBreakDelayMs) {
            minBreakDelayMs = maxBreakDelayMs - 1;
        }
        if (minPlaceDelayMs >= maxPlaceDelayMs) {
            minPlaceDelayMs = maxPlaceDelayMs - 1;
        }

        boolean currentKeyState = KeyCombatClient.CRYSTAL_KEY.isPressed();
        if (currentKeyState && !keyPressed) {
            start(client);
        } else if (!currentKeyState && keyPressed) {
            stop(client);
        }
        keyPressed = currentKeyState;

        if (isActive) {
            process(client);
        }
    }

    private void start(MinecraftClient client) {
        if (isActive) return;
        isActive = true;
        originalSlot = client.player.getInventory().getSelectedSlot();
        hasPlacedObsidian = false;
        resetDelays();
    }

    private void stop(MinecraftClient client) {
        if (!isActive) return;
        if (originalSlot != -1) {
            client.player.getInventory().setSelectedSlot(originalSlot);
        }
        isActive = false;
        originalSlot = -1;
        hasPlacedObsidian = false;
        resetDelays();
    }

    private void resetDelays() {
        breakTimer.reset();
        placeTimer.reset();
        if (minBreakDelayMs >= maxBreakDelayMs) maxBreakDelayMs = minBreakDelayMs + 1;
        if (minPlaceDelayMs >= maxPlaceDelayMs) maxPlaceDelayMs = minPlaceDelayMs + 1;
        currentBreakDelay = minBreakDelayMs + random.nextInt(maxBreakDelayMs - minBreakDelayMs);
        currentPlaceDelay = minPlaceDelayMs + random.nextInt(maxPlaceDelayMs - minPlaceDelayMs);
    }

    private void process(MinecraftClient client) {
        PlayerEntity player = client.player;
        World world = client.world;
        if (player == null || world == null) return;

        if (antiSuicide && !player.isOnGround()) {
            return;
        }
        if (stopOnKill && isDeadPlayerNearby(client)) {
            return;
        }

        int randomInt = random.nextInt(100) + 1;
        HitResult hit = client.crosshairTarget;

        if (hit instanceof EntityHitResult entityHit) {
            if (breakTimer.hasElapsedTime(currentBreakDelay) && entityHit.getEntity() instanceof EndCrystalEntity crystal) {
                if (randomInt <= breakChancePercent) {
                    if (player.getEntityPos().distanceTo(crystal.getEntityPos()) <= 6.0) {
                        if (antiWeakness && player.hasStatusEffect(StatusEffects.WEAKNESS)) {
                            swapToWeapon(client);
                        }
                        ((MinecraftClientAccessor) client).invokeDoAttack();
                        breakTimer.reset();
                        currentBreakDelay = randomLong(minBreakDelayMs, maxBreakDelayMs);
                    }
                    return;
                }
            }
        }

        if (hit instanceof BlockHitResult blockHit) {
            if (placeTimer.hasElapsedTime(currentPlaceDelay)) {
                BlockPos targetBlock = blockHit.getBlockPos();
                Direction side = blockHit.getSide();
                BlockPos placementPos = targetBlock.offset(side);

                if (isObsidianOrBedrock(world, targetBlock) && isValidCrystalPosition(client, placementPos) && randomInt <= placeChancePercent) {
                    if (hasItemInHotbar(player, Items.END_CRYSTAL)) {
                        swapToItem(player, Items.END_CRYSTAL);
                        ((MinecraftClientAccessor) client).invokeDoItemUse();
                        placeTimer.reset();
                        currentPlaceDelay = randomLong(minPlaceDelayMs, maxPlaceDelayMs);
                    }
                } else if (isValidPosition(client, placementPos) && !hasPlacedObsidian
                        && !world.getBlockState(placementPos.down()).isAir()
                        && hasItemInHotbar(player, Items.OBSIDIAN)) {
                    swapToItem(player, Items.OBSIDIAN);
                    ((MinecraftClientAccessor) client).invokeDoItemUse();
                    hasPlacedObsidian = true;
                    placeTimer.reset();
                    currentPlaceDelay = randomLong(minPlaceDelayMs, maxPlaceDelayMs);
                }
            }
        }
    }

    private long randomLong(int min, int max) {
        if (max <= min) return min;
        return min + random.nextInt(max - min);
    }

    private void swapToWeapon(MinecraftClient client) {
        PlayerEntity player = client.player;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.isIn(ItemTags.SWORDS)) {
                player.getInventory().setSelectedSlot(i);
                return;
            }
        }
    }

    private boolean hasItemInHotbar(PlayerEntity player, net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) return true;
        }
        return false;
    }

    private void swapToItem(PlayerEntity player, net.minecraft.item.Item item) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                player.getInventory().setSelectedSlot(i);
                return;
            }
        }
    }

    private boolean isValidPosition(MinecraftClient client, BlockPos pos) {
        World world = client.world;
        PlayerEntity player = client.player;
        if (world == null) return false;
        if (player.getEntityPos().distanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) > 4.5) return false;
        if (!world.getBlockState(pos).isAir()) return false;
        BlockPos playerPos = player.getBlockPos();
        return !pos.equals(playerPos) && !pos.equals(playerPos.up());
    }

    private boolean isObsidianOrBedrock(World world, BlockPos pos) {
        var block = world.getBlockState(pos).getBlock();
        return block == net.minecraft.block.Blocks.OBSIDIAN || block == net.minecraft.block.Blocks.BEDROCK;
    }

    private boolean isValidCrystalPosition(MinecraftClient client, BlockPos pos) {
        World world = client.world;
        PlayerEntity player = client.player;
        if (world == null) return false;
        if (player.getEntityPos().distanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) > 4.5) return false;
        if (!world.getBlockState(pos).isAir()) return false;
        if (!world.getBlockState(pos.up()).isAir()) return false;
        BlockPos playerPos = player.getBlockPos();
        return !pos.equals(playerPos) && !pos.equals(playerPos.up())
                && !pos.up().equals(playerPos) && !pos.up().equals(playerPos.up());
    }

    private boolean isDeadPlayerNearby(MinecraftClient client) {
        World world = client.world;
        PlayerEntity self = client.player;
        if (world == null) return false;
        for (PlayerEntity e : world.getPlayers()) {
            if (e == self) continue;
            boolean deadOrRemoved = e.isRemoved() || e.getHealth() <= 0.0f;
            if (!deadOrRemoved) continue;
            if (e.squaredDistanceTo(self) < 36.0) return true;
        }
        return false;
    }
}
