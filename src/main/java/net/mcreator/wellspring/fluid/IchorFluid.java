package net.mcreator.wellspring.fluid;

import org.apache.logging.log4j.core.util.Source;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.renderer.block.FluidModel;

import net.mcreator.wellspring.init.WellspringModItems;
import net.mcreator.wellspring.init.WellspringModFluids;
import net.mcreator.wellspring.init.WellspringModBlocks;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributeHandler;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.api.Environment;
import net.fabricmc.api.EnvType;

import java.util.Optional;

public abstract class IchorFluid extends FlowingFluid {
	private static final FluidVariantAttributeHandler PROPERTIES = new FluidVariantAttributeHandler() {
		@Override
		public int getLightEmission(FluidVariant variant) {
			return 5;
		}

		@Override
		public int getTemperature(FluidVariant variant) {
			return 303;
		}

		@Override
		public Optional<SoundEvent> getEmptySound(FluidVariant variant) {
			return Optional.of(BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.cow.milk")));
		}
	};

	private IchorFluid() {
		super();
	}

	@Override
	public Fluid getFlowing() {
		return WellspringModFluids.FLOWING_ICHOR;
	}

	@Override
	public Fluid getSource() {
		return WellspringModFluids.ICHOR;
	}

	@Override
	protected boolean canConvertToSource(ServerLevel level) {
		return false;
	}

	@Override
	protected int getSlopeFindDistance(LevelReader level) {
		return 2;
	}

	@Override
	protected int getDropOff(LevelReader level) {
		return 1;
	}

	@Override
	public Item getBucket() {
		return WellspringModItems.ICHOR_BUCKET;
	}

	@Override
	protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, Fluid fluid, Direction direction) {
		return direction == Direction.DOWN && !isSame(fluid);
	}

	@Override
	public int getTickDelay(LevelReader level) {
		return 30;
	}

	@Override
	protected float getExplosionResistance() {
		return 100f;
	}

	@Override
	protected BlockState createLegacyBlock(FluidState state) {
		return WellspringModBlocks.ICHOR.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
	}

	@Override
	public boolean isSame(Fluid fluid) {
		return fluid == getSource() || fluid == getFlowing();
	}

	@Override
	public Optional<SoundEvent> getPickupSound() {
		return Optional.of(SoundEvents.BUCKET_FILL);
	}

	@Override
	protected void entityInside(Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effectApplier) {
		effectApplier.apply(InsideBlockEffectType.EXTINGUISH);
	}

	@Override
	protected void beforeDestroyingBlock(LevelAccessor world, BlockPos pos, BlockState blockstate) {
		BlockEntity blockEntity = blockstate.hasBlockEntity() ? world.getBlockEntity(pos) : null;
		Block.dropResources(blockstate, world, pos, blockEntity);
	}

	public static class Source extends IchorFluid {
		public int getAmount(FluidState state) {
			return 8;
		}

		public boolean isSource(FluidState state) {
			return true;
		}
	}

	public static class Flowing extends IchorFluid {
		protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
			super.createFluidStateDefinition(builder);
			builder.add(LEVEL);
		}

		public int getAmount(FluidState state) {
			return state.getValue(LEVEL);
		}

		public boolean isSource(FluidState state) {
			return false;
		}
	}

	public static void load() {
		FluidVariantAttributes.register(WellspringModFluids.ICHOR, PROPERTIES);
		FluidVariantAttributes.register(WellspringModFluids.FLOWING_ICHOR, PROPERTIES);
	}

	@Environment(EnvType.CLIENT)
	public static void clientLoad() {
		FluidRenderingRegistry.register(WellspringModFluids.ICHOR, WellspringModFluids.FLOWING_ICHOR, new FluidModel.Unbaked(new Material(Identifier.parse("wellspring:block/testowy_ichor")),
				new Material(Identifier.parse("wellspring:block/ichor_test_floating")), new Material(Identifier.parse("wellspring:textures/renderereichor.png")), null));
	}
}