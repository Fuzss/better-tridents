package fuzs.bettertridents.common.client.handler;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;

public class TridentMeleeJabHandler {
    public static final float HOLD_UP_OFFSET = 0.2F;
    public static final float JAB_FORWARD_OFFSET = 0.5F;

    public static void onExtractRenderState(Entity entity, EntityRenderState renderState, float partialTick) {
        if (!(entity instanceof Player player) || !(renderState instanceof AvatarRenderState avatarRenderState)) {
            return;
        }

        if (!isMeleeJabItem(player.getMainHandItem())) {
            return;
        }

        if (player.isAutoSpinAttack()
                || player.isUsingItem() && player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
            return;
        }

        if (player.getMainArm() == HumanoidArm.RIGHT) {
            avatarRenderState.rightArmPose = HumanoidModel.ArmPose.SPEAR;
        } else {
            avatarRenderState.leftArmPose = HumanoidModel.ArmPose.SPEAR;
        }
    }

    public static boolean isMeleeJabItem(ItemStack itemStack) {
        if (!itemStack.is(Items.TRIDENT)) {
            return false;
        }

        SwingAnimation attackAnimation = itemStack.get(DataComponents.ATTACK_ANIMATION);
        return attackAnimation != null && attackAnimation.type() == SwingAnimationType.STAB;
    }
}
