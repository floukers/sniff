package com.example.feetsniff;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterials;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class ModItems {
    public static final Item VILLAGER_NOSE = register("villager_nose",
        new Item(new FabricItemSettings()));

    public static final Item ULTRA_SNIFFER = register("ultra_sniffer",
        new ArmorItem(ArmorMaterials.LEATHER, ArmorItem.Type.HELMET, new FabricItemSettings().maxCount(1)));

    public static final Item RAW_VILLAGER_FEET = register("raw_villager_feet",
        new Item(new FabricItemSettings()));

    public static final Item COOKED_VILLAGER_FEET = register("cooked_villager_feet",
        new Item(new FabricItemSettings().food(new FoodComponent.Builder()
            .hunger(4)
            .saturationModifier(0.3f)
            .alwaysEdible()
            .build())) {
            @Override
            public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
                if (!world.isClient) {
                    FeetSniffMod.BOOSTED_PLAYERS.put(user.getUuid(), true);
                    if (user instanceof PlayerEntity player) {
                        player.sendMessage(Text.literal("§6Szansa na Naprawę wynosi teraz 50%!"), true);
                    }
                }
                return super.finishUsing(stack, world, user);
            }
        });

    private static Item register(String name, Item item) {
        return Registry.register(Registries.ITEM, new Identifier(FeetSniffMod.MOD_ID, name), item);
    }

    public static void registerModItems() {
    }
}
