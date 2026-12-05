package net.mcreator.wellspring.entity;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.entity.EntityType;

import net.mcreator.wellspring.init.WellspringModItems;

public class DrzewoSiftoweChestBoatEntity extends ChestBoat {
	public DrzewoSiftoweChestBoatEntity(EntityType<DrzewoSiftoweChestBoatEntity> type, Level world) {
		super(type, world, () -> WellspringModItems.DRZEWO_SIFTOWE_CHEST_BOAT);
	}
}