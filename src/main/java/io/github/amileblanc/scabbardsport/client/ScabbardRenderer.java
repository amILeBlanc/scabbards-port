package io.github.amileblanc.scabbardsport.client;

import com.mojang.blaze3d.vertex.PoseStack;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.client.TrinketRenderer;
import io.github.amileblanc.scabbardsport.component.ModDataComponents;
import io.github.amileblanc.scabbardsport.component.StoredItem;
import io.github.amileblanc.scabbardsport.item.ScabbardItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import org.joml.Quaternionf;

//Draws a worn scabbard, and whatever is sheathed in it, on the player
public class ScabbardRenderer implements TrinketRenderer {

    public enum Style {BACK_SWORD, BACK_HOLSTER, HIP}

    private final Style style;
    private final Model.Simple model;
    private final Identifier texture;
    private final Identifier overlayTexture;

    public ScabbardRenderer(Style style) {
        this.style = style;
        boolean holster = style == Style.BACK_HOLSTER;

        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("scabbard",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-1.0F, 0.0F, -2.5F, 5.0F, holster ? 3.0F : 12.0F, 1.0F),
                PartPose.ZERO);
        ModelPart root = LayerDefinition.create(mesh, 16, 16).bakeRoot();

        this.model = new Model.Simple(root, RenderTypes::entityCutout);
        this.texture = id(holster ? "weapon_holster_layer" : "scabbard_layer_0");
        this.overlayTexture = holster ? null : id("scabbard_layer_1");
    }

    private static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath("scabbards", "textures/entity/" + name + ".png");
    }

    @Override
    public void submit(ItemStack stack, TrinketSlotAccess slot, EntityModel<? extends LivingEntityRenderState> contextModel,
                       PoseStack poseStack, SubmitNodeCollector submit, int light, LivingEntityRenderState state,
                       float limbAngle, float limbDistance) {
        if (!(contextModel instanceof HumanoidModel<?> body) || !(state instanceof HumanoidRenderState humanoid)) {
            return;
        }

        LivingEntity entity = slot.inventory().getAttachment().getEntity();

        //a second scabbard in the same place is mirrored, using the left-handed placement
        boolean second = ScabbardItem.worn(entity).stream()
                .anyMatch(other -> other.slotType().getId().equals(slot.slotType().getId())
                        && other.index() < slot.index());
        boolean leftHanded = (humanoid.mainArm == HumanoidArm.LEFT) != second;
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        float armourDepth = !chest.isEmpty() && !chest.is(Items.ELYTRA) ? 0.05F : 0.0F;

        poseStack.pushPose();
        body.root().translateAndRotate(poseStack);
        body.body.translateAndRotate(poseStack);

        if (style == Style.HIP) {
            //leftHanded here means "worn on the right hip": only the side changes, not the angle
            poseStack.translate(leftHanded ? -0.29 : 0.27, 0.6, -0.35);
        } else {
            //the second one sits slightly further out so the two can cross
            poseStack.translate(-0.4, 0.05, 0.15 + armourDepth + (second ? 0.07F : 0.0F));
        }
        if (leftHanded && style != Style.HIP) {poseStack.translate(0.6, -0.11, 0.0);}
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);

        if (style == Style.HIP) {
            poseStack.rotate(new Quaternionf().rotationX(radians(-105)));
            poseStack.rotate(new Quaternionf().rotationY(radians(180)));
        } else {
            poseStack.rotate(new Quaternionf().rotationZ(radians(135)));
            poseStack.rotate(new Quaternionf().rotationY(radians(-90)));
            poseStack.rotate(new Quaternionf().rotationX(radians(-11)));
        }
        if (leftHanded && style != Style.HIP) {poseStack.rotate(new Quaternionf().rotationX(radians(90)));}

        submitSword(stack, poseStack, submit, light, state.outlineColor);

        poseStack.scale(1.1F, 1.1F, 1.1F);
        poseStack.rotate(new Quaternionf().rotationY(radians(90)));
        poseStack.rotate(new Quaternionf().rotationZ(radians(190)));
        poseStack.translate(-0.03, 0.12, style == Style.HIP ? 0.12 : 0.13);

        int color = 0xFF000000 | stack.getOrDefault(DataComponents.DYED_COLOR, new DyedItemColor(0xD37D19)).rgb();
        submit.order(0).submitModel(model, Unit.INSTANCE, poseStack, model.renderType(texture),
                light, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor);
        if (overlayTexture != null) {
            submit.order(1).submitModel(model, Unit.INSTANCE, poseStack, model.renderType(overlayTexture),
                    light, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor);
        }

        poseStack.popPose();
    }

    private static void submitSword(ItemStack scabbard, PoseStack poseStack, SubmitNodeCollector submit,
                                    int light, int outlineColor) {
        StoredItem stored = scabbard.get(ModDataComponents.STORED_ITEM);
        if (stored == null) {return;}

        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 0.95F);

        ItemStackRenderState sword = new ItemStackRenderState();
        Minecraft client = Minecraft.getInstance();
        client.getItemModelResolver().updateForTopItem(sword, stored.stack(),
                ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, client.level, null, 0);
        sword.submit(poseStack, submit, light, OverlayTexture.NO_OVERLAY, outlineColor);

        poseStack.popPose();
    }

    private static float radians(float degrees) {
        return (float) Math.toRadians(degrees);
    }
}
