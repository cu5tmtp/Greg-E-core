package net.cu5tmtp.GregECore.mixin.gregtech;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.integration.xei.widgets.GTRecipeWidget;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.collider.ColliderRecipe;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.recipe.GregERecipeTypes;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = GTRecipeWidget.class, remap = false)
public abstract class GTRecipeWidgetMixin {

    @Shadow
    @Final
    private GTRecipe recipe;

    @Inject(method = "getRecipeParaText", at = @At("HEAD"), cancellable = true)
    private static void grege$showCollisionSpeed(GTRecipe recipe, int duration, EnergyStack.WithIO energy,
                                                    CallbackInfoReturnable<List<Component>> callback) {
        if (recipe.recipeType == GregERecipeTypes.PARTICLE_COLLISION) {
            callback.setReturnValue(List.of(Component.translatable("gregecore.collider.recipe_speed",
                    ColliderRecipe.getMinSpeed(recipe.data), ColliderRecipe.getMaxSpeed(recipe.data))));
        }
    }

    @ModifyConstant(method = "setRecipeWidget", constant = @Constant(intValue = 21))
    private int grege$closeGap(int height) {
        return recipe.recipeType == GregERecipeTypes.PARTICLE_COLLISION ? height - 10 : height;
    }
}
