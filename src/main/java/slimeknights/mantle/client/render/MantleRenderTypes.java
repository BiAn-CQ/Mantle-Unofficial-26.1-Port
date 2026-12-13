package slimeknights.mantle.client.render;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import slimeknights.mantle.Mantle;

/**
 * Class for render types defined by Mantle
 */
public final class MantleRenderTypes {
  private MantleRenderTypes() {}

  public static final RenderType ENTITY_CUTOUT_NO_CULL = net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS, true);
  public static final RenderType ENTITY_TRANSLUCENT_NO_CULL = net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS, true);
  /** @deprecated choose the native render type using FluidRenderer.getRenderType. */
  @Deprecated
  public static final RenderType FLUID = ENTITY_TRANSLUCENT_NO_CULL;

  /** Render type used for the structure renderer. */
  public static final RenderPipeline TRANSLUCENT_FULLBRIGHT_PIPELINE = RenderPipeline.builder(RenderPipelines.BLOCK_SNIPPET)
    .withLocation(Mantle.getResource("pipeline/translucent_fullbright"))
    .withVertexShader(Mantle.getResource("core/block_fullbright"))
    .withShaderDefine("ALPHA_CUTOUT", 0.01f)
    .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
    .withDepthStencilState(DepthStencilState.DEFAULT)
    .build();

  private static final OitPipelineSet FULLBRIGHT_OIT = OitPipelineSet.builder(Mantle.getResource("translucent_fullbright"),
    RenderPipeline.builder(RenderPipelines.GENERIC_BLOCKS_SNIPPET)
      .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
      .withVertexShader(Mantle.getResource("core/block_fullbright"))
      .withFragmentShader("core/block")
      .withShaderDefine("ALPHA_CUTOUT", 0.01f))
    .withAccumulateModifier(builder -> builder.withBindGroupLayout(BindGroupLayouts.SAMPLER2))
    .build();

  public static final RenderType TRANSLUCENT_FULLBRIGHT = RenderType.create(
    Mantle.modId + ":translucent_fullbright",
    RenderSetup.builder(TRANSLUCENT_FULLBRIGHT_PIPELINE)
      .withTexture(
        "Sampler0",
        TextureAtlas.LOCATION_BLOCKS,
        () -> RenderSystem.getSamplerCache().getSampler(
          AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE,
          FilterMode.LINEAR, FilterMode.NEAREST, true))
      .useLightmap()
      .sortOnUpload()
      .setOitPipelines(FULLBRIGHT_OIT)
      .affectsCrumbling()
      .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
      .createRenderSetup());
}
