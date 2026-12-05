package net.mcreator.wellspring.portal;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.wellspring.init.WellspringModBlocks;

/**
 * Prostokat portalu (wspolny dla wszystkich blokow jednego portalu), liczony po stronie klienta:
 * od danego bloku w poziomie i w pionie przez bloki portalu LUB powietrze az do pierwszego bloku, ktory nie jest portalem
 * (czyli do ramy chiseledrama). Dzieki temu prostokat jest ten sam takze gdy portal dopiero sie wypelnia.
 *
 * @param axis  os portalu (X = rozciaga sie wzdluz X, Z = wzdluz Z)
 * @param minH  najmniejsza wspolrzedna wzdluz osi poziomej portalu
 * @param minY  najnizsze y wnetrza
 * @param fixed wspolrzedna plaszczyzny (z dla osi X, x dla osi Z)
 * @param w     szerokosc w blokach
 * @param h     wysokosc w blokach
 */
public record PortalRect(Direction.Axis axis, int minH, int minY, int fixed, int w, int h) {
	private static final int MAX = 40;

	private static boolean inside(Level level, BlockPos p, Block portal, Direction.Axis axis) {
		BlockState s = level.getBlockState(p);
		if (s.isAir())
			return true;
		return s.is(portal) && s.hasProperty(BlockStateProperties.HORIZONTAL_AXIS) && s.getValue(BlockStateProperties.HORIZONTAL_AXIS) == axis;
	}

	public static PortalRect find(Level level, BlockPos pos, Direction.Axis axis) {
		Block portal = WellspringModBlocks.THESIFT_PORTAL.get();
		Direction h = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
		int lo = 0, hi = 0, dlo = 0, dhi = 0;
		while (lo > -MAX && inside(level, pos.relative(h, lo - 1), portal, axis))
			lo--;
		while (hi < MAX && inside(level, pos.relative(h, hi + 1), portal, axis))
			hi++;
		while (dlo > -MAX && inside(level, pos.above(dlo - 1), portal, axis))
			dlo--;
		while (dhi < MAX && inside(level, pos.above(dhi + 1), portal, axis))
			dhi++;
		int base = axis == Direction.Axis.X ? pos.getX() : pos.getZ();
		int fixed = axis == Direction.Axis.X ? pos.getZ() : pos.getX();
		return new PortalRect(axis, base + lo, pos.getY() + dlo, fixed, hi - lo + 1, dhi - dlo + 1);
	}
}
