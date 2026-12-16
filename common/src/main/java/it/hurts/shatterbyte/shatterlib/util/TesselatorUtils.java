package it.hurts.shatterbyte.shatterlib.util;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.shatterlib.ShatterLib;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import java.awt.Color;
import java.util.function.Function;

public class TesselatorUtils {
    private static final EntityRenderPipelineVariant TRAIL_VARIANT = new EntityRenderPipelineVariant(
            "shatterlib_trail",
            new ColorTargetState(BlendFunction.LIGHTNING),
            DepthStencilState.DEFAULT,
            EntityRenderPipelineVariant.Lighting.PER_FACE,
            true,
            true,
            true,
            true,
            false,
            false,
            false,
            false,
            true
    );

    public static final RenderPipeline TRAIL_PIPELINE = RenderPipelines.entity(
            new RenderPipelines.EntityParameters(TRAIL_VARIANT, null)
    );
    private static final RenderPipeline OIT_DEPTH_BOUNDS_TRAIL_PIPELINE = RenderPipelines.entity(
            new RenderPipelines.EntityParameters(TRAIL_VARIANT, OitStage.DEPTH_BOUNDS)
    );
    private static final RenderPipeline OIT_TRANSMITTANCE_TRAIL_PIPELINE = RenderPipelines.entity(
            new RenderPipelines.EntityParameters(TRAIL_VARIANT, OitStage.TRANSMITTANCE)
    );
    private static final RenderPipeline OIT_ACCUMULATE_TRAIL_PIPELINE = RenderPipelines.entity(
            new RenderPipelines.EntityParameters(TRAIL_VARIANT, OitStage.ACCUMULATE)
    );

    @Nullable
    private static RenderPipeline getTrailPipeline(@Nullable OitStage oitStage) {
        if (oitStage == null) {
            return TRAIL_PIPELINE;
        }

        return switch (oitStage) {
            case DEPTH_BOUNDS -> OIT_DEPTH_BOUNDS_TRAIL_PIPELINE;
            case TRANSMITTANCE -> OIT_TRANSMITTANCE_TRAIL_PIPELINE;
            case ACCUMULATE -> OIT_ACCUMULATE_TRAIL_PIPELINE;
        };
    }

    private static final Function<Identifier, RenderType> RENDER_TYPE_FUNCTION = Util.memoize(
            (identifier) -> {
                RenderSetup renderSetup = RenderSetup.builder(TesselatorUtils::getTrailPipeline)
                        .withTexture("Sampler0", identifier)
                        .useLightmap()
                        .useOverlay()
                        .affectsCrumbling()
                        .sortOnUpload()
                        .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                        .createRenderSetup();
                return RenderType.create("shatterlib_trail", renderSetup);
            }
    );

    public static final RenderType TRAIL = RENDER_TYPE_FUNCTION.apply(Identifier.fromNamespaceAndPath(ShatterLib.MOD_ID, "textures/trail.png"));

    public static void drawFullQuadWithColor(VertexConsumer tes, Matrix4f matrix4f, float pos1X, float pos1Y, float pos1Z, float pos2X,
                                             float pos2Y, float pos2Z, float pos3X, float pos3Y, float pos3Z, float pos4X, float pos4Y,
                                             float pos4Z, Color color) {

        if (matrix4f != null) {
            tes.addVertex(matrix4f, pos1X, pos1Y, pos1Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(matrix4f, pos2X, pos2Y, pos2Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(matrix4f, pos3X, pos3Y, pos3Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(matrix4f, pos4X, pos4Y, pos4Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

            tes.addVertex(matrix4f, pos4X, pos4Y, pos4Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(matrix4f, pos3X, pos3Y, pos3Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(matrix4f, pos2X, pos2Y, pos2Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(matrix4f, pos1X, pos1Y, pos1Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        } else {
            tes.addVertex(pos1X, pos1Y, pos1Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(pos2X, pos2Y, pos2Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(pos3X, pos3Y, pos3Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(pos4X, pos4Y, pos4Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());

            tes.addVertex(pos4X, pos4Y, pos4Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(pos3X, pos3Y, pos3Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(pos2X, pos2Y, pos2Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            tes.addVertex(pos1X, pos1Y, pos1Z).setColor(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
        }
    }

    public static void drawQuadGradient(VertexConsumer buf, Matrix4f mat,
                                        Vec3 p1, Vec3 p2, Vec3 p3, Vec3 p4,
                                        Color c1, Color c2) {

        int light = LightCoordsUtil.FULL_BRIGHT;

        float nx = 0;
        float ny = 1;
        float nz = 0;

        vertex(buf, mat, (float)p1.x,(float)p1.y,(float)p1.z,c1,0,0,light,nx,ny,nz);
        vertex(buf, mat, (float)p2.x,(float)p2.y,(float)p2.z,c1,1,0,light,nx,ny,nz);
        vertex(buf, mat, (float)p3.x,(float)p3.y,(float)p3.z,c2,1,1,light,nx,ny,nz);
        vertex(buf, mat, (float)p4.x,(float)p4.y,(float)p4.z,c2,0,1,light,nx,ny,nz);
    }

    private static void vertex(VertexConsumer buf, Matrix4f mat,
                               float x, float y, float z,
                               Color c,
                               float u, float v,
                               int light,
                               float nx, float ny, float nz) {

        buf.addVertex(mat, x, y, z)
                .setColor(c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha())
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(nx, ny, nz);
    }
}
