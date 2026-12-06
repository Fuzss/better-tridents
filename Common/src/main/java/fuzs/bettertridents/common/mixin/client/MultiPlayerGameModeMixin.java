package fuzs.bettertridents.common.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import fuzs.bettertridents.common.client.handler.TridentMeleeJabHandler;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
abstract class MultiPlayerGameModeMixin {

    @WrapWithCondition(method = "attack",
                       at = @At(value = "INVOKE",
                                target = "Lnet/minecraft/world/entity/player/Player;resetAttackStrengthTicker()V"))
    private boolean attack(Player player) {
        if (!TridentMeleeJabHandler.isMeleeJabItem(player.getMainHandItem())) {
            return true;
        }

        player.resetOnlyAttackStrengthTicker();
        return false;
    }
}
