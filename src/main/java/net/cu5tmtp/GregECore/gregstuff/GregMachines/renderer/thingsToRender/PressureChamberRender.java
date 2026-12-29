package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.thingsToRender;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.machines.misc.PressureChamber;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.GregERender;
import net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common.SmoothProgress;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PressureChamberRender extends GregERender<PressureChamber, PressureChamberRender> {

    public static final Codec<PressureChamberRender> CODEC = Codec.unit(new PressureChamberRender());
    public static final DynamicRenderType<PressureChamber, PressureChamberRender> TYPE = new DynamicRenderType<>(PressureChamberRender.CODEC);

    private static final float MAX_RADIUS = 0.75F; // Poloměr zmenšen z 1.2 na 0.75, aby nezasahoval do skla
    private static final float MIN_RADIUS = 0.1F;
    private static final SmoothProgress PROGRESS = new SmoothProgress(0.05F);

    public PressureChamberRender() {
        super(4.0D);
    }

    @Override
    public DynamicRenderType<PressureChamber, PressureChamberRender> getType() {
        return TYPE;
    }

    @Override
    protected boolean isVisible(PressureChamber machine) {
        if (!machine.isFormed()) {
            PROGRESS.remove(machine.getPos());
        }
        return machine.isFormed();
    }

    @Override
    public void render(PressureChamber machine, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        float time = machine.getOffsetTimer() + partialTick;
        float progress = PROGRESS.update(machine.getPos(), machine.getRecipeLogic(), partialTick);
        GTRecipe recipe = machine.getRecipeLogic().getLastRecipe();
        if (!machine.getRecipeLogic().isWorking() || recipe == null) {
            return;
        }

        List<ItemStack> items = new ArrayList<>();
        for (var content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            if (content.getContent() instanceof SizedIngredient sizedIngredient) {
                ItemStack[] stacks = sizedIngredient.getInner().getItems();
                if (stacks.length > 0) {
                    items.add(stacks[0]);
                }
            }
        }

        Direction right = machine.getFrontFacing().getCounterClockWise();
        Direction back = machine.getFrontFacing().getOpposite();
        float centerX = 0.5F + (right.getStepX() + back.getStepX()) * 1.5F;
        float centerZ = 0.5F + (right.getStepZ() + back.getStepZ()) * 1.5F;
        float radius = Mth.lerp(progress, MAX_RADIUS, MIN_RADIUS);

        for (int i = 0; i < items.size(); i++) {
            float angle = (time * 2.0F + (float) i / items.size() * 360.0F) * Mth.DEG_TO_RAD;
            poseStack.pushPose();
            poseStack.translate(centerX + radius * Mth.cos(angle), 1.3125F, centerZ + radius * Mth.sin(angle));
            poseStack.mulPose(Axis.YP.rotationDegrees(time * 3.0F));
            poseStack.scale(0.8F, 0.8F, 0.8F);
            renderItem(items.get(i), ItemDisplayContext.GROUND, FULL_BRIGHT, packedOverlay, poseStack, buffer, machine.getLevel());
            poseStack.popPose();
        }
    }

    public static void init() {}
}
