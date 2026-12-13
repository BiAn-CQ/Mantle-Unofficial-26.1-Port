package slimeknights.mantle.item;

import net.minecraft.core.Direction;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;

public class BurnableSignItem extends StandingAndWallBlockItem {
  public BurnableSignItem(Properties propertiesIn, Block floorBlockIn, Block wallBlockIn, int burnTime) {
    super(floorBlockIn, wallBlockIn, Direction.DOWN, BurnableItemProperties.withBurnTime(propertiesIn.signText(), burnTime));
  }
}
