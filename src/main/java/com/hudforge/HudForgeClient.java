package com.hudforge;

import com.hudforge.screen.EditHudScreen;
import com.hudforge.screen.ElementOptionsScreen;
import com.hudforge.screen.HudMenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class HudForgeClient implements ClientModInitializer {
    public static KeyBinding OPEN;

    @Override
    public void onInitializeClient() {
        Cfg.load();

        OPEN = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hudforge.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.hudforge"));

        // la config también se guarda al cerrar el juego
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> Cfg.save());

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new HudMenuScreen(null));
            }
        });

        // /hudforge  -> menú    /hudforge edit -> modo mover    /hudforge classic -> opciones con botones
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("hudforge")
                        .executes(ctx -> {
                            MinecraftClient mc = MinecraftClient.getInstance();
                            mc.send(() -> mc.setScreen(new HudMenuScreen(null)));
                            return 1;
                        })
                        .then(classic())
                        .then(ClientCommandManager.literal("edit").executes(ctx -> {
                            MinecraftClient mc = MinecraftClient.getInstance();
                            mc.send(() -> mc.setScreen(new EditHudScreen(null)));
                            return 1;
                        }))));
    }

    /** /hudforge classic <hotbar|inventory|quickbar|crosshair|effects|bars> -> opciones con botones clásicos. */
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource> classic() {
        com.mojang.brigadier.builder.LiteralArgumentBuilder<net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource> node =
                ClientCommandManager.literal("classic");
        for (String key : Cfg.KEYS) {
            node = node.then(ClientCommandManager.literal(key).executes(ctx -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                mc.send(() -> mc.setScreen(new ElementOptionsScreen(null, key)));
                return 1;
            }));
        }
        return node;
    }
}
