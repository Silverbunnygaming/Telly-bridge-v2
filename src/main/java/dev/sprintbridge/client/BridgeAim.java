package dev.sprintbridge.client;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;

import java.util.Set;

/** Pitch-only targeting along the placement heading. The actual use still uses the vanilla crosshair. */
record BridgeAim(BlockPos ledge, Direction outward, Vec3 back) {
    // Three blocks of travel plus half of the last block, measured from the takeoff center.
    static final double CLASSIC_FRONT_EDGE = 3.5;
    private static final double[] SIDE_HEIGHTS = {0.55, 0.85, 0.25, 0.96};
    private static final double[] TOP_DEPTHS = {0.5, 0.15, 0.85, 0.03, 0.97};

    record Face(BlockPos anchor, Direction side) {
        BlockPos destination() { return anchor.offset(side); }

        boolean matches(BlockHitResult hit) {
            return hit != null && hit.getType() == HitResult.Type.BLOCK
                    && anchor.equals(hit.getBlockPos()) && hit.getSide() == side;
        }
    }

    Face flatFace(int index) { return new Face(ledge.offset(outward, index), outward); }

    // Two supports below a level row of three, rising one block over the jump.
    Face flatSpeedFace(int index) {
        BlockPos first = ledge.offset(outward);
        BlockPos second = first.offset(outward);
        return switch (index) {
            case 0 -> new Face(ledge, outward);
            case 1 -> new Face(first, Direction.UP);
            case 2 -> new Face(first, outward);
            case 3 -> new Face(second, Direction.UP);
            case 4 -> new Face(second.up(), outward);
            default -> throw new IllegalArgumentException("Flat speed placement index " + index);
        };
    }

    // Five blocks observed on a normal speed, relative to the takeoff ledge.
    Face speedFace(int index) {
        BlockPos first = ledge.offset(outward);
        return switch (index) {
            case 0 -> new Face(ledge, outward);
            case 1 -> new Face(first, Direction.UP);
            case 2 -> new Face(first.up(), outward);
            case 3 -> new Face(first.up().offset(outward), outward);
            case 4 -> new Face(first.up().offset(outward), Direction.UP);
            default -> throw new IllegalArgumentException("Speed placement index " + index);
        };
    }

    // Four connected supports, climbing once. All rise positions end on
    // the same block and each use attaches to the preceding confirmed block.
    Face recoveryFace(int index, int rise) {
        if (index < rise) return flatFace(index);
        if (index == rise) return new Face(ledge.offset(outward, rise), Direction.UP);
        return new Face(ledge.offset(outward, index - 1).up(), outward);
    }

    Face fourBlockExtension() {
        return new Face(speedFace(3).destination(), outward());
    }

    boolean wouldLeaveFooting(LocalPlayer player) {
        int ticks = FlatBridge.ticksToFloor(player, ledge().getY() + 2);
        if (ticks != 2 && ticks != 3) return false;
        Vec3 along = outward().getDoubleVector();
        double edge = player.getEntityPos().subtract(Vec3.ofCenter(ledge())).dotProduct(along) - CLASSIC_FRONT_EDGE;
        double speed = player.getVelocity().dotProduct(along);
        for (int t = 1; t < ticks; t++) {
            speed += .0196;
            edge += speed;
            speed *= .91;
        }
        return edge > player.getWidth() * .5 - .007;
    }

    boolean needsCenterBlock(Set<BlockPos> placed) {
        if (placed.size() != 4) return false;
        for (int i = 0; i < 4; i++) {
            if (!placed.contains(speedFace(i).destination())) return false;
        }
        return true;
    }

    float pitch(ClientLevel world, LocalPlayer player, Face target, Vec3 heading, double preferred) {
        return pitch(world, player, target, heading, preferred, Float.NaN);
    }

    float pitch(ClientLevel world, LocalPlayer player, Face target, Vec3 heading, double preferred, float currentPitch) {
        return pitch(world, player, player.getEyePos(), target, heading, preferred, currentPitch);
    }

    float pitch(ClientLevel world, LocalPlayer player, Vec3 eye, Face target, Vec3 heading, double preferred, float currentPitch) {
        float closest = Float.NaN;
        Vec3 outer = Vec3.ofCenter(target.anchor()).add(outward.getDoubleVector().multiply(0.5));
        double reach = player.getBlockInteractionRange();
        boolean top = target.side() == Direction.UP;
        double[] fractions = top ? TOP_DEPTHS : SIDE_HEIGHTS;
        for (int index = -1; index < fractions.length; index++) {
            double fraction = index < 0 ? preferred : fractions[index];
            Vec3 point = top ? outer.subtract(outward.getDoubleVector().multiply(fraction)) : outer;
            double run = outward.getAxis() == Direction.Axis.X ? (point.x - eye.x) / heading.x : (point.z - eye.z) / heading.z;
            if (!(run > 0 && run < reach)) continue;
            double rise = target.anchor().getY() + (top ? 1 : fraction) - eye.y;
            Vec3 ray = heading.multiply(run).add(0, rise, 0);
            if (ray.lengthSquared() > reach * reach) continue;
            BlockHitResult hit = world.raycast(new ClipContext(eye, eye.add(ray.normalize().multiply(reach)),
                    ClipContext.ShapeType.OUTLINE, ClipContext.FluidHandling.NONE, player));
            if (target.matches(hit)) {
                float pitch = (float) Math.toDegrees(Math.atan2(-rise, run));
                if (!Float.isFinite(currentPitch)) return pitch;
                if (!Float.isFinite(closest) || Math.abs(pitch-currentPitch) < Math.abs(closest-currentPitch)) closest = pitch;
            }
        }
        return closest;
    }
}
