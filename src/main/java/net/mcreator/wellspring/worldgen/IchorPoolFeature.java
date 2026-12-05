package net.mcreator.wellspring.worldgen;

import java.util.Optional;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public record IchorPoolFeature(
BlockStateProvider fluid,
BlockStateProvider rim,
BlockStateProvider floor,
Optional<BlockStateProvider> decoration,
TagKey<Block> ground,
IntProvider radius,
IntProvider depth,
float islandChance,
float decorationChance,
int maxFloorScan,
int maxStep,
int minY,
int maxY,
boolean sealEdges) implements Feature {

private static final int SET_FLAG = 2;
private static final int NONE = Integer.MIN_VALUE;

public static final MapCodec<IchorPoolFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
BlockStateProvider.DIRECT_CODEC.fieldOf("fluid").forGetter(IchorPoolFeature::fluid),
BlockStateProvider.DIRECT_CODEC.fieldOf("rim").forGetter(IchorPoolFeature::rim),
BlockStateProvider.DIRECT_CODEC.fieldOf("floor").forGetter(IchorPoolFeature::floor),
BlockStateProvider.DIRECT_CODEC.optionalFieldOf("decoration").forGetter(IchorPoolFeature::decoration),
TagKey.codec(Registries.BLOCK).fieldOf("ground").forGetter(IchorPoolFeature::ground),
IntProviders.codec(1, 12).fieldOf("radius").forGetter(IchorPoolFeature::radius),
IntProviders.codec(1, 6).fieldOf("depth").forGetter(IchorPoolFeature::depth),
Codec.FLOAT.optionalFieldOf("island_chance", 0.30F).forGetter(IchorPoolFeature::islandChance),
Codec.FLOAT.optionalFieldOf("decoration_chance", 0.10F).forGetter(IchorPoolFeature::decorationChance),
Codec.INT.optionalFieldOf("max_floor_scan", 24).forGetter(IchorPoolFeature::maxFloorScan),
Codec.INT.optionalFieldOf("max_step", 2).forGetter(IchorPoolFeature::maxStep),
Codec.INT.optionalFieldOf("min_y", -64).forGetter(IchorPoolFeature::minY),
Codec.INT.optionalFieldOf("max_y", 320).forGetter(IchorPoolFeature::maxY),
Codec.BOOL.optionalFieldOf("seal_edges", true).forGetter(IchorPoolFeature::sealEdges)
).apply(instance, IchorPoolFeature::new));

@Override
public MapCodec<? extends Feature> codec() {
return CODEC;
}

@Override
public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
if (origin.getY() < minY || origin.getY() > maxY) {
return false;
}
BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos(origin.getX(), origin.getY(), origin.getZ());
int steps = 0;
while (steps <= maxFloorScan && probe.getY() > level.getMinY() && !isGround(level, probe)) {
if (!level.getBlockState(probe).isAir()) {
return false;
}
probe.move(Direction.DOWN);
steps++;
}
if (steps > maxFloorScan || probe.getY() <= level.getMinY()) {
return false;
}
int anchorY = probe.getY();
int r = Math.max(2, radius.sample(random));
int maxDepth = Math.max(1, depth.sample(random));
int span = r + 2;
int size = 2 * span + 1;

int[] surface = new int[size * size];
int[] depthArr = new int[size * size];
float[] center = new float[size * size];
boolean[] basin = new boolean[size * size];
java.util.Arrays.fill(surface, NONE);

int lobes = 2 + random.nextInt(2);
double[] lx = new double[lobes];
double[] lz = new double[lobes];
double[] lr = new double[lobes];
for (int i = 0; i < lobes; i++) {
if (i == 0) {
lx[i] = 0.0;
lz[i] = 0.0;
lr[i] = r;
} else {
lx[i] = (random.nextDouble() - 0.5) * r * 1.2;
lz[i] = (random.nextDouble() - 0.5) * r * 1.2;
lr[i] = r * (0.5 + random.nextDouble() * 0.45);
}
}

for (int dx = -span; dx <= span; dx++) {
for (int dz = -span; dz <= span; dz++) {
int idx = index(dx, dz, span, size);
float t = -1.0F;
for (int i = 0; i < lobes; i++) {
double d = Math.sqrt((dx - lx[i]) * (dx - lx[i]) + (dz - lz[i]) * (dz - lz[i]));
t = Math.max(t, (float) (1.0 - d / lr[i]));
}
if (t <= 0.0F) continue;
t -= random.nextFloat() * 0.22F;
int sy = columnSurface(level, origin.getX() + dx, origin.getZ() + dz, anchorY + maxStep + 2, anchorY - maxStep - 2);
if (sy == NONE || Math.abs(sy - anchorY) > maxStep) continue;
surface[idx] = sy;
center[idx] = Math.max(0.0F, t);
int d = Math.round(maxDepth * Math.max(0.0F, t));
if (random.nextFloat() < 0.25F) d += random.nextBoolean() ? 1 : -1;
depthArr[idx] = Math.max(1, Math.min(maxDepth, d));
basin[idx] = true;
}
}

if (sealEdges) {
for (int dx = -span; dx <= span; dx++) {
for (int dz = -span; dz <= span; dz++) {
int idx = index(dx, dz, span, size);
if (!basin[idx] || depthArr[idx] < 2) {
if (basin[idx]) basin[idx] = false;
continue;
}
int sy = surface[idx];
int fluidBottom = sy - depthArr[idx] + 1;
if (!isSolidAt(level, origin.getX() + dx, fluidBottom - 1, origin.getZ() + dz)
|| !neighboursSealed(level, basin, surface, depthArr, dx, dz, span, size, origin)) {
basin[idx] = false;
}
}
}
}

BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
boolean placed = false;

for (int dx = -span; dx <= span; dx++) {
for (int dz = -span; dz <= span; dz++) {
int idx = index(dx, dz, span, size);
if (!basin[idx]) continue;
int x = origin.getX() + dx;
int z = origin.getZ() + dz;
int sy = surface[idx];
int d = depthArr[idx];
for (int k = 0; k < d; k++) {
int y = sy - k;
pos.set(x, y, z);
BlockState state = k == 0 ? Blocks.AIR.defaultBlockState() : fluid.getState(level, random, pos);
if (level.setBlock(pos, state, SET_FLAG)) placed = true;
}
pos.set(x, sy - d, z);
if (isGround(level, pos)) {
level.setBlock(pos, floor.getState(level, random, pos), SET_FLAG);
}
if (d > 1) markAboveForPostProcessing(level, new BlockPos(x, sy - d + 1, z));
}
}

if (!placed) return false;

for (int dx = -span; dx <= span; dx++) {
for (int dz = -span; dz <= span; dz++) {
int idx = index(dx, dz, span, size);
if (basin[idx] || surface[idx] == NONE || !touchesBasin(basin, dx, dz, span, size)) continue;
int x = origin.getX() + dx;
int z = origin.getZ() + dz;
int sy = surface[idx];
for (int y = sy; y >= sy - maxDepth; y--) {
pos.set(x, y, z);
if (isGround(level, pos)) {
level.setBlock(pos, rim.getState(level, random, pos), SET_FLAG);
}
}
}
}

int islands = 0;
for (int dx = -span; dx <= span && islands < 2; dx++) {
for (int dz = -span; dz <= span && islands < 2; dz++) {
int idx = index(dx, dz, span, size);
if (!basin[idx] || depthArr[idx] < 2 || center[idx] < 0.45F) continue;
if (random.nextFloat() >= islandChance * 0.12F) continue;
int x = origin.getX() + dx;
int z = origin.getZ() + dz;
int sy = surface[idx];
int d = depthArr[idx];
int top = sy - 1 + (random.nextBoolean() ? 1 : 0);
for (int y = sy - d; y <= top; y++) {
pos.set(x, y, z);
level.setBlock(pos, rim.getState(level, random, pos), SET_FLAG);
}
islands++;
}
}

BlockStateProvider deco = decoration.orElse(null);
if (deco != null && decorationChance > 0.0F) {
for (int dx = -span; dx <= span; dx++) {
for (int dz = -span; dz <= span; dz++) {
int idx = index(dx, dz, span, size);
if (basin[idx] || surface[idx] == NONE || !touchesBasin(basin, dx, dz, span, size)) continue;
if (random.nextFloat() >= decorationChance) continue;
int x = origin.getX() + dx;
int z = origin.getZ() + dz;
int y = surface[idx] + 1;
pos.set(x, y, z);
if (level.getBlockState(pos).isAir() && isSolidAt(level, x, y - 1, z)) {
level.setBlock(pos, deco.getState(level, random, pos), SET_FLAG);
}
}
}
}
return true;
}

private int columnSurface(WorldGenLevel level, int x, int z, int fromY, int toY) {
BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, fromY, z);
for (int y = fromY; y >= toY; y--) {
p.setY(y);
BlockState state = level.getBlockState(p);
if (isGround(state)) return y;
if (!state.isAir()) return NONE;
}
return NONE;
}

private boolean neighboursSealed(WorldGenLevel level, boolean[] basin, int[] surface, int[] depthArr, int dx, int dz, int span, int size, BlockPos origin) {
int idx = index(dx, dz, span, size);
int sy = surface[idx];
int bottom = sy - depthArr[idx] + 1;
for (int i = 0; i < 4; i++) {
int nx = dx + (i == 0 ? 1 : i == 1 ? -1 : 0);
int nz = dz + (i == 2 ? 1 : i == 3 ? -1 : 0);
if (nx < -span || nx > span || nz < -span || nz > span) return false;
if (basin[index(nx, nz, span, size)]) continue;
for (int y = bottom; y <= sy - 1; y++) {
if (!isSolidAt(level, origin.getX() + nx, y, origin.getZ() + nz)) return false;
}
}
return true;
}

private boolean touchesBasin(boolean[] basin, int dx, int dz, int span, int size) {
return basinAt(basin, dx + 1, dz, span, size) || basinAt(basin, dx - 1, dz, span, size)
|| basinAt(basin, dx, dz + 1, span, size) || basinAt(basin, dx, dz - 1, span, size);
}

private boolean basinAt(boolean[] basin, int dx, int dz, int span, int size) {
if (dx < -span || dx > span || dz < -span || dz > span) return false;
return basin[index(dx, dz, span, size)];
}

private int index(int dx, int dz, int span, int size) {
return (dx + span) * size + (dz + span);
}

private boolean isSolidAt(WorldGenLevel level, int x, int y, int z) {
BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, y, z);
BlockState state = level.getBlockState(p);
return !state.isAir() && state.getFluidState().isEmpty();
}

private boolean isGround(WorldGenLevel level, BlockPos.MutableBlockPos pos) {
return isGround(level.getBlockState(pos));
}

private boolean isGround(BlockState state) {
return state.is(ground, s -> true);
}
}