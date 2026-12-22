package net.andre.redead.sound;

import net.andre.redead.ReDeadMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ReDeadSounds {
    public static final SoundEvent MOAN = register("entity.redead.moan");
    public static final SoundEvent SCREAM = register("entity.redead.scream");
    public static final SoundEvent HIT = register("entity.redead.hit");
    public static final SoundEvent DIE = register("entity.redead.die");
    public static final SoundEvent HUMP = register("entity.redead.hump");
    public static final SoundEvent FREEZE = register("entity.redead.freeze");

    private ReDeadSounds() {
    }

    private static SoundEvent register(String path) {
        Identifier id = Identifier.fromNamespaceAndPath(ReDeadMod.MOD_ID, path);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    public static void initialize() {
        // Loading this class registers the sound events.
    }
}
