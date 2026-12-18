package petrolpark.mc.library.core.data.reward.generator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import javax.annotation.ParametersAreNonnullByDefault;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import petrolpark.mc.library.core.data.IEntityTarget;
import petrolpark.mc.library.core.data.reward.GiveItemReward;
import petrolpark.mc.library.core.data.reward.IReward;
import petrolpark.mc.library.registry.PetrolparkRewardGeneratorTypes;
import petrolpark.mc.library.util.DataValidationHelper;

/**
 * <p>{@code petrolpark:loot}</p>
 * 
 */
@ParametersAreNonnullByDefault
public record LootTableRewardGenerator(IEntityTarget target, List<LootItemFunction> lateFunctions, Holder<LootTable> lootTable) implements IContextEntityRewardGenerator {

    public static final MapCodec<LootTableRewardGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            IEntityTarget.STRICT_CODEC.fieldOf("target").forGetter(LootTableRewardGenerator::target),
            ConditionalOps.decodeListWithElementConditions(LootItemFunctions.ROOT_CODEC).optionalFieldOf("late_functions", Collections.emptyList()).forGetter(LootTableRewardGenerator::lateFunctions),
            LootTable.CODEC.fieldOf("loot_table").forGetter(LootTableRewardGenerator::lootTable)
        ).apply(instance, LootTableRewardGenerator::new)
    );

    @Override
    public Stream<Holder<IReward>> generate(LootContext context) {
        final List<Holder<IReward>> rewards = new ArrayList<>();
        lootTable().value().getRandomItems(context, stack -> rewards.add(Holder.direct(new GiveItemReward(stack, lateFunctions()))));
        return rewards.stream();
    };

    @Override
    public RewardGeneratorType getType() {
        return PetrolparkRewardGeneratorTypes.LOOT_TABLE.get();
    };

    @Override
    public void validate(ValidationContext context) {
        IContextEntityRewardGenerator.super.validate(context);
        DataValidationHelper.validateLootTableHolder(lootTable(), context, "lootTable");
    };

    @Override
    public void validateRewards(ValidationContext context) {
        for (int i = 0; i < lateFunctions.size(); i++)
            lateFunctions().get(i).validate(context.forChild(".lateLootItemFunction["+ i + "]"));
    };
    
};
