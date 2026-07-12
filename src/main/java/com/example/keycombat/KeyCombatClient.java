package com.example.keycombat;

import com.example.keycombat.feature.AnchorPvP;
import com.example.keycombat.feature.CrystalPvP;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class KeyCombatClient implements ClientModInitializer {

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("keycombat", "keycombat"));

    // doi phim trong game_options.txt hoac Options > Controls sau khi cai mod
    public static final KeyBinding CRYSTAL_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.keycombat.crystal",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            CATEGORY
    ));

    public static final KeyBinding ANCHOR_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.keycombat.anchor",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            CATEGORY
    ));

    private final CrystalPvP crystalPvP = new CrystalPvP();
    private final AnchorPvP anchorPvP = new AnchorPvP();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                return;
            }
            crystalPvP.tick(client);
            anchorPvP.tick(client);
        });
    }
}
