// package petrolpark.mc.library.core.world.item.decay;

// import javax.annotation.Nonnull;

// import net.minecraft.core.BlockPos;
// import net.minecraft.core.HolderLookup;
// import net.minecraft.core.component.DataComponentMap;
// import net.minecraft.nbt.CompoundTag;
// import net.minecraft.nbt.NbtOps;
// import net.minecraft.nbt.Tag;
// import net.minecraft.resources.RegistryOps;
// import net.minecraft.world.item.BlockItem;
// import net.minecraft.world.item.ItemStack;
// import net.minecraft.world.level.Level;
// import net.minecraft.world.level.block.entity.BlockEntity;
// import net.minecraft.world.level.block.entity.BlockEntityType;
// import net.minecraft.world.level.block.state.BlockState;
// import petrolpark.mc.library.compat.create.RequiresCreate;
// import petrolpark.mc.library.core.flags.FlaggableSmartBlockEntity;
// import petrolpark.mc.library.core.world.item.decay.product.IDecayProduct;
// import petrolpark.mc.library.registry.PetrolparkDataComponentTypes;
// import petrolpark.mc.library.util.BlockHelper;

// @RequiresCreate
// public class DecayingSmartBlockEntity extends FlaggableSmartBlockEntity {

//     public IDecayProduct decayProduct;
//     public DecayTime decayTime;
//     public Long decayStartTime;

//     public boolean itemRetainsDecay;

//     public DecayingSmartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
//         super(type, pos, state);
//     };

//     public void updateDecay() {

//     };

//     public ItemStack asDecayingItemStack() {
//         final ItemStack stack = getBlockState().getBlock().asItem().getDefaultInstance();
//         stack.applyComponents(collectComponents());
//         return stack;
//     };

//     public void setFromDecayProduct(ItemStack stack) {
//         final Level level = getLevel();
//         if (level == null) return;
//         if (!(stack.getItem() instanceof BlockItem item)) return;
//         level.setBlockAndUpdate(getBlockPos(), BlockHelper.copyAll(item.getBlock().defaultBlockState(), getBlockState()));
//         final BlockEntity newBE = level.getBlockEntity(getBlockPos());
//         if (newBE != null) newBE.applyComponentsFromItemStack(stack);
//     };

//     @Override
//     protected void collectImplicitComponents(@Nonnull DataComponentMap.Builder components) {
//         super.collectImplicitComponents(components);
//         if (!itemRetainsDecay) return;
//         components.set(PetrolparkDataComponentTypes.DECAY_PRODUCT, decayProduct);
//         components.set(PetrolparkDataComponentTypes.DECAY_TIME, decayTime);
//         components.set(PetrolparkDataComponentTypes.DECAY_START_TIME, decayStartTime);
//     };

//     @Override
//     protected void applyImplicitComponents(@Nonnull DataComponentInput componentInput) {
//         super.applyImplicitComponents(componentInput);
//         decayProduct = componentInput.get(PetrolparkDataComponentTypes.DECAY_PRODUCT);
//         decayTime = componentInput.get(PetrolparkDataComponentTypes.DECAY_TIME);
//         decayStartTime = componentInput.get(PetrolparkDataComponentTypes.DECAY_START_TIME);
//     };

//     @Override
//     protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
//         super.read(tag, registries, clientPacket);
//         final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
//         decayProduct = tag.contains("product") ? IDecayProduct.CODEC.parse(ops, tag.get("product")).result().orElse(null) : null;
//         decayTime = tag.contains("time") ? DecayTime.CODEC.parse(ops, tag.get("time")).result().orElse(null) : null;
//         decayStartTime = tag.contains("start_time", Tag.TAG_LONG) ? tag.getLong("start_time") : null;
//         itemRetainsDecay = tag.getBoolean("item_retains_decay");
//     };

//     @Override
//     protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
//         super.write(tag, registries, clientPacket);
//         final RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
//         if (decayProduct != null) tag.put("product", IDecayProduct.CODEC.encodeStart(ops, decayProduct).getOrThrow());
//         if (decayTime != null) tag.put("time", DecayTime.CODEC.encodeStart(ops, decayTime).getOrThrow());
//         tag.putLong("start_time", decayStartTime);
//         tag.putBoolean("item_retains_decay", itemRetainsDecay);
//     };
    
// };
