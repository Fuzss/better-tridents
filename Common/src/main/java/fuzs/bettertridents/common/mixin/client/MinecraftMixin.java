package fuzs.bettertridents.common.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fuzs.bettertridents.common.client.handler.TridentMeleeJabHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
abstract class MinecraftMixin extends ReentrantBlockableEventLoop<Runnable> {

    public MinecraftMixin(String name, boolean propagatesCrashes) {
        super(name, propagatesCrashes);
    }

    @WrapWithCondition(method = "startAttack",
                       at = @At(value = "INVOKE",
                                target = "Lnet/minecraft/client/player/LocalPlayer;resetAttackStrengthTicker()V"))
    private boolean startAttack(LocalPlayer player) {
        if (!TridentMeleeJabHandler.isMeleeJabItem(player.getMainHandItem())) {
            return true;
        }

        player.resetOnlyAttackStrengthTicker();
        return false;
    }
}
