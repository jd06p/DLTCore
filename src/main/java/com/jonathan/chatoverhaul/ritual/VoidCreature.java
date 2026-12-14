package com.jonathan.chatoverhaul.ritual;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Transient visual only. No living attributes, AI, loot, or saved entity data. */
public final class VoidCreature extends Entity {
    private static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "dltcore");
    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "dltcore");
    public static final RegistryObject<EntityType<VoidCreature>> TYPE = TYPES.register("void_creature",
            () -> EntityType.Builder.<VoidCreature>of(VoidCreature::new, MobCategory.MISC)
                    .sized(46f / 16, 10).fireImmune().noSave().clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE).build("dltcore:void_creature"));
    public static final RegistryObject<SoundEvent> MUSIC = SOUNDS.register("ritual",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("dltcore", "ritual")));

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        SOUNDS.register(bus);
    }

    private VoidCreature(EntityType<? extends VoidCreature> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
        setInvulnerable(true);
    }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public void tick() {}
    @Override public boolean hurt(DamageSource source, float amount) { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override public void push(double x, double y, double z) {}
    @Override public void push(Entity other) {}
    @Override public void move(MoverType type, Vec3 delta) {}
    @Override public void setDeltaMovement(Vec3 velocity) {}
    @Override public boolean canChangeDimensions() { return false; }
    @Override public void kill() { discard(); }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
