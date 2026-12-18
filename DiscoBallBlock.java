package dev.discoball;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A disco ball. When powered by redstone it glows, throws colorful sparkles
 * around the room and keeps a four-on-the-floor beat going.
 */
public class DiscoBallBlock extends Block {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    /** Ticks between beats (5 ticks = 240 BPM eighth notes, i.e. 120 BPM). */
    private static final int BEAT_TICKS = 5;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(3, 1, 3, 13, 11, 13),
            Block.box(7, 11, 7, 9, 16, 9));

    public DiscoBallBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide() && state.getValue(POWERED) && !oldState.is(this)) {
            level.scheduleTick(pos, this, BEAT_TICKS);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        if (level.isClientSide()) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            if (powered) {
                level.scheduleTick(pos, this, BEAT_TICKS);
            }
        }
    }

    /** Server tick: plays the beat while powered, then schedules the next one. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POWERED)) {
            return;
        }
        long beat = (level.getGameTime() / BEAT_TICKS) % 4;
        if (beat == 0 || beat == 2) {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.BLOCKS, 0.9F, 0.8F);
        } else {
            level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.BLOCKS, 0.6F, 1.2F);
        }
        level.scheduleTick(pos, this, BEAT_TICKS);
    }

    /** Client tick: throws rainbow sparkles around the room. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(POWERED)) {
            return;
        }
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;

        for (int i = 0; i < 6; i++) {
            int color = Mth.hsvToRgb(random.nextFloat(), 0.85F, 1.0F);
            float size = 0.8F + random.nextFloat() * 0.8F;

            // Random point on a sphere-ish shell around the ball.
            double angle = random.nextDouble() * Math.PI * 2;
            double pitch = (random.nextDouble() - 0.5) * Math.PI;
            double radius = 1.5 + random.nextDouble() * 3.0;
            double x = cx + Math.cos(angle) * Math.cos(pitch) * radius;
            double y = cy + Math.sin(pitch) * radius;
            double z = cz + Math.sin(angle) * Math.cos(pitch) * radius;

            level.addParticle(new DustParticleOptions(color, size), x, y, z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
