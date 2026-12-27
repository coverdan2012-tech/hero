package ru.heroforms.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import ru.heroforms.Form;

/** Пузо Никиты и хвосты Лиры. Хвосты жёстко закреплены на голове, поэтому не болтаются. */
public class ExtrasLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final ModelPart belly = box(-4.5f, 4f, -6f, 9, 8, 5);
    private final ModelPart leftTail = box(4f, -7f, 0f, 2, 14, 3);
    private final ModelPart rightTail = box(-6f, -7f, 0f, 2, 14, 3);

    public ExtrasLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) { super(parent); }

    private static ModelPart box(float x, float y, float z, int w, int h, int d) {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("box", CubeListBuilder.create().texOffs(0, 0).addBox(x, y, z, w, h, d), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
        if (state.isInvisible || Minecraft.getInstance().level == null) return;
        Entity entity = Minecraft.getInstance().level.getEntity(state.id);
        if (entity == null) return;
        ClientState.View v = ClientState.get(entity.getUUID());
        if (v == null) return;
        if (v.form == Form.NIKITA) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            draw(belly, "belly", pose, collector, light);
            pose.popPose();
        } else if (v.form == Form.LIRA) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            draw(leftTail, "tail", pose, collector, light);
            draw(rightTail, "tail", pose, collector, light);
            pose.popPose();
        }
    }

    private void draw(ModelPart part, String texture, PoseStack pose, SubmitNodeCollector collector, int light) {
        collector.submitModelPart(part, pose, RenderTypes.entityCutoutNoCull(ClientState.texture(texture)),
                light, OverlayTexture.NO_OVERLAY, null);
    }
}
