package net.cu5tmtp.GregECore.mixin.adastra;

import earth.terrarium.adastra.common.config.AdAstraConfig;
import earth.terrarium.adastra.common.menus.base.PlanetsMenuProvider;
import net.cu5tmtp.GregECore.gregstuff.GregUtils.notCoreStuff.sun.SunAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(value = PlanetsMenuProvider.class, remap = false)
public class PlanetsMenuProviderMixin {

    @Unique
    private static final ThreadLocal<ServerPlayer> grege$player = new ThreadLocal<>();

    @Inject(method = "writeExtraData", at = @At("HEAD"))
    private void grege$capturePlayer(ServerPlayer player, FriendlyByteBuf buf, CallbackInfo ci) {
        grege$player.set(player);
    }

    @Redirect(method = "writeExtraData", at = @At(value = "FIELD",
            target = "Learth/terrarium/adastra/common/config/AdAstraConfig;disabledPlanets:Ljava/lang/String;",
            opcode = Opcodes.GETSTATIC))
    private String grege$hideLockedSun() {
        ServerPlayer player = grege$player.get();
        grege$player.remove();
        String disabled = AdAstraConfig.disabledPlanets;
        return player == null ? disabled : SunAccess.disabledPlanetsFor(player, disabled);
    }
}
