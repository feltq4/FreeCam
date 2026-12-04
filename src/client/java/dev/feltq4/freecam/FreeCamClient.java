package dev.feltq4.freecam;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.ClientInput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class FreeCamClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("freecam", "controls"));
    private static KeyMapping toggleKey;
    private static KeyMapping settingsKey;
    private static FreeCamera camera;
    private static ClientInput savedPlayerInput;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.freecam.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, CATEGORY));
        settingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.freecam.settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) toggleFreeCam(client);
            while (settingsKey.consumeClick()) {
                if (client.player != null) client.gui.setScreen(new FreeCamSettingsScreen());
            }
            if (camera != null) moveCamera(client);
        });
    }

    private static void toggleFreeCam(Minecraft client) {
        if (client.player == null || client.level == null) return;
        if (camera != null) {
            client.setCameraEntity(client.player);
            camera.despawn();
            camera = null;
            client.player.input = savedPlayerInput;
            savedPlayerInput = null;
            return;
        }

        savedPlayerInput = client.player.input;
        ClientInput frozenInput = new ClientInput();
        frozenInput.keyPresses = new Input(false, false, false, false, false,
                savedPlayerInput.keyPresses.shift(), false);
        client.player.input = frozenInput;

        camera = new FreeCamera((ClientLevel) client.level);
        camera.snapTo(client.player.getX(), client.player.getY(), client.player.getZ(),
                client.player.getYRot(), client.player.getXRot());
        camera.spawn();
        client.setCameraEntity(camera);
    }

    private static void moveCamera(Minecraft client) {
        if (camera == null || client.player == null) return;

        Vec3 forward = camera.getLookAngle();
        double yaw = Math.toRadians(camera.getYRot());
        Vec3 right = new Vec3(-Math.cos(yaw), 0.0, -Math.sin(yaw));
        Vec3 up = new Vec3(0.0, 1.0, 0.0);
        Vec3 movement = Vec3.ZERO;

        if (client.options.keyUp.isDown()) movement = movement.add(forward);
        if (client.options.keyDown.isDown()) movement = movement.subtract(forward);
        if (client.options.keyRight.isDown()) movement = movement.add(right);
        if (client.options.keyLeft.isDown()) movement = movement.subtract(right);
        if (client.options.keyJump.isDown()) movement = movement.add(up);
        if (client.options.keyShift.isDown()) movement = movement.subtract(up);

        if (movement.lengthSqr() > 1.0) movement = movement.normalize();
        double speed = FreeCamSettings.speed;

        if (FreeCamSettings.mode == FreeCamSettings.FlightMode.SUPPORTIVE_BLOCKY) {
            camera.setDeltaMovement(Vec3.ZERO);
            camera.setPos(camera.position().add(movement.scale(speed)));
        } else {
            Vec3 targetVelocity = movement.scale(speed);
            Vec3 velocity = camera.getDeltaMovement().lerp(targetVelocity, 0.35);
            camera.setDeltaMovement(velocity);
            camera.setPos(camera.position().add(velocity));
        }
        camera.setDeltaMovement(Vec3.ZERO);
    }

    private static final class FreeCamera extends net.minecraft.client.player.AbstractClientPlayer {
        private final ClientLevel clientLevel;

        private FreeCamera(ClientLevel level) {
            super(level, new GameProfile(java.util.UUID.randomUUID(), "FreeCam"));
            this.clientLevel = level;
            this.setId(-420);
            this.setNoGravity(true);
            this.noPhysics = true;
        }

        private void spawn() {
            clientLevel.addEntity(this);
        }

        private void despawn() {
            clientLevel.removeEntity(getId(), RemovalReason.DISCARDED);
        }
    }
}
