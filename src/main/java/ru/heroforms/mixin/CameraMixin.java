package ru.heroforms.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.heroforms.client.ClientState;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yRot, float xRot);
    @Shadow protected abstract void setPosition(Vec3 pos);
    @Shadow protected abstract void move(float forward, float up, float left);
    @Shadow private float getMaxZoom(float zoom) { throw new AssertionError(); }

    @Inject(method = "setup", at = @At("TAIL"))
    private void heroforms$side(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!ClientState.sideView() || mc.player == null) return;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        setRotation(mc.player.getViewYRot(pt) + 90f, 5f);
        setPosition(mc.player.getEyePosition(pt));
        move(-getMaxZoom(4f), 0f, 0f);
    }
}
