package ru.heroforms.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.heroforms.Form;
import ru.heroforms.client.ClientState;
import java.util.Locale;

@Mixin(AbstractClientPlayer.class)
public abstract class SkinMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void heroforms$skin(CallbackInfoReturnable<PlayerSkin> cir) {
        ClientState.View v = ClientState.get(((AbstractClientPlayer) (Object) this).getUUID());
        if (v == null || v.form == Form.NONE) return;
        Identifier id = ClientState.texture(v.form.name().toLowerCase(Locale.ROOT));
        PlayerSkin old = cir.getReturnValue();
        cir.setReturnValue(new PlayerSkin(new ClientAsset.ResourceTexture(id, id),
                old.cape(), old.elytra(), PlayerModelType.WIDE, old.secure()));
    }
}
