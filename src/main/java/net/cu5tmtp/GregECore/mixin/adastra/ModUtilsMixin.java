package net.cu5tmtp.GregECore.mixin.adastra;

import earth.terrarium.adastra.api.planets.Planet;
import earth.terrarium.adastra.common.utils.ModUtils;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.sun.SunAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(value = ModUtils.class, remap = false)
public class ModUtilsMixin {

    @Inject(method = "canTeleportToPlanet", at = @At("HEAD"), cancellable = true)
    private static void grege$blockLockedSun(Player player, Planet planet, CallbackInfoReturnable<Boolean> cir) {
        if (player instanceof ServerPlayer && SunAccess.isSun(planet.dimension().location())
                && !SunAccess.isUnlocked(player)) {
            cir.setReturnValue(false);
        }
    }
}
