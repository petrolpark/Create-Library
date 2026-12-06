package petrolpark.mc.library.core.world.block.waterColorTesting;

import javax.annotation.Nonnull;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.FluidRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import petrolpark.mc.library.core.client.debug.TestWaterColorCommand;

public class WaterColorTestingRenderer implements BlockEntityRenderer<WaterColorTestingBlockEntity> {

    public static final ResourceLocation WATER_STILL = ResourceLocation.withDefaultNamespace("block/water_still");

    public WaterColorTestingRenderer(BlockEntityRendererProvider.Context context) {};

    @Override
    public void render(@Nonnull WaterColorTestingBlockEntity blockEntity, float partialTick, @Nonnull PoseStack ms, @Nonnull MultiBufferSource buffer, int light, int overlay) {
        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(WATER_STILL);
        final VertexConsumer builder = FluidRenderHelper.getFluidBuilder(buffer);
        for (Direction side : Iterate.directions) {
            FluidRenderHelper.renderStillTiledFace(side, 0f, 0f, 1f, 1f, side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1f : 0f, builder, ms, light, TestWaterColorCommand.color, sprite);
        };
    };
};
