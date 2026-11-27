package com.deadlyhunter.bloodarsenalreawakened.item;

import com.deadlyhunter.bloodarsenalreawakened.BARMain;
import com.deadlyhunter.bloodarsenalreawakened.config.Config;
import com.deadlyhunter.bloodarsenalreawakened.config.SyncedConfig;
import com.deadlyhunter.bloodarsenalreawakened.world.SleeperCryptData;
import com.deadlyhunter.bloodarsenalreawakened.world.structure.SleeperCryptStructure;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import java.util.List;

public class StarEyeItem extends Item {
    public static final ResourceKey<StructureSet> CRYPT_SET = ResourceKey.create(Registries.STRUCTURE_SET, BARMain.id("sleeper_crypt"));
    public static final ResourceKey<Structure> CRYPT = ResourceKey.create(Registries.STRUCTURE, BARMain.id("sleeper_crypt"));
    private static final DustParticleOptions STAR = new DustParticleOptions(new Vector3f(1.0F, 0.9F, 0.6F), 1.0F);
    private static final int SEARCH_RINGS = 14;

    public StarEyeItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        ServerPlayer serverPlayer = (ServerPlayer) player;
        ServerLevel server = (ServerLevel) level;
        if (level.dimension() != Level.OVERWORLD) {
            say(player, "item.blood_arsenal_reawakened.star_eye.blind", ChatFormatting.DARK_GRAY);
            return InteractionResultHolder.fail(stack);
        }
        int cost = Config.STAR_EYE_LP.get();
        SoulNetwork network = NetworkHelper.getSoulNetwork(serverPlayer);
        if (cost > 0 && network.getCurrentEssence() < cost) {
            player.displayClientMessage(Component.translatable("rite." + BARMain.MOD_ID + ".reason.lp", cost)
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
            return InteractionResultHolder.fail(stack);
        }
        BlockPos found = locate(server, player.blockPosition());
        player.getCooldowns().addCooldown(this, 60);
        if (found == null) {
            say(player, "item.blood_arsenal_reawakened.star_eye.nothing", ChatFormatting.DARK_GRAY);
            return InteractionResultHolder.fail(stack);
        }
        if (cost > 0) network.syphon(SoulTicket.item(stack, cost));
        setTarget(stack, GlobalPos.of(level.dimension(), found));
        Vec3 from = player.getEyePosition();
        Vec3 dir = Vec3.atCenterOf(found).subtract(from).normalize();
        for (int i = 2; i < 40; i++) {
            Vec3 p = from.add(dir.scale(i * 0.5D));
            server.sendParticles(serverPlayer, STAR, true, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
        }
        server.sendParticles(ParticleTypes.END_ROD, from.x, from.y, from.z, 20, 0.3, 0.3, 0.3, 0.05);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 1.0F, 0.6F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.0F, 0.5F);
        int distance = (int) Math.sqrt(player.blockPosition().distSqr(found));
        String depth = found.getY() < player.getY() - 12 ? "below" : "level";
        player.displayClientMessage(Component.translatable("item." + BARMain.MOD_ID + ".star_eye.pulls." + depth, distance)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC), true);
        return InteractionResultHolder.consume(stack);
    }

    @Nullable
    public static BlockPos locate(ServerLevel level, BlockPos from) {
        StructureSet set = level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(CRYPT_SET);
        Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(CRYPT);
        if (set == null || structure == null || !(set.placement() instanceof RandomSpreadStructurePlacement placement)) return null;
        ChunkGeneratorStructureState state = level.getChunkSource().getGeneratorState();
        SleeperCryptData data = SleeperCryptData.get(level);
        long seed = state.getLevelSeed();
        int spacing = placement.spacing();
        int gx = Math.floorDiv(SectionPos.blockToSectionCoord(from.getX()), spacing);
        int gz = Math.floorDiv(SectionPos.blockToSectionCoord(from.getZ()), spacing);
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        int foundRing = -1;
        for (int ring = 0; ring <= SEARCH_RINGS; ring++) {
            if (foundRing >= 0 && ring > foundRing + 1) break;
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    ChunkPos chunk = placement.getPotentialStructureChunk(seed, (gx + dx) * spacing, (gz + dz) * spacing);
                    if (!placement.isStructureChunk(state, chunk.x, chunk.z)) continue;
                    if (data.isEmptied(chunk)) continue;
                    BlockPos pos = new BlockPos(chunk.getMiddleBlockX(), SleeperCryptStructure.FLOOR_Y, chunk.getMiddleBlockZ());
                    Holder<Biome> biome = level.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(
                            QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()),
                            level.getChunkSource().randomState().sampler());
                    if (!structure.biomes().contains(biome)) continue;
                    double distance = pos.distSqr(from);
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos;
                        if (foundRing < 0) foundRing = ring;
                    }
                }
            }
        }
        return best;
    }

    public static void setTarget(ItemStack stack, GlobalPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Dimension", pos.dimension().location().toString());
        tag.putInt("X", pos.pos().getX());
        tag.putInt("Y", pos.pos().getY());
        tag.putInt("Z", pos.pos().getZ());
        stack.getOrCreateTag().put("Target", tag);
    }

    @Nullable
    public static GlobalPos target(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains("Target")) return null;
        CompoundTag tag = root.getCompound("Target");
        ResourceLocation dimension = ResourceLocation.tryParse(tag.getString("Dimension"));
        if (dimension == null) return null;
        return GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dimension), new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z")));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return target(stack) != null;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".star_eye.desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".star_eye.use", SyncedConfig.get(Config.STAR_EYE_LP)).withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip." + BARMain.MOD_ID + ".star_eye.wake").withStyle(ChatFormatting.GOLD));
    }

    private static void say(Player player, String key, ChatFormatting color) {
        player.displayClientMessage(Component.translatable(key).withStyle(color, ChatFormatting.ITALIC), true);
    }
}
