package com.example.feetsniff;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FeetSniffMod implements ModInitializer {
    public static final String MOD_ID = "feetsniff";
    public static final StatusEffect CHUD_EFFECT = new ChudEffect();
    public static final Map<UUID, Boolean> BOOSTED_PLAYERS = new HashMap<>();

    @Override
    public void onInitialize() {
        ModItems.registerModItems();
        Registry.register(Registries.STATUS_EFFECT, new Identifier(MOD_ID, "chud"), CHUD_EFFECT);

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient || !(entity instanceof VillagerEntity villager)) {
                return ActionResult.PASS;
            }

            ItemStack held = player.getStackInHand(hand);

            if (held.isOf(Items.SHEARS)) {
                villager.dropStack(new ItemStack(ModItems.VILLAGER_NOSE));
                world.playSound(null, villager.getBlockPos(), SoundEvents.ENTITY_SHEEP_SHEAR, SoundCategory.PLAYERS, 1.0f, 1.0f);
                held.damage(1, player, p -> p.sendToolBreakStatus(hand));
                player.sendMessage(Text.literal("Odciąłeś wieśniakowi nos!"), true);
                return ActionResult.SUCCESS;
            }

            ItemStack helmet = player.getEquippedStack(EquipmentSlot.HEAD);
            if (helmet.isOf(ModItems.ULTRA_SNIFFER)) {
                double chance = BOOSTED_PLAYERS.getOrDefault(player.getUuid(), false) ? 0.50 : 0.05;
                world.playSound(null, villager.getBlockPos(), SoundEvents.ENTITY_SNIFFER_SNIFFING, SoundCategory.PLAYERS, 1.0f, 1.0f);

                if (world.random.nextDouble() < chance) {
                    ItemStack mendingBook = EnchantedBookItem.forEnchantment(
                        new EnchantmentLevelEntry(Enchantments.MENDING, 1)
                    );
                    player.giveItemStack(mendingBook);
                    player.sendMessage(Text.literal("§aUdało się! Dostałeś książkę z Naprawą (Mending)!"), true);
                } else {
                    player.addStatusEffect(new StatusEffectInstance(CHUD_EFFECT, 20 * 60 * 5, 0));
                    player.sendMessage(Text.literal("§cBrak Naprawy. Dostałeś efekt Chud!"), true);
                }
                return ActionResult.SUCCESS;
            }

            return ActionResult.PASS;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient && entity instanceof VillagerEntity villager) {
                if (player.getStackInHand(hand).getItem() instanceof SwordItem) {
                    villager.dropStack(new ItemStack(ModItems.RAW_VILLAGER_FEET));
                }
            }
            return ActionResult.PASS;
        });
    }

    public static void scareMobsAway(LivingEntity player) {
        if (player.getWorld().isClient) return;
        Box box = player.getBoundingBox().expand(8.0);
        List<MobEntity> mobs = player.getWorld().getEntitiesByClass(MobEntity.class, box, MobEntity::isAlive);
        for (MobEntity mob : mobs) {
            Vec3d away = mob.getPos().subtract(player.getPos()).normalize().multiply(0.35);
            mob.setVelocity(away.x, mob.getVelocity().y, away.z);
        }
    }
}
