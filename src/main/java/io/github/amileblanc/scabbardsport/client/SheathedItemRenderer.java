package io.github.amileblanc.scabbardsport.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import io.github.amileblanc.scabbardsport.component.ModDataComponents;
import io.github.amileblanc.scabbardsport.component.StoredItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

//Draws the sheathed item, turned around, behind the scabbard's own sprite
public class SheathedItemRenderer implements SpecialModelRenderer<StoredItem> {

    @Override
    public StoredItem extractArgument(ItemStack scabbard) {
        return scabbard.get(ModDataComponents.STORED_ITEM);
    }

    @Override
    public void submit(StoredItem stored, PoseStack poseStack, SubmitNodeCollector submit, int light, int overlay,
                       boolean hasFoil, int outlineColor) {
        if (stored == null) {return;}

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.rotate(new Quaternionf().rotationZ((float) Math.PI));
        poseStack.scale(1.0F, 1.0F, 0.95F);

        ItemStackRenderState item = new ItemStackRenderState();
        Minecraft client = Minecraft.getInstance();
        client.getItemModelResolver().updateForTopItem(item, stored.stack(),
                ItemDisplayContext.NONE, client.level, null, 0);
        item.submit(poseStack, submit, light, overlay, outlineColor);

        poseStack.popPose();
    }

    @Override
    public void getExtents(Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0.0F, 0.0F, 0.0F));
        output.accept(new Vector3f(1.0F, 1.0F, 1.0F));
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<StoredItem> {
        public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

        @Override
        public MapCodec<Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<StoredItem> bake(SpecialModelRenderer.BakingContext context) {
            return new SheathedItemRenderer();
        }
    }
}
