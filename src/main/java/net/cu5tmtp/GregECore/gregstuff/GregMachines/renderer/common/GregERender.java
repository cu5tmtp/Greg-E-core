package net.cu5tmtp.GregECore.gregstuff.GregMachines.renderer.common;

import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class GregERender<T extends WorkableElectricMultiblockMachine, S extends GregERender<T, S>> extends DynamicRender<T, S> {

    public static final int VIEW_DISTANCE = 256;

    protected static final int FULL_BRIGHT = LightTexture.FULL_BRIGHT;
    protected static final ResourceLocation WHITE_CONCRETE = ResourceLocation.parse("minecraft:block/white_concrete");
    protected static final ResourceLocation BLACK_CONCRETE = ResourceLocation.parse("minecraft:block/black_concrete");
    protected static final ResourceLocation IRON_BLOCK = ResourceLocation.parse("minecraft:block/iron_block");

    private final double reach;

    protected GregERender(double reach) {
        this.reach = reach;
    }

    protected static TextureAtlasSprite sprite(ResourceLocation texture) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
    }

    protected static void renderItem(ItemStack stack, ItemDisplayContext context, int light, int overlay,
                                     PoseStack poseStack, MultiBufferSource buffer, Level level) {
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, context, light, overlay, poseStack, buffer, level, 0);
    }

    @Override
    public boolean shouldRender(T machine, Vec3 cameraPos) {
        boolean inWorld = machine.getLevel() == Minecraft.getInstance().level;
        return isVisible(machine) && (!inWorld || super.shouldRender(machine, cameraPos));
    }

    protected boolean isVisible(T machine) {
        return machine.isFormed();
    }

    @Override
    public boolean shouldRenderOffScreen(T machine) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(T machine) {
        return new AABB(machine.getPos()).inflate(reach);
    }
}
