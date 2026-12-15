package fuzs.bettertridents.common.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.bettertridents.common.client.handler.TridentMeleeJabHandler;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class FirstPersonHandsAndItemsRendererMixin {

    @Inject(method = "submitArmWithItem",
            at = @At(value = "FIELD",
                     target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;currentSwing:Lnet/minecraft/world/entity/LivingEntity$SwingDescription;",
                     opcode = Opcodes.GETFIELD))
    private void submitArmWithItem(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTicks, float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo callback) {
        if (!TridentMeleeJabHandler.isMeleeJabItem(itemStack)) {
            return;
        }

        AvatarRenderState avatarRenderState = playerState.avatarRenderState;
        if (avatarRenderState == null || avatarRenderState.isAutoSpinAttack
                || avatarRenderState.isUsingItem && avatarRenderState.useItemHand == hand) {
            return;
        }

        float progress = Math.clamp(Mth.sin(attack * Mth.PI), 0.0F, 1.0F);
        poseStack.translate(0.0F,
                TridentMeleeJabHandler.HOLD_UP_OFFSET * (1.0F - progress),
                -TridentMeleeJabHandler.JAB_FORWARD_OFFSET * progress);
    }
}
