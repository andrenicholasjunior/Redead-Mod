package net.andre.redead;

import net.andre.redead.entity.ReDeadEntity;
import net.andre.redead.item.ReDeadItems;
import net.andre.redead.sound.ReDeadSounds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ReDeadMod implements ModInitializer {
    public static final String MOD_ID = "redead";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<EntityType<?>> REDEAD_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "redead")
    );

    public static final EntityType<ReDeadEntity> REDEAD = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            REDEAD_KEY,
            EntityType.Builder.of(ReDeadEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.9F)
                    .clientTrackingRange(8)
                    .build(REDEAD_KEY)
    );

    @Override
    public void onInitialize() {
        ReDeadSounds.initialize();
        ReDeadItems.initialize();
        FabricDefaultAttributeRegistry.register(REDEAD, ReDeadEntity.createAttributes());
        LOGGER.info("ReDead Java port initialized. Summon it with /summon redead:redead");
    }
}
