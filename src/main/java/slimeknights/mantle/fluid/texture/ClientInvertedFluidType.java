package slimeknights.mantle.fluid.texture;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;

/** Client logic for {@link slimeknights.mantle.fluid.InvertedFluidType} */
public class ClientInvertedFluidType extends ClientTextureFluidType {
  private Identifier lastFlowing;
  private Identifier invertedFlowing;
  public ClientInvertedFluidType(Fluid type) {
    super(type);
  }

  @Override
  public Identifier getFlowingTexture() {
    Identifier flowing = super.getFlowingTexture();
    if (flowing.equals(lastFlowing)) {
      return invertedFlowing;
    }
    invertedFlowing = flowing.withSuffix("_inverted");
    lastFlowing = flowing;
    return invertedFlowing;
  }
}
