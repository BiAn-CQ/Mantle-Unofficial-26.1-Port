package slimeknights.mantle.fluid.texture;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidType;
import org.joml.Vector4f;

import javax.annotation.Nullable;

/** Implementation of {@link IClientFluidTypeExtensions} using {@link FluidTexture} */
public class ClientTextureFluidType implements IClientFluidTypeExtensions {
  protected final FluidType type;
  private Vector4f fogColor;

  public ClientTextureFluidType(FluidType type) {
    this.type = type;
  }

  public int getTintColor() {
    return FluidTextureManager.getColor(type);
  }

  public Identifier getStillTexture() {
    return FluidTextureManager.getStillTexture(type);
  }

  public Identifier getFlowingTexture() {
    return FluidTextureManager.getFlowingTexture(type);
  }

  @Nullable
  public Identifier getOverlayTexture() {
    return FluidTextureManager.getOverlayTexture(type);
  }

  @Nullable
  @Override
  public Identifier getRenderOverlayTexture(Minecraft mc) {
    return FluidTextureManager.getCameraTexture(type);
  }

  @Override
  public void extractOverlay(Minecraft mc, LocalPlayer player, PlayerRenderState renderState, BlockPos eyePos, float brightness) {
    FluidTexture data = FluidTextureManager.getData(type);
    Identifier camera = data.camera();
    if (camera != null) {
      int color = ARGB.multiplyAlpha(ARGB.scaleRGB(data.color(), brightness), data.cameraOpacity());
      var overlay = new PlayerRenderState.WaterOverlay(color, -player.getYRot() / 64f, player.getXRot() / 64f);
      renderState.customFluidOverlayRenderer = (_, _, collector, poseStack, _, _, _) -> {
        ScreenEffectRenderer.submitFluid(overlay, poseStack, collector, camera);
        return true;
      };
    }
  }

  @Override
  public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
    // nothing to do if fog color is white
    int fluidColor = FluidTextureManager.getData(type).fogColor();
    if (fluidColor != -1) {
      // cache the vector for fog color to reduce computation time
      if (fogColor == null) {
        fogColor = new Vector4f(ARGB.red(fluidColor) / 255f, ARGB.green(fluidColor) / 255f, ARGB.blue(fluidColor) / 255f, 1);
      }
      fluidFogColor.x *= fogColor.x;
      fluidFogColor.y *= fogColor.y;
      fluidFogColor.z *= fogColor.z;
    }
  }

  @Override
  public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
    FluidTexture data = FluidTextureManager.getData(type);
    if (data.overrideFogDistance()) {
      float start = data.fogStart();
      if (start < fogData.environmentalStart) {
        fogData.environmentalStart = start;
      }
      float end = data.fogEnd();
      if (end < fogData.environmentalEnd) {
        fogData.environmentalEnd = end;
        fogData.skyEnd = Math.min(fogData.skyEnd, end);
        fogData.cloudEnd = Math.min(fogData.cloudEnd, end);
      }
    }
  }
}
