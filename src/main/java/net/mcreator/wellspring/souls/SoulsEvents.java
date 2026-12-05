package net.mcreator.wellspring.souls;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.mcreator.wellspring.block.BlockofsoulsBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.WeakHashMap;

public class SoulsEvents {
public static final boolean REQUIRE_SIFT_DIMENSION = false;

public static final ResourceKey<Level> SIFT = ResourceKey.create(Registries.DIMENSION,
Identifier.fromNamespaceAndPath("wellspring", "thesift"));

public static final float CONVERSION_CHANCE = 45.0F / 256.0F;
public static final int MAX_GAP = 11;

public static final int WARD_RADIUS = 5;
public static final int WARD_HEIGHT = 3;
public static final boolean PROTECT_ONLY_PLAYERS = true;
public static final float DAMAGE_TO_CHARGE = 0.35F;

public static final int ATTRACT_RADIUS = 6;
public static final int ATTRACT_HEIGHT = 4;
public static final int ITEM_EXTRA_LIFE_TICKS = 6000;

public static final double ORBIT_RADIUS = 2.00D;
public static final double ORBIT_RADIUS_SPREAD = 0.85D;
public static final double ATTRACT_HOVER_HEIGHT = 1.15D;
public static final double HOVER_SPREAD = 0.95D;
public static final double ORBIT_SPEED = 0.032D;
public static final double ORBIT_LERP = 0.18D;
public static final int RESCAN_COOLDOWN_TICKS = 40;

private static final WeakHashMap<ItemEntity, Orbit> ORBITS = new WeakHashMap<>();

private static final class Orbit {
BlockPos target;
int nextScan;
}

public static void init() {
WellspringSouls.init();

UseBlockCallback.EVENT.register(SoulsEvents::onRightClickBlock);

PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
tryStartAround(world, pos);
});

ServerLivingEntityEvents.ALLOW_DAMAGE.register(SoulsEvents::onAllowDamage);

ServerTickEvents.END_LEVEL_TICK.register(SoulsEvents::onWorldTick);
}

public record IchorDrip(BlockPos cauldron, BlockPos tip) {
public int currentLevel(Level level) {
BlockState state = level.getBlockState(cauldron);
return state.hasProperty(LayeredCauldronBlock.LEVEL)
? state.getValue(LayeredCauldronBlock.LEVEL).intValue() : 0;
}

public void consumeOneLevel(Level level) {
BlockState state = level.getBlockState(cauldron);
if (!state.hasProperty(LayeredCauldronBlock.LEVEL)) {
return;
}
int lv = state.getValue(LayeredCauldronBlock.LEVEL).intValue();
if (lv <= 1) {
level.setBlockAndUpdate(cauldron, Blocks.CAULDRON.defaultBlockState());
} else {
level.setBlockAndUpdate(cauldron,
state.setValue(LayeredCauldronBlock.LEVEL, Integer.valueOf(lv - 1)));
}
}
}

public static IchorDrip find(Level level, BlockPos soulSand) {
BlockPos pos = soulSand.above();
int gap = 0;
while (gap <= MAX_GAP && level.getBlockState(pos).isAir()) {
pos = pos.above();
gap++;
}
if (gap == 0 || gap > MAX_GAP) {
return null;
}
BlockState tipState = level.getBlockState(pos);
if (!tipState.is(Blocks.POINTED_DRIPSTONE)) {
return null;
}
if (tipState.getValue(PointedDripstoneBlock.TIP_DIRECTION) != Direction.DOWN) {
return null;
}
if (!level.getBlockState(pos.above()).is(Blocks.DRIPSTONE_BLOCK)) {
return null;
}
BlockPos cauldron = pos.above(2);
BlockState cauldronState = level.getBlockState(cauldron);
if (WellspringSouls.ICHOR_CAULDRON == null || !cauldronState.is(WellspringSouls.ICHOR_CAULDRON)) {
return null;
}
if (cauldronState.getValue(LayeredCauldronBlock.LEVEL).intValue() <= 0) {
return null;
}
return new IchorDrip(cauldron, pos);
}

public static boolean allowed(Level level) {
return !REQUIRE_SIFT_DIMENSION || SIFT.equals(level.dimension());
}

private static void tryStartAround(Level level, BlockPos origin) {
if (level.isClientSide() || !allowed(level)) {
return;
}
if (WellspringSouls.ICHOR_SOAKED_SOUL_SAND == null) {
return;
}
for (int dx = -2; dx <= 2; dx++) {
for (int dz = -2; dz <= 2; dz++) {
for (int dy = -4; dy <= 4; dy++) {
BlockPos target = origin.offset(dx, dy, dz);
if (!level.getBlockState(target).is(Blocks.SOUL_SAND)) {
continue;
}
if (find(level, target) == null) {
continue;
}
level.setBlockAndUpdate(target, WellspringSouls.ICHOR_SOAKED_SOUL_SAND.defaultBlockState());
}
}
}
}

private static InteractionResult onRightClickBlock(Player player, Level level, InteractionHand hand, BlockHitResult hitResult) {
if (!allowed(level)) {
return InteractionResult.PASS;
}
if (WellspringSouls.ICHOR_CAULDRON == null || !WellspringSouls.ichorRegistered()) {
return InteractionResult.PASS;
}
ItemStack held = player.getItemInHand(hand);
BlockPos pos = hitResult.getBlockPos();
BlockState state = level.getBlockState(pos);
Fluid ichor = WellspringSouls.ichor();

if (held.getItem() instanceof BucketItem bucket && bucket.getContent() == ichor) {
if (state.is(Blocks.CAULDRON)) {
if (!level.isClientSide()) {
level.setBlockAndUpdate(pos, WellspringSouls.ICHOR_CAULDRON.defaultBlockState()
.setValue(LayeredCauldronBlock.LEVEL, Integer.valueOf(3)));
swapHeld(player, hand, held, new ItemStack(Items.BUCKET));
level.playSound(null, pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,
SoundSource.BLOCKS, 1.0F, 1.0F);
tryStartAround(level, pos);
}
return InteractionResult.SUCCESS;
} else if (state.is(WellspringSouls.ICHOR_CAULDRON)
&& state.getValue(LayeredCauldronBlock.LEVEL).intValue() < 3) {
if (!level.isClientSide()) {
int current = state.getValue(LayeredCauldronBlock.LEVEL).intValue();
level.setBlockAndUpdate(pos,
state.setValue(LayeredCauldronBlock.LEVEL, Integer.valueOf(current + 1)));
swapHeld(player, hand, held, new ItemStack(Items.BUCKET));
level.playSound(null, pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,
SoundSource.BLOCKS, 1.0F, 1.0F);
tryStartAround(level, pos);
}
return InteractionResult.SUCCESS;
}
} else if (held.getItem() == Items.BUCKET && state.is(WellspringSouls.ICHOR_CAULDRON)
&& state.getValue(LayeredCauldronBlock.LEVEL).intValue() == 3) {
if (!level.isClientSide()) {
level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
swapHeld(player, hand, held, new ItemStack(ichor.getBucket()));
level.playSound(null, pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,
SoundSource.BLOCKS, 1.0F, 0.8F);
}
return InteractionResult.SUCCESS;
}

if (!level.isClientSide() && (held.is(Blocks.SOUL_SAND.asItem()) || held.is(Blocks.POINTED_DRIPSTONE.asItem())
|| held.is(Blocks.DRIPSTONE_BLOCK.asItem()) || held.is(Blocks.CAULDRON.asItem()))) {
BlockPos placedPos = pos.relative(hitResult.getDirection());
net.mcreator.wellspring.WellspringMod.queueServerWork(1, () -> tryStartAround(level, placedPos));
}

return InteractionResult.PASS;
}

private static void swapHeld(Player player, InteractionHand hand, ItemStack held, ItemStack result) {
if (player.isCreative()) {
return;
}
held.shrink(1);
if (held.isEmpty()) {
player.setItemInHand(hand, result);
} else if (!player.getInventory().add(result)) {
player.drop(result, false, net.minecraft.util.Prediction.SERVER_ONLY);
}
}

private static boolean onAllowDamage(LivingEntity entity, DamageSource source, float amount) {
if (PROTECT_ONLY_PLAYERS && !(entity instanceof Player)) {
return true;
}
if (!(entity.level() instanceof ServerLevel level) || !allowed(level)) {
return true;
}
if (WellspringSouls.blockOfSouls() == null || amount <= 0.0F) {
return true;
}
BlockPos ward = findNearestSouls(level, entity.blockPosition(), WARD_RADIUS, WARD_HEIGHT);
if (ward == null) {
return true;
}
BlockState state = level.getBlockState(ward);
if (!(state.getBlock() instanceof BlockofsoulsBlock)) {
return true;
}
int charge = state.getValue(BlockofsoulsBlock.CHARGE).intValue();

soulStream(level, entity, ward);
level.sendParticles(ParticleTypes.SCULK_SOUL, ward.getX() + 0.5D, ward.getY() + 1.05D, ward.getZ() + 0.5D,
14, 0.35D, 0.35D, 0.35D, 0.01D);
level.playSound(null, ward, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, 0.65F,
1.05F + Math.min(0.45F, charge * 0.03F));

int add = Math.max(1, Math.round(amount * DAMAGE_TO_CHARGE));
int next = charge + add;
if (next >= BlockofsoulsBlock.MAX_CHARGE) {
level.setBlockAndUpdate(ward, Blocks.SOUL_SAND.defaultBlockState());
detonate(level, ward);
} else {
level.setBlockAndUpdate(ward, state.setValue(BlockofsoulsBlock.CHARGE, Integer.valueOf(next)));
}
return false;
}

private static void soulStream(ServerLevel level, LivingEntity from, BlockPos to) {
Vec3 start = from.position().add(0.0D, from.getBbHeight() * 0.65D, 0.0D);
Vec3 end = Vec3.atCenterOf(to);
int steps = 14;
for (int i = 1; i <= steps; i++) {
double t = i / (double) steps;
double arc = Math.sin(Math.PI * t) * 0.5D;
double x = start.x + (end.x - start.x) * t;
double y = start.y + (end.y - start.y) * t + arc;
double z = start.z + (end.z - start.z) * t;
level.sendParticles(ParticleTypes.SOUL, x, y, z, 2, 0.05D, 0.05D, 0.05D, 0.0D);
}
level.sendParticles(ParticleTypes.SOUL, start.x, start.y, start.z, 8, 0.2D, 0.2D, 0.2D, 0.01D);
}

private static void detonate(ServerLevel level, BlockPos ward) {
Vec3 c = Vec3.atCenterOf(ward);
level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
level.sendParticles(ParticleTypes.SCULK_SOUL, c.x, c.y + 0.2D, c.z, 90, 1.4D, 1.0D, 1.4D, 0.06D);
level.sendParticles(ParticleTypes.SOUL, c.x, c.y + 0.5D, c.z, 70, 1.8D, 1.4D, 1.8D, 0.03D);
if (WellspringSouls.ICHOR_DRIP != null) {
level.sendParticles(WellspringSouls.ICHOR_DRIP, c.x, c.y, c.z, 50, 1.0D, 0.9D, 1.0D, 0.15D);
}
level.playSound(null, ward, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 1.3F, 1.15F);
level.playSound(null, ward, SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.BLOCKS, 1.8F, 0.5F);
level.playSound(null, ward, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, 1.1F, 0.65F);

AABB area = new AABB(ward).inflate(5.0D);
for (Entity e : level.getEntitiesOfClass(Entity.class, area)) {
if (e instanceof Player) {
continue;
}
Vec3 delta = e.position().subtract(c);
double dist = Math.max(delta.length(), 0.7D);
Vec3 push = delta.normalize().scale(Math.min(1.7D, 2.6D / dist)).add(0.0D, 0.35D, 0.0D);
e.setDeltaMovement(e.getDeltaMovement().add(push));
}
}

private static void onWorldTick(ServerLevel level) {
if (!allowed(level) || WellspringSouls.blockOfSouls() == null) {
return;
}
for (Entity entity : level.getAllEntities()) {
if (!(entity instanceof ItemEntity item) || !item.isAlive()) {
continue;
}
Orbit orbit = ORBITS.get(item);
if (orbit == null) {
orbit = new Orbit();
ORBITS.put(item, orbit);
}

boolean valid = orbit.target != null && isSoulsBlock(level.getBlockState(orbit.target));
if (!valid && item.tickCount >= orbit.nextScan) {
orbit.target = findNearestSouls(level, item.blockPosition(), ATTRACT_RADIUS, ATTRACT_HEIGHT);
orbit.nextScan = item.tickCount + (orbit.target == null ? RESCAN_COOLDOWN_TICKS : 0);
}
if (orbit.target == null) {
item.setNoGravity(false);
continue;
}

if (item.getAge() > 5400) {
item.setExtendedLifetime();
}

int h = mix(item.getId());
double radius = ORBIT_RADIUS + (h % 1000) / 1000.0D * ORBIT_RADIUS_SPREAD;
double hover = ATTRACT_HOVER_HEIGHT + ((h >>> 10) % 1000) / 1000.0D * HOVER_SPREAD;
double speed = ORBIT_SPEED * (0.85D + ((h >>> 20) % 1000) / 1000.0D * 0.35D);
double spin = ((h >>> 30) & 1) == 0 ? 1.0D : -1.0D;

Vec3 center = Vec3.atCenterOf(orbit.target).add(0.0D, hover, 0.0D);
Vec3 toCenter = center.subtract(item.position());
double dist = toCenter.length();
if (dist > ATTRACT_RADIUS + 2.0D) {
ORBITS.remove(item);
item.setNoGravity(false);
continue;
}
item.setNoGravity(true);
if (dist < 1.0E-4D) {
item.setDeltaMovement(Vec3.ZERO);
continue;
}

Vec3 dir = toCenter.scale(1.0D / dist);
Vec3 tangent = new Vec3(-dir.z, 0.0D, dir.x).scale(spin);

double radial = clamp((dist - radius) * 0.045D, -0.04D, 0.10D);
double tang = speed * Math.min(1.6D, (radius + 0.7D) / Math.max(dist, 0.5D));
double vert = clamp((center.y - item.position().y) * 0.10D, -0.05D, 0.05D);

Vec3 desired = dir.scale(radial).add(tangent.scale(tang)).add(0.0D, vert, 0.0D);
item.setDeltaMovement(item.getDeltaMovement().lerp(desired, ORBIT_LERP));
}
}

private static int mix(int x) {
x ^= x >>> 16;
x *= 0x7feb352d;
x ^= x >>> 15;
x *= 0x846ca68b;
x ^= x >>> 16;
return x & 0x7fffffff;
}

private static double clamp(double value, double low, double high) {
return value < low ? low : (value > high ? high : value);
}

private static boolean isSoulsBlock(BlockState state) {
Block souls = WellspringSouls.blockOfSouls();
return souls != null && state.is(souls);
}

private static BlockPos findNearestSouls(Level level, BlockPos origin, int radius, int height) {
for (int r = 0; r <= radius; r++) {
BlockPos best = null;
double bestDist = Double.MAX_VALUE;
for (int dx = -r; dx <= r; dx++) {
for (int dz = -r; dz <= r; dz++) {
if (r > 0 && Math.max(Math.abs(dx), Math.abs(dz)) != r) {
continue;
}
for (int dy = -height; dy <= height; dy++) {
BlockPos candidate = origin.offset(dx, dy, dz);
if (!isSoulsBlock(level.getBlockState(candidate))) {
continue;
}
double dist = candidate.distSqr(origin);
if (dist < bestDist) {
bestDist = dist;
best = candidate;
}
}
}
}
if (best != null) {
return best;
}
}
return null;
}

public static Block soulsOrSoulSand(Level level, BlockPos pos) {
return find(level, pos) != null ? WellspringSouls.ICHOR_SOAKED_SOUL_SAND : Blocks.SOUL_SAND;
}
}