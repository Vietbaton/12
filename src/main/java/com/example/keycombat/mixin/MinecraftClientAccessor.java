package com.example.keycombat.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * MinecraftClient.doAttack() va doItemUse() la private, dung de gia lap
 * dung 1 lan bam chuot trai/phai (giong het khi nguoi choi tu click).
 * Neu ban build ma bao loi "cannot find target method", nghia la ten method
 * nay da doi trong build Yarn ban dang dung -> mo MinecraftClient.class da
 * deobfuscate (qua genSources) va tim lai 2 method private khong tham so,
 * kieu void, duoc goi tu handleInputEvents()/tick().
 */
@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {

    @Invoker("doAttack")
    void invokeDoAttack();

    @Invoker("doItemUse")
    void invokeDoItemUse();
}
