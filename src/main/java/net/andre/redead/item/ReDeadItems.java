package net.andre.redead.item;

import net.andre.redead.ReDeadMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ReDeadItems {
    private static final ResourceKey<Item> REDEAD_SPAWN_EGG_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(ReDeadMod.MOD_ID, "redead_spawn_egg")
    );

    public static final Item REDEAD_SPAWN_EGG = Registry.register(
            BuiltInRegistries.ITEM,
            REDEAD_SPAWN_EGG_KEY,
            new SpawnEggItem(new Item.Properties().setId(REDEAD_SPAWN_EGG_KEY).spawnEgg(ReDeadMod.REDEAD))
    );

    private ReDeadItems() {
    }

    public static void initialize() {
        // Loading this class registers the spawn egg.
    }
}
