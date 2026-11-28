package petrolpark.mc.library.core.client.outline;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nonnull;

import org.joml.Vector3f;
import org.joml.Vector4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.outliner.Outline;
import net.createmod.catnip.render.PonderRenderTypes;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import petrolpark.mc.library.compat.create.RequiresCreate;
import petrolpark.mc.library.mixin.compat.create.accessor.client.OutlineParamsAccessor;
import petrolpark.mc.library.util.Mask;

@RequiresCreate
public class MaskOutline extends Outline {

    protected final Vec3 origin;
    protected final List<MaskOutline.Edge> edges = new ArrayList<>();

    public MaskOutline(Mask mask, Vec3 origin, float pixelSize, float height) {
        this.origin = origin;
        for (int y = mask.minY(); y <= mask.maxY() + 1; y++) {
            int runStart = Integer.MIN_VALUE;
            for (int x = mask.minX(); x <= mask.maxX() + 1; x++) {
                final boolean boundary = x <= mask.maxX() && mask.get(x, y - 1) != mask.get(x, y);
                if (boundary && runStart == Integer.MIN_VALUE) runStart = x;
                else if (!boundary && runStart != Integer.MIN_VALUE) {
                    addHorizontal(runStart * pixelSize, y * pixelSize, Direction.EAST, (x - runStart) * pixelSize, height);
                    runStart = Integer.MIN_VALUE;
                };
            };
        };
        for (int x = mask.minX(); x <= mask.maxX() + 1; x++) {
            int runStart = Integer.MIN_VALUE;
            for (int y = mask.minY(); y <= mask.maxY() + 1; y++) {
                final boolean boundary = y <= mask.maxY() && mask.get(x - 1, y) != mask.get(x, y);
                if (boundary && runStart == Integer.MIN_VALUE) runStart = y;
                else if (!boundary && runStart != Integer.MIN_VALUE) {
                    addHorizontal(x * pixelSize, runStart * pixelSize, Direction.SOUTH, (y - runStart) * pixelSize, height);
                    runStart = Integer.MIN_VALUE;
                };
            };
        };
        for (int x = mask.minX(); x <= mask.maxX() + 1; x++) {
            for (int y = mask.minY(); y <= mask.maxY() + 1; y++) {
                final boolean a = mask.get(x - 1, y - 1), b = mask.get(x, y - 1), c = mask.get(x - 1, y), d = mask.get(x, y);
                final int count = (a ? 1 : 0) + (b ? 1 : 0) + (c ? 1 : 0) + (d ? 1 : 0);
                if (count == 1 || count == 3 || (count == 2 && a == d)) edges.add(new MaskOutline.Edge(new Vector3f(x * pixelSize, 0f, y * pixelSize), Direction.UP, height));
            };
        };
    };

    private void addHorizontal(float x, float z, Direction direction, float length, float height) {
        edges.add(new MaskOutline.Edge(new Vector3f(x, 0f, z), direction, length));
        edges.add(new MaskOutline.Edge(new Vector3f(x, height, z), direction, length));
    };

    @Override
    public void render(@Nonnull PoseStack poseStack, @Nonnull SuperRenderTypeBuffer buffer, @Nonnull Vec3 camera, float pt) {
        final float lineWidth = params.getLineWidth();
        if (lineWidth == 0f || edges.isEmpty()) return;
        final VertexConsumer consumer = buffer.getBuffer(PonderRenderTypes.outlineSolid());
        params.loadColor(colorTemp);
        final Vector4f color = colorTemp;
        final int lightmap = ((OutlineParamsAccessor)params).getLightmap();
        final boolean disableLineNormals = ((OutlineParamsAccessor)params).getDisableLineNormals();

        poseStack.pushPose();
        poseStack.translate(origin.x - camera.x, origin.y - camera.y, origin.z - camera.z);
        final PoseStack.Pose pose = poseStack.last();
        for (MaskOutline.Edge edge : edges) bufferCuboidLine(pose, consumer, edge.start(), edge.direction(), edge.length(), lineWidth, color, lightmap, disableLineNormals);
        poseStack.popPose();
    };

    protected static record Edge(Vector3f start, Direction direction, float length) {};

};
