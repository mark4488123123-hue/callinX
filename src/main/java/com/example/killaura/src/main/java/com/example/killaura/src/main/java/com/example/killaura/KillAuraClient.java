package com.example.killaura;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;

public class KillAuraClient implements ClientModInitializer {
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("killaura_only", "main"));

    private static KeyBinding guiKey;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.killaura_only.gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                CATEGORY
        ));

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.killaura_only.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }

        while (guiKey.wasPressed()) {
            if (client.currentScreen instanceof AuraGuiScreen) {
                client.setScreen(null);
            } else if (client.currentScreen == null) {
                client.setScreen(new AuraGuiScreen());
            }
        }

        while (toggleKey.wasPressed()) {
            AuraConfig.enabled = !AuraConfig.enabled;
            client.player.sendMessage(
                    Text.literal("KillAura: " + (AuraConfig.enabled ? "ВКЛ" : "ВЫКЛ")),
                    true
            );
        }

        if (!AuraConfig.enabled || !client.player.isAlive() || client.currentScreen != null) {
            return;
        }

        if (client.player.getAttackCooldownProgress(0.0F) < 1.0F) {
            return;
        }

        Box box = client.player.getBoundingBox().expand(AuraConfig.range);
        LivingEntity target = client.world.getEntitiesByClass(LivingEntity.class, box, e -> isValidTarget(client, e))
                .stream()
                .min(Comparator.comparingDouble(e -> e.squaredDistanceTo(client.player)))
                .orElse(null);

        if (target != null) {
            client.interactionManager.attackEntity(client.player, target);
            if (AuraConfig.swingHand) {
                client.player.swingHand(Hand.MAIN_HAND);
            }
        }
    }

    private boolean isValidTarget(MinecraftClient client, Entity entity) {
        if (entity == client.player || !entity.isAlive() || entity.isSpectator()) {
            return false;
        }
        if (entity instanceof ArmorStandEntity) {
            return false;
        }
        if (AuraConfig.onlyHostile && !(entity instanceof HostileEntity)) {
            return false;
        }
        return client.player.distanceTo(entity) <= AuraConfig.range;
    }
}
