package fuzs.bettertridents.common.world.entity.item;

import fuzs.bettertridents.common.handler.LoyalDropsHandler;
import fuzs.bettertridents.common.init.ModRegistry;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class LoyalExperienceOrb extends ExperienceOrb {
    public static final String TAG_OWNER = "Owner";
    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_OWNER = SynchedEntityData.defineId(
            LoyalExperienceOrb.class,
            EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final EntityDataAccessor<Byte> DATA_LOYALTY = SynchedEntityData.defineId(LoyalExperienceOrb.class,
            EntityDataSerializers.BYTE);
    /**
     * @see ExperienceOrb#LIFETIME
     */
    private static final int LIFETIME = 6000;

    public LoyalExperienceOrb(ServerLevel level, Vec3 pos, int value, @Nullable UUID owner, int loyaltyLevel) {
        super(ModRegistry.LOYAL_EXPERIENCE_ORB_ENTITY_TYPE.value(), level);
        this.setPos(pos);
        this.setYRot(this.random.nextFloat() * 360.0F);
        Vec3 randomMovement = new Vec3((this.random.nextDouble() * 0.2 - 0.1) * 2.0,
                this.random.nextDouble() * 0.2 * 2.0,
                (this.random.nextDouble() * 0.2 - 0.1) * 2.0);
        double size = this.getBoundingBox().getSize();
        this.setDeltaMovement(randomMovement);
        if (!level.noCollision(this.getBoundingBox())) {
            this.unstuckIfPossible(size);
        }
        this.getEntityData().set(DATA_VALUE, value);
        this.getEntityData().set(DATA_OWNER, Optional.ofNullable(owner).map(EntityReference::of));
        LoyalItemEntity.setLoyaltyLevel(this.getEntityData(), DATA_LOYALTY, loyaltyLevel);
    }

    public LoyalExperienceOrb(EntityType<? extends ExperienceOrb> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_OWNER, Optional.empty());
        builder.define(DATA_LOYALTY, (byte) 0);
    }

    @Override
    public void tick() {
        Player player = this.getOwningPlayer();
        if (player != null) {
            LoyalDropsHandler.tickLoyalEntity(this, player, this.getEntityData().get(DATA_LOYALTY));
            // Allow this to age, just in case something is wrong, so we don't stay in the world forever.
            this.age++;
            if (this.age >= LIFETIME) {
                this.discard();
            }
        } else if (!this.level().isClientSide()) {
            super.tick();
        }
    }

    private Optional<EntityReference<LivingEntity>> getOwnerReference() {
        return this.getEntityData().get(DATA_OWNER);
    }

    private @Nullable Player getOwningPlayer() {
        Optional<LivingEntity> owner = this.getOwnerReference()
                .map((EntityReference<LivingEntity> entityReference) -> entityReference.getEntity(this.level(),
                        LivingEntity.class))
                .filter(EntitySelector.NO_SPECTATORS);
        return owner.isPresent() && owner.get() instanceof Player player ? player : null;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        this.getOwnerReference().ifPresent((EntityReference<LivingEntity> entityReference) -> {
            entityReference.store(compound, TAG_OWNER);
        });

    }

    @Override
    protected void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.getEntityData().set(DATA_OWNER, Optional.ofNullable(EntityReference.read(compound, TAG_OWNER)));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }
}
