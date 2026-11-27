package com.deadlyhunter.bloodarsenalreawakened.item.sigil;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;

import java.util.ArrayList;
import java.util.List;

public class LightningSigilItem extends SigilBaseItem.InstantUse {
    private static final double RANGE = 48.0D;
    private static final int TICKS_PER_LEVEL = 15;
    private static final int USE_DURATION = 72000;

    public LightningSigilItem(Item.Properties props) {
        super(props.stacksTo(1));
    }

    private static int maxLevel() {
        return Config.LIGHTNING_MAX_LEVEL.get();
    }

    public int getLpCost(int level) {
        return Config.LIGHTNING_BASE.get() * (level * level);
    }

    private static int levelFor(int ticks) {
        return Math.max(1, Math.min(maxLevel(), 1 + ticks / TICKS_PER_LEVEL));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remaining) {
        if (!(level instanceof ServerLevel server)) return;
        int ticks = USE_DURATION - remaining;
        int charge = levelFor(ticks);
        if (ticks % 2 == 0) {
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, living.getX(), living.getY() + 1.0D, living.getZ(),
                    2 + charge * 2, 0.4, 0.6, 0.4, 0.05 + charge * 0.03);
        }
        if (ticks > 0 && ticks % TICKS_PER_LEVEL == 0 && charge <= maxLevel() && ticks / TICKS_PER_LEVEL < maxLevel()) {
            level.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 1.2F, 0.8F + charge * 0.15F);
            if (living instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".lightning_level", charge)
                        .withStyle(ChatFormatting.AQUA), true);
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int remaining) {
        if (!(level instanceof ServerLevel server) || !(living instanceof ServerPlayer player)) return;
        int charge = levelFor(USE_DURATION - remaining);
        LivingEntity first = lookTarget(player);
        if (first == null) {
            fizzle(server, player);
            player.getCooldowns().addCooldown(this, 10);
            return;
        }
        int cost = getLpCost(charge);
        SoulNetwork network = network(stack, player);
        if (network.getCurrentEssence() < cost) {
            player.displayClientMessage(Component.translatable("message." + BARMain.MOD_ID + ".not_enough_lp", cost)
                    .withStyle(ChatFormatting.RED), true);
            return;
        }
        network.syphon(SoulTicket.item(stack, cost));
        chain(server, player, first, charge);
        player.getCooldowns().addCooldown(this, 10 + charge * 5);
    }

    private static void fizzle(ServerLevel level, ServerPlayer player) {
        Vec3 at = player.getEyePosition().add(player.getLookAngle().scale(1.5D));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 12, 0.2, 0.2, 0.2, 0.1);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5F, 1.8F);
    }

    private static void chain(ServerLevel level, ServerPlayer player, LivingEntity first, int jumps) {
        float damage = Config.LIGHTNING_CHAIN_DAMAGE.get().floatValue();
        double range = Config.LIGHTNING_CHAIN_RANGE.get();
        List<LivingEntity> hit = new ArrayList<>();
        LivingEntity current = first;
        Vec3 from = player.getEyePosition();
        for (int i = 0; i <= jumps && current != null; i++) {
            Vec3 to = current.position().add(0.0D, current.getBbHeight() * 0.5D, 0.0D);
            arc(level, from, to);
            if (i == 0) strikeVisual(level, current.position());
            current.invulnerableTime = 0;
            current.hurt(player.damageSources().playerAttack(player), damage + (i == 0 ? jumps : 0));
            current.setSecondsOnFire(2);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, 15, 0.3, 0.4, 0.3, 0.2);
            level.playSound(null, to.x, to.y, to.z, SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 0.6F, 1.4F + i * 0.1F);
            hit.add(current);
            from = to;
            final LivingEntity origin = current;
            current = level.getEntitiesOfClass(LivingEntity.class, origin.getBoundingBox().inflate(range),
                            e -> e.isAlive() && !hit.contains(e) && isFoe(player, e) && origin.hasLineOfSight(e))
                    .stream().min((a, b) -> Double.compare(a.distanceToSqr(origin), b.distanceToSqr(origin))).orElse(null);
        }
    }

    private static boolean isFoe(Player player, LivingEntity entity) {
        if (entity instanceof Player || entity instanceof ArmorStand) return false;
        if (entity instanceof TamableAnimal pet && pet.isOwnedBy(player)) return false;
        if (entity instanceof Enemy || entity.getType().getCategory() == MobCategory.MONSTER) return true;
        return entity instanceof Mob mob && mob.getTarget() == player;
    }

    private static void arc(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 dir = to.subtract(from);
        int steps = (int) Math.max(4, dir.length() * 3);
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.add(dir.scale(i / (double) steps)).add((level.random.nextDouble() - 0.5D) * 0.3D,
                    (level.random.nextDouble() - 0.5D) * 0.3D, (level.random.nextDouble() - 0.5D) * 0.3D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
    }

    private static void strikeVisual(ServerLevel level, Vec3 at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(at.x, at.y, at.z);
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }

    @Nullable
    private static LivingEntity lookTarget(Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = player.level().clip(new ClipContext(start, start.add(player.getLookAngle().scale(RANGE)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
        AABB box = new AABB(start, end).inflate(1.0D);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, start, end, box,
                e -> e instanceof LivingEntity living && living.isAlive() && e.isPickable() && isFoe(player, living));
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".lightning_charge", maxLevel())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".lp_cost", getLpCost(1) + " - " + getLpCost(maxLevel()))
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
