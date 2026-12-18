package petrolpark.mc.library.core.data.loot.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import petrolpark.mc.library.registry.PetrolparkLootModifierTypes;
import petrolpark.mc.library.util.codec.CodecHelper;

public record SetWeightLootPoolEntryModifier(int weight) implements ILootPoolSingletonEntryModifier {

    public static final MapCodec<SetWeightLootPoolEntryModifier> CODEC = CodecHelper.singleFieldMap(Codec.INT, "weight", SetWeightLootPoolEntryModifier::weight, SetWeightLootPoolEntryModifier::new);

    @Override
    public LootPoolSingletonContainer modifySingleton(HolderLookup.Provider registries, LootTable lootTable, LootPool pool, LootPoolSingletonContainer entry) {
        entry.weight = weight();
        return entry;
    };

    @Override
    public LootPoolEntryModifierType getType() {
        return PetrolparkLootModifierTypes.SET_WEIGHT.get();
    };
    
};
