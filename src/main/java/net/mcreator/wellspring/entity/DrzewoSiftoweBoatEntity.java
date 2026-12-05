package net.mcreator.wellspring.entity;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.EntityType;

import net.mcreator.wellspring.init.WellspringModItems;

public class DrzewoSiftoweBoatEntity extends Boat {
	public DrzewoSiftoweBoatEntity(EntityType<DrzewoSiftoweBoatEntity> type, Level world) {
		super(type, world, () -> WellspringModItems.DRZEWO_SIFTOWE_BOAT);
	}
}