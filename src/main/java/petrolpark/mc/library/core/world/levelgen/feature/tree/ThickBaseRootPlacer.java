package petrolpark.mc.library.core.world.levelgen.feature.tree;

import java.util.Optional;
import java.util.function.BiConsumer;

import javax.annotation.Nonnull;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.rootplacers.AboveRootPlacement;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacerType;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import petrolpark.mc.library.registry.PetrolparkFeatureTypes;
   
public class ThickBaseRootPlacer extends RootPlacer {
    
    public static final MapCodec<ThickBaseRootPlacer> CODEC = RecordCodecBuilder.mapCodec(instance -> 
        rootPlacerParts(instance)
        .and(FloatProvider.codec(1f, 8f).fieldOf("width").forGetter(ThickBaseRootPlacer::getWidth))
        .and(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("sapling").forGetter(ThickBaseRootPlacer::getSapling))
        .and(Codec.floatRange(0f, 8f).optionalFieldOf("trunk_offset_x", 0f).forGetter(ThickBaseRootPlacer::getOffset))
        .apply(instance, ThickBaseRootPlacer::new)
    );

    protected final FloatProvider width;
    protected final Block sapling;
    /**
     * Offset (in both X and Z) of the center of the root distribution from the origin block.
     * For a 2x2 trunk (where the origin is the north-west corner) this should be {@code 0.5}; for 4x4, {@code 1.5}, etc.
     */
    protected final float offset;

    public ThickBaseRootPlacer(IntProvider trunkOffset, BlockStateProvider rootProvider, Optional<AboveRootPlacement> aboveRootPlacement, FloatProvider width, Block sapling) {
        this(trunkOffset, rootProvider, aboveRootPlacement, width, sapling, 0f);
    };

    public ThickBaseRootPlacer(IntProvider trunkOffset, BlockStateProvider rootProvider, Optional<AboveRootPlacement> aboveRootPlacement, FloatProvider width, Block sapling, float offset) {
        super(trunkOffset, rootProvider, aboveRootPlacement);
        this.width = width;
        this.sapling = sapling;
        this.offset = offset;
    };

    public FloatProvider getWidth() {
        return width;
    };

    public Block getSapling() {
        return sapling;
    };

    public float getOffset() {
        return offset;
    };

    @Override
    public boolean placeRoots(
        @Nonnull LevelSimulatedReader level,
        @Nonnull BiConsumer<BlockPos, BlockState> blockSetter,
        @Nonnull RandomSource random,
        @Nonnull BlockPos origin,
        @Nonnull BlockPos trunkOrigin,
        @Nonnull TreeConfiguration treeConfig
    ) {
        final float width = getWidth().sample(random);
        final int min = Mth.floor(offset - width);
        final int max = Mth.ceil(offset + width);
        final float centerX = origin.getX() + offset;
        final float centerZ = origin.getZ() + offset;
        final float height = (trunkOrigin.getY() - origin.getY()) / (width * width); // Normalize
        if (!(level instanceof LevelReader levelReader)) return false;

        return BlockPos.betweenClosedStream(origin.offset(min, 0, min), origin.offset(max, 0, max)).allMatch(pos -> {
            final float dx = pos.getX() - centerX;
            final float dz = pos.getZ() - centerZ;
            float y = Math.min(0, Mth.sqrt(dx * dx + dz * dz) - width);
            y = height * y * y; // Quadratic shape of trunk
            final int floorY = (int)y;

            boolean placedRoot = false;

            for (int i = 0; i < floorY; i++) {
                BlockPos rootPos = pos.above(i);
                if (!canPlaceRoot(level, rootPos)) return false; // Don't end up with floating blocks
                placedRoot = true;
                placeRoot(level, blockSetter, random, rootPos, treeConfig, origin);
            };

            if (random.nextFloat() < y - floorY) {
                BlockPos rootPos = pos.above(floorY);
                if (canPlaceRoot(level, rootPos)) {
                    placeRoot(level, blockSetter, random, rootPos, treeConfig, origin);
                    placedRoot = true;
                };
            };

            if (placedRoot) { // Dirt beneath any roots
                if (!sapling.defaultBlockState().canSurvive(levelReader, pos)) return !treeConfig.forceDirt; // If this Block would not have been replaceable, then fail if we insist on placing the dirt
                if (!levelReader.getBlockState(pos.below()).onTreeGrow(levelReader, blockSetter, random, pos, treeConfig)) blockSetter.accept(pos.below(), treeConfig.dirtProvider.getState(random, pos.below())); 
            };
            
            return true;
        });
    };

    @Override
    protected RootPlacerType<ThickBaseRootPlacer> type() {
        return PetrolparkFeatureTypes.THICK_BASE_ROOT_PLACER.get();
    };

    protected void placeRoot(@Nonnull LevelSimulatedReader level, @Nonnull BiConsumer<BlockPos, BlockState> blockSetter, @Nonnull RandomSource random, @Nonnull BlockPos pos, @Nonnull TreeConfiguration treeConfig, BlockPos origin) {
        if (isTrunk(pos, origin)) {
            if (canPlaceRoot(level, pos)) blockSetter.accept(pos, getPotentiallyWaterloggedState(level, pos, treeConfig.trunkProvider.getState(random, pos))); // Middle blocks are trunks
        } else {
            placeRoot(level, (p, s) -> blockSetter.accept(p, rotateToFaceOrigin(pos, s, origin)), random, pos, treeConfig);
        };
    };

    /**
     * Whether the given position lies within the trunk footprint (e.g. the 2x2 square for an offset of {@code 0.5}).
     */
    protected boolean isTrunk(BlockPos pos, BlockPos origin) {
        final int trunkSize = Math.round(2f * offset);
        final int dx = pos.getX() - origin.getX();
        final int dz = pos.getZ() - origin.getZ();
        return dx >= Math.min(0, trunkSize) && dx <= Math.max(0, trunkSize) && dz >= Math.min(0, trunkSize) && dz <= Math.max(0, trunkSize);
    };

    public BlockState rotateToFaceOrigin(BlockPos pos, BlockState state, BlockPos origin) {
        Direction facing = Direction.getNearest(origin.getX() + offset - pos.getX(), origin.getY() - pos.getY(), origin.getZ() + offset - pos.getZ());
        if (facing == Direction.DOWN) facing = Direction.UP;
        if (state.hasProperty(BlockStateProperties.FACING)) return state.setValue(BlockStateProperties.FACING, facing);
        else if (state.hasProperty(BlockStateProperties.AXIS)) return state.setValue(BlockStateProperties.AXIS, facing.getAxis()); // Rotate Wood blocks to face the origin
        return state;
    };
    
};
