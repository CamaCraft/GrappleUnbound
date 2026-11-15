package net.camacraft.grappleunbound.server;

import net.camacraft.camafy.compat.gravity.Gravity;
import net.camacraft.grappleunbound.GrappleMod;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Whether the server takes a player's own word for where a grapple, a launch or a wall run has moved it
 * ({@code PlayerMovementMessage}). The client simulates those and tells the server the result, which the server set
 * with no question asked (1.0.3 asks): any client could send the message with nothing of this mod in its hands and
 * fly, cross walls and cover sixteen blocks with every packet. A move is taken only
 * <ul>
 * <li>from a player the server has a hook out for, or who carries something of this mod (an item in a hand, armour of
 * the mod or with one of its enchantments), or did within the last ten seconds (a swing lasts past a hotbar scroll);</li>
 * <li>within {@link #BLOCKS_PER_TICK} blocks a server tick, all its messages together;</li>
 * <li>and, where the player's gravity is the plain world's, to a place its box fits that it reached without its middle
 * crossing a block (under a turned gravity its box is no measure of where it fits).</li>
 * </ul>
 * A move that is not taken is dropped. The vanilla move packet the client sends beside it is judged by the game as any
 * other, so a wrongly dropped one costs a correction, not the swing.
 */
public final class MovementGate {
    /** Blocks one player's grapple moves may add up to in one server tick. */
    public static final double BLOCKS_PER_TICK = 16.0;
    /** Ticks after the last sign of the mod's gear that its moves are still taken. */
    private static final int GEAR_GRACE_TICKS = 200;

    private static final class Seen {
        long gearTick = Long.MIN_VALUE;
        long tick = Long.MIN_VALUE;
        double moved;
    }

    private static final Map<ServerPlayer, Seen> SEEN = Collections.synchronizedMap(new WeakHashMap<>());

    private MovementGate() {}

    /** Whether this move, to (x, y, z), is taken now; counts it against the tick's reach when it is. */
    public static boolean admit(ServerPlayer player, double x, double y, double z) {
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        Seen seen = SEEN.computeIfAbsent(player, p -> new Seen());
        if (ServerControllerManager.attached.contains(player.getId()) || carriesGear(player)) seen.gearTick = now;
        if (seen.gearTick == Long.MIN_VALUE || now - seen.gearTick > GEAR_GRACE_TICKS) return false;

        Vec3 from = player.position();
        Vec3 delta = new Vec3(x - from.x, y - from.y, z - from.z);
        double length = delta.length();
        if (seen.tick != now) {
            seen.tick = now;
            seen.moved = 0.0;
        }
        if (seen.moved + length > BLOCKS_PER_TICK) return false;

        if (length > 1.0e-6 && Gravity.isNormal(player) && !player.noPhysics && !player.isSpectator()) {
            AABB was = player.getBoundingBox();
            if (entersBlocks(level, player, was, was.move(delta)) || crossesBlocks(level, player, was.getCenter(), delta)) return false;
        }
        seen.moved += length;
        return true;
    }

    /** Something of this mod in a hand or worn, or one of its enchantments on what is worn. */
    private static boolean carriesGear(ServerPlayer player) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) continue;
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (id != null && GrappleMod.MODID.equals(id.getNamespace())) return true;
            if (slot.isArmor() && stack.isEnchanted()) {
                for (Enchantment enchantment : EnchantmentHelper.getEnchantments(stack).keySet()) {
                    ResourceLocation key = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
                    if (key != null && GrappleMod.MODID.equals(key.getNamespace())) return true;
                }
            }
        }
        return false;
    }

    /** The game's own test for a moved player: the box at the new place meets a block it did not meet where it was. */
    private static boolean entersBlocks(ServerLevel level, ServerPlayer player, AABB was, AABB moved) {
        VoxelShape old = Shapes.create(was.deflate(1.0e-5));
        for (VoxelShape shape : level.getBlockCollisions(player, moved.deflate(1.0e-5))) {
            if (!Shapes.joinIsNotEmpty(shape, old, BooleanOp.AND)) return true;
        }
        return false;
    }

    /** Whether the straight way of the player's middle to its new place runs through a block of the world. */
    private static boolean crossesBlocks(ServerLevel level, ServerPlayer player, Vec3 centre, Vec3 delta) {
        Vec3 to = centre.add(delta);
        CollisionContext context = CollisionContext.of(player);
        ClipContext clip = new ClipContext(centre, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player);
        Boolean hit = BlockGetter.traverseBlocks(centre, to, clip, (c, pos) -> blocks(level, pos, centre, to, context), c -> Boolean.FALSE);
        return Boolean.TRUE.equals(hit);
    }

    private static Boolean blocks(ServerLevel level, BlockPos pos, Vec3 from, Vec3 to, CollisionContext context) {
        if (!level.isLoaded(pos)) return null;
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) return null;
        VoxelShape shape = state.getCollisionShape(level, pos, context);
        if (shape.isEmpty()) return null;
        BlockHitResult result = shape.clip(from, to, pos);
        return result == null ? null : Boolean.TRUE;
    }
}
