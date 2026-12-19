package petrolpark.mc.library.compat.jei.drawable;

import javax.annotation.ParametersAreNonnullByDefault;

import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;

@ParametersAreNonnullByDefault
public record MobEffectIconDrawable(Holder<MobEffect> effect) implements IDrawable {

    @Override
    public int getWidth() {
        return 18;
    };

    @Override
    public int getHeight() {
        return 18;
    };

    @Override
    public void draw(GuiGraphics guiGraphics, int xOffset, int yOffset) {
        guiGraphics.blit(0, 0, 0, 18, 18, Minecraft.getInstance().getMobEffectTextures().get(effect()));
    };
    
};
