package io.github.artynova.mediaworks.client.projection.camera;

import net.minecraft.client.Minecraft;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Client-only camera. Its tick never runs LocalPlayer's vanilla packet sending. */
public class AstralCameraEntity extends LocalPlayer {
    public AstralCameraEntity(Minecraft client, ClientLevel level) {
        super(client, level, client.getConnection(), new StatsCounter(), new ClientRecipeBook(), false, false);
        getAbilities().flying = true;
        getAbilities().mayfly = true;
        noPhysics = true;
        setInvisible(true);
    }

    @Override public void tick() {
        xo = xOld = getX();
        yo = yOld = getY();
        zo = zOld = getZ();
        yRotO = getYRot();
        xRotO = getXRot();
        input.tick(false, 1f);
        double speed = Minecraft.getInstance().options.keySprint.isDown() ? 1.2 : 0.36;
        Vec3 movement = new Vec3(input.leftImpulse, 0, input.forwardImpulse);
        if (movement.lengthSqr() > 1) movement = movement.normalize();
        movement = movement.yRot((float) Math.toRadians(-getYRot())).scale(speed);
        double vertical = (input.jumping ? speed : 0) - (input.shiftKeyDown ? speed : 0);
        setPos(getX() + movement.x, getY() + vertical, getZ() + movement.z);
        setDeltaMovement(Vec3.ZERO);
        tickCount++;
    }
    @Override public boolean isInvisibleTo(Player player) { return player != Minecraft.getInstance().player; }
    @Override public boolean isSpectator() { return true; }
    @Override public boolean isCreative() { return false; }
}
