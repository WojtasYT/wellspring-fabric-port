package net.mcreator.wellspring.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BucketItem;

import net.mcreator.wellspring.init.WellspringModFluids;

public class IchorItem extends BucketItem {
	public IchorItem(Item.Properties properties) {
		super(WellspringModFluids.ICHOR, properties.craftRemainder(Items.BUCKET).stacksTo(1).rarity(Rarity.RARE));
	}
}