package net.andre.redead.client;

import com.geckolib.renderer.GeoEntityRenderer;
import net.andre.redead.ReDeadMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class ReDeadClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(
                ReDeadMod.REDEAD,
                context -> new GeoEntityRenderer<>(context, ReDeadMod.REDEAD)
        );
    }
}
