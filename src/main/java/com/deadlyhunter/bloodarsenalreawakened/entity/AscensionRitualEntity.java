package com.deadlyhunter.bloodarsenalreawakened.entity;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.gear.BloodTranscendenceArmorItem;
import com.deadlyhunter.bloodarsenalreawakened.registry.ModItems;
import com.deadlyhunter.bloodarsenalreawakened.world.GateLayout;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class AscensionRitualEntity extends Entity {
    public static final double ARENA_RADIUS = 6.0D;
    public static final int STRIKE_WARNING = 25;
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.82F, 0.3F), 1.0F);
    private static final DustParticleOptions DIM = new DustParticleOptions(new Vector3f(0.6F, 0.55F, 0.45F), 0.8F);

    public static final int ALIGNING = 0;
    public static final int READY = 1;
    public static final int TRIAL = 2;

    private static final EntityDataAccessor<Integer> STATE =
            SynchedEntityData.defineId(AscensionRitualEntity.class, EntityDataSerializers.INT);

    private static final class Strike {
        final Vec3 pos;
        int ticks = STRIKE_WARNING;

        Strike(Vec3 pos) {
            this.pos = pos;
        }
    }

    private UUID ownerUUID;
    private BlockPos center;
    private int trialTicks;
    private final List<Strike> strikes = new ArrayList<>();
    private final ServerBossEvent bar = new ServerBossEvent(
            Component.translatable("ritual." + BARMain.MOD_ID + ".sky_ladder").withStyle(ChatFormatting.GOLD),
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);

    public AscensionRitualEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void setOwner(UUID uuid) { this.ownerUUID = uuid; }
    public UUID getOwnerUUID() { return ownerUUID; }

    public void setCenter(BlockPos center) {
        this.center = center.immutable();
        this.setPos(center.getX() + 0.5D, center.getY(), center.getZ() + 0.5D);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(STATE, ALIGNING);
    }

    public int getState() { return this.entityData.get(STATE); }

    private void setState(int state) { this.entityData.set(STATE, state); }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (center == null) center = this.blockPosition();

        if (!GateLayout.prismsPlaced(level, center)) {
            collapse(level, "ladder_prisms");
            return;
        }

        boolean lit = sunlit(level);
        boolean aligned = GateLayout.prismsAligned(level, center);
        if (this.tickCount % 4 == 0) drawBeams(level);

        switch (getState()) {
            case ALIGNING -> {
                if (lit && aligned) {
                    setState(READY);
                    level.playSound(null, center, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 2.0F, 1.4F);
                    level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.0D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                hint(level, !lit ? "ladder_need_sun" : "ladder_align", alignedCount(level));
            }
            case READY -> {
                if (!lit || !aligned) {
                    setState(ALIGNING);
                    level.playSound(null, center, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.5F, 1.2F);
                    return;
                }
                column(level);
                hint(level, "ladder_ready", 0);
                Player owner = owner(level);
                if (owner != null && inColumn(owner)) beginTrial(level, owner);
            }
            default -> tickTrial(level, lit && aligned);
        }
    }

    private Player owner(ServerLevel level) {
        return ownerUUID == null ? null : level.getPlayerByUUID(ownerUUID);
    }

    private boolean sunlit(ServerLevel level) {
        for (int i = 0; i < 4; i++) {
            if (!GateLayout.prismLit(level, center, i)) return false;
        }
        return true;
    }

    private int alignedCount(ServerLevel level) {
        int n = 0;
        for (int i = 0; i < 4; i++) if (GateLayout.prismAligned(level, center, i)) n++;
        return n;
    }

    private boolean inColumn(Player p) {
        double dx = p.getX() - getX();
        double dz = p.getZ() - getZ();
        return dx * dx + dz * dz < 1.2D && p.getY() >= center.getY() - 0.5D && p.getY() < center.getY() + 3.0D;
    }

    private void hint(ServerLevel level, String key, int aligned) {
        if (this.tickCount % 40 != 0) return;
        Player owner = owner(level);
        if (owner == null || owner.distanceToSqr(this) > 24 * 24) return;
        owner.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + "." + key, aligned)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
    }

    private void drawBeams(ServerLevel level) {
        List<BlockPos> prisms = GateLayout.prisms(center);
        Vec3 core = new Vec3(getX(), getY() + 0.6D, getZ());
        for (int i = 0; i < 4; i++) {
            BlockPos prism = prisms.get(i);
            Vec3 lens = Vec3.atCenterOf(prism);
            if (!GateLayout.prismLit(level, center, i)) {
                level.sendParticles(ParticleTypes.SMOKE, lens.x, lens.y + 0.4D, lens.z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
                continue;
            }
            for (int s = 1; s <= 6; s += 2) {
                level.sendParticles(GOLD, lens.x, lens.y + s * 1.5D, lens.z, 1, 0.05D, 0.3D, 0.05D, 0.0D);
            }
            Direction facing = level.getBlockState(prism).getValue(HorizontalDirectionalBlock.FACING);
            boolean aligned = facing == GateLayout.prismFacing(i);
            Vec3 end = aligned ? core : lens.add(facing.getStepX() * 3.5D, 0.0D, facing.getStepZ() * 3.5D);
            ParticleOptions particle = aligned ? GOLD : DIM;
            for (int s = 0; s <= 8; s++) {
                Vec3 p = lens.add(end.subtract(lens).scale(s / 8.0D));
                level.sendParticles(particle, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            if (aligned) level.sendParticles(ParticleTypes.END_ROD, lens.x, lens.y + 0.3D, lens.z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
        }
    }

    private void column(ServerLevel level) {
        if (this.tickCount % 2 != 0) return;
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + this.random.nextDouble() * 6.0D, getZ(), 3, 0.25D, 0.6D, 0.25D, 0.02D);
    }

    private void beginTrial(ServerLevel level, Player owner) {
        int cost = Config.SKY_LADDER_LP.get();
        if (cost > 0 && NetworkHelper.getSoulNetwork(owner).getCurrentEssence() < cost) {
            if (this.tickCount % 40 == 0) {
                owner.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".gate_needs_lp", cost)
                        .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC), true);
            }
            return;
        }
        setState(TRIAL);
        trialTicks = 0;
        strikes.clear();
        level.playSound(null, center, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 2.0F, 0.6F);
        if (owner instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetTitlesAnimationPacket(8, 40, 12));
            sp.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.translatable("ritual." + BARMain.MOD_ID + ".trial.subtitle").withStyle(ChatFormatting.WHITE, ChatFormatting.ITALIC)));
            sp.connection.send(new ClientboundSetTitleTextPacket(
                    Component.translatable("ritual." + BARMain.MOD_ID + ".trial.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
        }
    }

    private void tickTrial(ServerLevel level, boolean conditions) {
        Player owner = owner(level);
        column(level);
        if (owner == null || !owner.isAlive()) {
            fail(level, owner, "trial_fallen");
            return;
        }
        double dx = owner.getX() - getX();
        double dz = owner.getZ() - getZ();
        if (dx * dx + dz * dz > ARENA_RADIUS * ARENA_RADIUS || Math.abs(owner.getY() - center.getY()) > 4.0D) {
            fail(level, owner, "trial_fled");
            return;
        }
        if (!conditions) {
            fail(level, owner, "trial_sun");
            return;
        }

        trialTicks++;
        int total = Config.SKY_LADDER_TRIAL_TICKS.get();
        bar.setProgress(Math.min(1.0F, trialTicks / (float) total));
        if (owner instanceof ServerPlayer sp) bar.addPlayer(sp);

        if (this.tickCount % 3 == 0) {
            for (int i = 0; i < 24; i++) {
                double a = i * Math.PI * 2.0D / 24.0D;
                if (this.random.nextInt(3) == 0) {
                    level.sendParticles(ParticleTypes.END_ROD, getX() + Math.cos(a) * ARENA_RADIUS, center.getY() + 0.2D,
                            getZ() + Math.sin(a) * ARENA_RADIUS, 1, 0.0D, 0.2D, 0.0D, 0.0D);
                }
            }
        }

        int interval = trialTicks > total * 2 / 3 ? 22 : 30;
        if (trialTicks % interval == 0) strikes.add(new Strike(owner.position()));
        if (trialTicks % 45 == 0) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            double r = this.random.nextDouble() * (ARENA_RADIUS - 1.0D);
            strikes.add(new Strike(new Vec3(getX() + Math.cos(a) * r, center.getY(), getZ() + Math.sin(a) * r)));
        }
        if (trialTicks % 40 == 0) owner.hurt(level.damageSources().magic(), 1.0F);
        tickStrikes(level);

        if (trialTicks < total) return;
        int cost = Config.SKY_LADDER_LP.get();
        if (cost > 0) {
            SoulNetwork network = NetworkHelper.getSoulNetwork(owner);
            if (network.getCurrentEssence() < cost) {
                fail(level, owner, "trial_dry");
                return;
            }
            network.syphon(SoulTicket.item(new ItemStack(ModItems.ASCENDANT_CORE.get()), cost));
        }
        complete(level);
    }

    private void tickStrikes(ServerLevel level) {
        Iterator<Strike> it = strikes.iterator();
        while (it.hasNext()) {
            Strike s = it.next();
            s.ticks--;
            if (s.ticks > 0) {
                if (s.ticks % 3 == 0) {
                    for (int i = 0; i < 16; i++) {
                        double a = i * Math.PI * 2.0D / 16.0D;
                        level.sendParticles(ParticleTypes.END_ROD, s.pos.x + Math.cos(a) * 1.6D, s.pos.y + 0.1D, s.pos.z + Math.sin(a) * 1.6D,
                                1, 0.0D, 0.0D, 0.0D, 0.0D);
                    }
                }
                continue;
            }
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                bolt.moveTo(s.pos);
                bolt.setVisualOnly(true);
                level.addFreshEntity(bolt);
            }
            float base = Config.SKY_LADDER_SMITE_DAMAGE.get().floatValue();
            for (Player p : level.getEntitiesOfClass(Player.class, new AABB(s.pos, s.pos).inflate(1.8D, 2.5D, 1.8D))) {
                if (p.isCreative() || p.isSpectator()) continue;
                int pieces = BloodTranscendenceArmorItem.countEquipped(p);
                p.hurt(level.damageSources().magic(), base * (1.0F + 0.5F * pieces));
            }
            it.remove();
        }
    }

    private void fail(ServerLevel level, Player owner, String reason) {
        setState(ALIGNING);
        strikes.clear();
        trialTicks = 0;
        bar.removeAllPlayers();
        level.playSound(null, center, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2.0F, 0.6F);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.0D, getZ(), 30, 0.5D, 1.0D, 0.5D, 0.02D);
        if (owner != null) {
            owner.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + "." + reason)
                    .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC), true);
        }
    }

    private void complete(ServerLevel level) {
        strikes.clear();
        bar.removeAllPlayers();
        level.playSound(null, center, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.5F, 1.0F);
        level.playSound(null, center, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 2.0F, 1.6F);
        level.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1.0D, getZ(), 3, 0.5D, 0.5D, 0.5D, 0.0D);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 2.0D, getZ(), 200, 1.5D, 3.0D, 1.5D, 0.1D);
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(this) < 40 * 40) {
                p.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".ladder_complete")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
            }
        }
        level.addFreshEntity(DimensionGateEntity.create(level, center, true, ownerUUID));
        this.discard();
    }

    private void collapse(ServerLevel level, String problem) {
        ItemEntity drop = new ItemEntity(level, getX(), getY() + 0.5D, getZ(), new ItemStack(ModItems.ASCENDANT_CORE.get()));
        level.addFreshEntity(drop);
        level.playSound(null, center, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
        Player owner = owner(level);
        if (owner != null) {
            owner.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".ladder_broken",
                    Component.translatable("ritual." + BARMain.MOD_ID + ".problem." + problem)).withStyle(ChatFormatting.RED, ChatFormatting.ITALIC), true);
        }
        bar.removeAllPlayers();
        this.discard();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.level().isClientSide) return InteractionResult.SUCCESS;
        if (!(this.level() instanceof ServerLevel level)) return InteractionResult.PASS;
        boolean owner = ownerUUID == null || player.getUUID().equals(ownerUUID);
        if (player.isShiftKeyDown() && owner && getState() != TRIAL) {
            collapse(level, "cancelled");
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void remove(RemovalReason reason) {
        bar.removeAllPlayers();
        super.remove(reason);
    }

    @Override public boolean isPickable() { return true; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean hurt(DamageSource source, float amount) { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double distance) { return distance < 256.0D * 256.0D; }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) this.ownerUUID = tag.getUUID("Owner");
        if (tag.contains("Center")) this.center = NbtUtils.readBlockPos(tag.getCompound("Center"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (ownerUUID != null) tag.putUUID("Owner", ownerUUID);
        if (center != null) tag.put("Center", NbtUtils.writeBlockPos(center));
    }
}
