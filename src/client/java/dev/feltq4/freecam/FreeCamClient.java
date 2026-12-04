package dev.feltq4.freecam;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class FreeCamClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            ResourceLocation.fromNamespaceAndPath("freecam", "controls"));
    private static KeyMapping toggleKey;
    private static KeyMapping settingsKey;
    private static ArmorStand camera;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.freecam.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_U, CATEGORY));
        settingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.freecam.settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) toggleFreeCam(client);
            while (settingsKey.consumeClick()) {
                if (client.player != null) client.setScreen(new FreeCamSettingsScreen());
            }
            if (camera != null) tickCamera(client);
        });
    }

    private static void toggleFreeCam(Minecraft client) {
        if (client.player == null || client.level == null) return;
        if (camera != null) {
            client.setCameraEntity(client.player);
            camera.discard();
            camera = null;
            return;
        }

        Entity created = EntityType.ARMOR_STAND.create(client.level, EntitySpawnReason.LOAD);
        if (!(created instanceof ArmorStand stand)) return;
        camera = stand;
        camera.setPos(client.player.position());
        camera.setYRot(client.player.getYRot());
        camera.setXRot(client.player.getXRot());
        camera.setNoGravity(true);
        camera.noPhysics = true;
        camera.setInvisible(true);
        client.level.addEntity(camera);
        client.setCameraEntity(camera);
    }

    private static void tickCamera(Minecraft client) {
        if (client.player == null || client.level == null || camera == null) return;
        Vec3 movement = Vec3.ZERO;
        Vec3 forward = camera.getLookAngle();
        Vec3 right = camera.getRightVector();
        Vec3 up = new Vec3(0.0, 1.0, 0.0);

        if (client.options.keyUp.isDown()) movement = movement.add(forward);
        if (client.options.keyDown.isDown()) movement = movement.subtract(forward);
        if (client.options.keyRight.isDown()) movement = movement.add(right);
        if (client.options.keyLeft.isDown()) movement = movement.subtract(right);
        if (client.options.keyJump.isDown()) movement = movement.add(up);
        if (client.options.keyShift.isDown()) movement = movement.subtract(up);

        if (movement.lengthSqr() > 1.0) movement = movement.normalize();
        double speed = FreeCamSettings.speed;
        if (FreeCamSettings.mode == FreeCamSettings.FlightMode.SUPPORTIVE_BLOCKY) {
            // Direct positional movement means no residual velocity or ice-like sliding.
            camera.setPos(camera.position().add(movement.scale(speed)));
        } else {
            // Creative-style flight keeps a little acceleration and momentum.
            Vec3 target = movement.scale(speed);
            Vec3 current = camera.getDeltaMovement();
            Vec3 next = current.lerp(target, 0.35);
            camera.setDeltaMovement(next);
            camera.setPos(camera.position().add(next));
        }
        camera.setDeltaMovement(Vec3.ZERO);
    }
}
