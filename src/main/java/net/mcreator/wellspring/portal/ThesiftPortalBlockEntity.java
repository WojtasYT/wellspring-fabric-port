package net.mcreator.wellspring.portal;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;

/** Pusty BlockEntity bloku portalu - sluzy tylko do podpiecia renderera shadera (cache prostokata po stronie klienta). */
public class ThesiftPortalBlockEntity extends BlockEntity {
	/** Tylko klient: cache prostokata portalu. */
	public PortalRect rectCache;
	public long rectCacheTick = Long.MIN_VALUE / 2;

	public ThesiftPortalBlockEntity(BlockPos pos, BlockState state) {
		super(ThesiftPortalBlockEntities.THESIFT_PORTAL, pos, state);
	}
}
