package petrolpark.mc.library.mixin.compat.create;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import petrolpark.mc.library.compat.create.core.world.block.entity.behaviour.AirCurrentBehaviour;

@Mixin(value = AirCurrent.class)
public abstract class AirCurrentMixin {

    @Shadow
    @Final
    public IAirCurrentSource source;

    @Shadow
    public Direction direction;

    @Shadow
    public float maxDistance;

    @Shadow
    private int getLimit() {
        throw new AssertionError();
    };

    @Shadow
    public abstract FanProcessingType getTypeAt(float offset);

    @Unique
    protected final List<AirCurrentBehaviour.Cached> petrolpark$affectedAirCurrentBehaviours = new ArrayList<>();

    @Inject(
        method = "Lcom/simibubi/create/content/kinetics/fan/AirCurrent;rebuild()V",
        at = @At("HEAD"),
        remap = false
    )
    public void petrolpark$clearAffectedAirCurrentBehaviours(CallbackInfo ci) {
        petrolpark$affectedAirCurrentBehaviours.clear();
    };

    @Inject(
        method = "Lcom/simibubi/create/content/kinetics/fan/AirCurrent;findAffectedHandlers()V",
        at = @At("RETURN"),
        remap = false
    )
    public void petrolpark$findAffectedAirCurrentBehaviours(CallbackInfo ci) {
        petrolpark$affectedAirCurrentBehaviours.clear();
        final Level level = source.getAirCurrentWorld();
        if (level == null || direction == null) return;
        final BlockPos start = source.getAirCurrentPos();
        final int limit = getLimit();

        // Blocks the Air Current passes through (the last of which may be the partially-penetrated end Block)
        boolean partialEnd = limit != maxDistance;
        for (int i = 1; i <= limit; i++) petrolpark$addIfPresent(level, start, i, partialEnd && i == limit);

        // Block whose face the Air Current just reaches
        if (!partialEnd) petrolpark$addIfPresent(level, start, limit + 1, true);
    };

    @Unique
    private void petrolpark$addIfPresent(Level level, BlockPos start, int distance, boolean terminal) {
        final BlockPos pos = start.relative(direction, distance);
        if (!level.isLoaded(pos)) return;
        final AirCurrentBehaviour behaviour = BlockEntityBehaviour.get(level, pos, AirCurrentBehaviour.TYPE);
        if (behaviour == null) return;
        FanProcessingType type = FanProcessingType.getAt(level, pos);
        if (type == null) type = getTypeAt(distance - 1);
        petrolpark$affectedAirCurrentBehaviours.add(new AirCurrentBehaviour.Cached(behaviour, type, distance, terminal));
    };

    @Inject(
        method = "Lcom/simibubi/create/content/kinetics/fan/AirCurrent;tick()V",
        at = @At("RETURN"),
        remap = false
    )
    public void petrolpark$tickAffectedAirCurrentBehaviours(CallbackInfo ci) {
        AirCurrent airCurrent = (AirCurrent)(Object)this;
        for (AirCurrentBehaviour.Cached affected : petrolpark$affectedAirCurrentBehaviours) affected.tick(airCurrent);
    };
};
