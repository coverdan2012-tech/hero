package ru.heroforms.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import ru.heroforms.Net;

public class HeroClient implements ClientModInitializer {
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("heroforms", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.heroforms.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        KeyMapping ability = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.heroforms.ability", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ClientState.tick(mc);
            while (menu.consumeClick()) if (mc.player != null) mc.setScreen(new HeroScreen());
            while (ability.consumeClick()) if (mc.player != null) ClientPlayNetworking.send(new Net.Action(-1));
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.Sync.TYPE, (payload, ctx) ->
                ctx.client().execute(() -> ClientState.apply(payload)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> ClientState.clear(mc));
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof AvatarRenderer<?>) helper.register(new ExtrasLayer((RenderLayerParent) renderer));
        });
    }
}
