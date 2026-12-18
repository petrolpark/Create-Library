package petrolpark.mc.library.compat.create.shared.content.kinetics.horseMill;

import java.util.Optional;
import java.util.function.Consumer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;

import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import petrolpark.mc.library.util.AdvancementHelper;

public class AssembleHorseMillContraptionCriterionTrigger extends SimpleCriterionTrigger<AssembleHorseMillContraptionCriterionTrigger.Instance> {
    
    public void trigger(ServerPlayer player, ControlledContraptionEntity entity) {
        trigger(player, instance -> instance.matches(player, entity));
    };

    public Consumer<ServerPlayer> trigger(ControlledContraptionEntity entity) {
        return player -> trigger(player, entity);
    };

    public record Instance(Optional<ContextAwarePredicate> player, Optional<EntityPredicate> contraption) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<AssembleHorseMillContraptionCriterionTrigger.Instance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ContextAwarePredicate.CODEC.optionalFieldOf("owner").forGetter(AssembleHorseMillContraptionCriterionTrigger.Instance::player),
            EntityPredicate.CODEC.optionalFieldOf("contraption").forGetter(AssembleHorseMillContraptionCriterionTrigger.Instance::contraption)
        ).apply(instance, AssembleHorseMillContraptionCriterionTrigger.Instance::new));

        boolean matches(ServerPlayer player, ControlledContraptionEntity entity) {
            return AdvancementHelper.testEntity(player, contraption(), entity);
        };
    };

    @Override
    public Codec<AssembleHorseMillContraptionCriterionTrigger.Instance> codec() {
        return AssembleHorseMillContraptionCriterionTrigger.Instance.CODEC;
    };
};
