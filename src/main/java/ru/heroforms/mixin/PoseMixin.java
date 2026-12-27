package ru.heroforms.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.heroforms.client.ClientState;

@Mixin(PlayerModel.class)
public abstract class PoseMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void heroforms$pose(AvatarRenderState state, CallbackInfo ci) {
        if (Minecraft.getInstance().level == null) return;
        Entity e = Minecraft.getInstance().level.getEntity(state.id);
        if (e == null) return;
        ClientState.View v = ClientState.get(e.getUUID());
        if (v == null) return;
        PlayerModel m = (PlayerModel) (Object) this;
        float wave = (float) Math.sin(state.ageInTicks * 0.3f);
        if (v.anim == 1) {          // превращение: руки плавно вверх и в стороны
            float k = Math.min(1f, (60 - v.ticks) / 20f);
            m.rightArm.xRot = 0; m.leftArm.xRot = 0;
            m.rightArm.zRot = 2.5f * k + wave * 0.1f;
            m.leftArm.zRot = -2.5f * k - wave * 0.1f;
            m.head.xRot = -0.3f * k;
        } else if (v.anim == 2) {   // поправляет волосы правой рукой
            m.rightArm.xRot = -2.6f + wave * 0.25f;
            m.rightArm.zRot = -0.35f;
            m.head.zRot = 0.15f;
        } else if (v.flying) {      // полёт
            m.rightArm.zRot = 0.9f + wave * 0.1f;
            m.leftArm.zRot = -0.9f - wave * 0.1f;
            m.rightLeg.xRot = 0.15f; m.leftLeg.xRot = 0.35f;
        }
    }
}
