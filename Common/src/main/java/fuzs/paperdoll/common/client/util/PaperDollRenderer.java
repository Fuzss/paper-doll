package fuzs.paperdoll.common.client.util;

import fuzs.paperdoll.common.PaperDoll;
import fuzs.paperdoll.common.client.handler.PaperDollHandler;
import fuzs.paperdoll.common.config.ClientConfig;
import fuzs.puzzleslib.common.api.client.renderer.v2.RenderStateExtraData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.OptionalInt;

public class PaperDollRenderer {
    public static final ContextKey<OptionalInt> MODEL_ALPHA_KEY = new ContextKey<>(PaperDoll.id("model_alpha"));

    /**
     * @see net.minecraft.client.gui.screens.social.EntityPortraitWidget#extractEntityInInventoryFollowsMouse(GuiGraphicsExtractor,
     *         int, int, int, int, float, float, float, EntityRenderState)
     */
    public static void extractEntityInInventory(GuiGraphicsExtractor guiGraphics, int x1, int y1, int x2, int y2, int scale, float yOffset, LivingEntity livingEntity, float partialTick) {
        Quaternionf rotation = new Quaternionf().rotateZ(Mth.PI);
        Quaternionf overrideCameraAngle = new Quaternionf().rotateX(15.0F * Mth.DEG_TO_RAD);
        rotation.mul(overrideCameraAngle);
        LivingEntityRenderState state = extractCustomRenderState(livingEntity, partialTick);
        state.bodyRot = 180.0F + PaperDollHandler.getDefaultRotationDegrees();
        state.xRot = PaperDollHandler.getEntityXRot(state);
        state.yRot = PaperDollHandler.getEntityYRot(partialTick);
        state.boundingBoxWidth = state.boundingBoxWidth / state.scale;
        state.boundingBoxHeight = state.boundingBoxHeight / state.scale;
        state.scale = 1.0F;
        Vector3f vector3f = new Vector3f(0.0F, state.boundingBoxHeight / 2.0F + yOffset, 0.0F);
        guiGraphics.entity(state, scale, vector3f, rotation, overrideCameraAngle, x1, y1, x2, y2);
    }

    private static LivingEntityRenderState extractCustomRenderState(LivingEntity livingEntity, float partialTick) {
        LivingEntityRenderState state = extractRenderState(livingEntity, partialTick);
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        double alpha = PaperDoll.CONFIG.get(ClientConfig.class).modelTransparency;
        if (alpha < 1.0) {
            RenderStateExtraData.set(state, MODEL_ALPHA_KEY, OptionalInt.of(ARGB.as8BitChannel((float) alpha)));
        }

        return state;
    }

    /**
     * @see net.minecraft.client.gui.screens.social.EntityPortraitWidget#extractRenderState(Entity)
     */
    private static LivingEntityRenderState extractRenderState(LivingEntity livingEntity, float partialTick) {
        EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderer<? super LivingEntity, ?> entityRenderer = entityRenderDispatcher.getRenderer(livingEntity);
        LivingEntityRenderState state = (LivingEntityRenderState) entityRenderer.createRenderState(livingEntity,
                partialTick);
        state.shadowPieces.clear();
        state.outlineColor = 0;
        return state;
    }
}
