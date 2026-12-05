package net.mcreator.wellspring.block;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;

import net.mcreator.wellspring.block.entity.EndcityvaultBlockEntity;
import net.mcreator.wellspring.init.WellspringModItems;

public class EndcityvaultBlock extends Block implements EntityBlock {
    /** Kierunek "przodu" skarbca (jak w BastionVaultBlock); szablon struktury obraca go razem z calym statkiem. */
    public static final EnumProperty<Direction> FACING = DirectionalBlock.FACING;

    public EndcityvaultBlock(BlockBehaviour.Properties properties) {
        super(properties.sound(SoundType.MEDIUM_AMETHYST_BUD).strength(1f, 10f).noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null)
            return null;
        return state.setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    public BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirrorIn) {
        return state.rotate(mirrorIn.getRotation(state.getValue(FACING)));
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state) {
        return true;
    }

    @Override
    public int getLightDampening(BlockState state) {
        return 0;
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (world.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = world.getBlockEntity(pos);

        if (blockEntity instanceof EndcityvaultBlockEntity vaultBE) {
            // Sprawdzenie, czy gracz trzyma w ręce endcityvaultkey
            if (stack.is(WellspringModItems.ENDCITYVAULTKEY.get())) {

                // Sprawdzenie, czy ten gracz już otworzył ten konkretny Vault
                if (vaultBE.hasPlayerBeenRewarded(player.getUUID())) {
                    player.sendSystemMessage(Component.literal("Ten Vault obdarował Cię już swoim sekretem."));
                    return InteractionResult.CONSUME;
                }

                // Przypisanie graczowi statusu nagrodzonego
                vaultBE.addRewardedPlayer(player.getUUID());

                // Zużycie 1 sztuki klucza z ręki gracza
                stack.shrink(1);

                // Wypadnięcie bloku noteblockfioletowy z Vaulta
                ItemStack reward = new ItemStack(WellspringModItems.NOTEBLOCKFIOLETOWY.get());
                Containers.dropItemStack(world, pos.getX(), pos.getY() + 1, pos.getZ(), reward);

                // Efekt dźwiękowy otwarcia Vaulta
                world.playSound(null, pos, SoundEvents.VAULT_OPEN_SHUTTER, SoundSource.BLOCKS, 1.0F, 1.0F);

                return InteractionResult.CONSUME;
            } else if (!stack.isEmpty()) {
                player.sendSystemMessage(Component.literal("Ten przedmiot nie pasuje do zamka Vaulta."));
                return InteractionResult.FAIL;
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public MenuProvider getMenuProvider(BlockState state, Level worldIn, BlockPos pos) {
        BlockEntity tileEntity = worldIn.getBlockEntity(pos);
        return tileEntity instanceof MenuProvider menuProvider ? menuProvider : null;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EndcityvaultBlockEntity(pos, state);
    }

    @Override
    public boolean triggerEvent(BlockState state, Level world, BlockPos pos, int eventID, int eventParam) {
        super.triggerEvent(state, world, pos, eventID, eventParam);
        BlockEntity blockEntity = world.getBlockEntity(pos);
        return blockEntity != null && blockEntity.triggerEvent(eventID, eventParam);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState blockstate, ServerLevel world, BlockPos blockpos, boolean flag) {
        Containers.updateNeighboursAfterDestroy(blockstate, world, blockpos);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState blockState, Level world, BlockPos pos, Direction direction) {
        BlockEntity tileentity = world.getBlockEntity(pos);
        if (tileentity instanceof EndcityvaultBlockEntity be)
            return AbstractContainerMenu.getRedstoneSignalFromContainer(be);
        else
            return 0;
    }
}
