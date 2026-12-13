package slimeknights.mantle.item;

import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.level.block.Block;

public class BurnableTallBlockItem extends DoubleHighBlockItem {
  public BurnableTallBlockItem(Block blockIn, Properties builder, int burnTime) {
    super(blockIn, BurnableItemProperties.withBurnTime(builder, burnTime));
  }
}
