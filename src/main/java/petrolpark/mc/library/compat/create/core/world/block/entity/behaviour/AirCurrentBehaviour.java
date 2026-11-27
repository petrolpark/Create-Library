package petrolpark.mc.library.compat.create.core.world.block.entity.behaviour;

import javax.annotation.Nullable;

import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.Direction;

public class AirCurrentBehaviour extends BlockEntityBehaviour {

    public static final BehaviourType<AirCurrentBehaviour> TYPE = new BehaviourType<>();

    @Nullable
    protected final AirTicker ticker;

    public AirCurrentBehaviour(SmartBlockEntity be, AirTicker ticker) {
        super(be);
        this.ticker = ticker;
    };

    protected AirCurrentBehaviour(SmartBlockEntity be) {
        super(be);
        ticker = null;
    };

    /**
     * Called every tick that an {@link AirCurrent} affects this Block Entity, on both client and server,
     * for each Air Current affecting this block (so potentially multiple).
     * @param airCurrent
     * @param processingType
     * @param distance Number of Blocks between the Air Current's source and this Block (so {@code 1} means this Block is directly adjacent to the source)
     * @param terminal Whether this Block is the one at the end of the Air Current, as opposed to being one which the Air Current passes through
     */
    public void tickAir(AirCurrent airCurrent, @Nullable FanProcessingType processingType, int distance, boolean terminal) {
        if (ticker != null) ticker.tickAir(airCurrent, processingType, distance, terminal);
    };

    /**
     * Get the side of this Block from which air is flowing (i.e. the upstream side).
     * This is the side facing the source for pushing Air Currents, and the opposite one for pulling Air Currents.
     */
    public static Direction getUpstreamSide(AirCurrent airCurrent) {
        return airCurrent.pushing ? airCurrent.direction.getOpposite() : airCurrent.direction;
    };

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    };

    @FunctionalInterface
    public static interface AirTicker {

        public void tickAir(AirCurrent airCurrent, @Nullable FanProcessingType processingType, int distance, boolean terminal);
    };

    public static record Cached(AirCurrentBehaviour behaviour, @Nullable FanProcessingType processingType, int distance, boolean terminal) {

        public void tick(AirCurrent airCurrent) {
            if (behaviour.blockEntity.isRemoved()) return;
            behaviour.tickAir(airCurrent, processingType, distance, terminal);
        };
    };

};
