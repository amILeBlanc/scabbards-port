package io.github.amileblanc.scabbardsport;

import com.mojang.blaze3d.platform.InputConstants;
import eu.pb4.trinkets.api.client.TrinketRendererRegistry;
import io.github.amileblanc.scabbardsport.client.ScabbardRenderer;
import io.github.amileblanc.scabbardsport.client.SheathedItemRenderer;
import io.github.amileblanc.scabbardsport.item.ModItems;
import io.github.amileblanc.scabbardsport.network.ScabbardKeyPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.special.SpecialModelRenderers;
import net.minecraft.resources.Identifier;

public class ScabbardsPortClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SpecialModelRenderers.ID_MAPPER.put(Identifier.fromNamespaceAndPath("scabbards", "sheathed_item"),
                SheathedItemRenderer.Unbaked.MAP_CODEC);

        TrinketRendererRegistry.registerRenderer(ModItems.SCABBARD,
                new ScabbardRenderer(ScabbardRenderer.Style.BACK_SWORD));
        TrinketRendererRegistry.registerRenderer(ModItems.WEAPON_HOLSTER,
                new ScabbardRenderer(ScabbardRenderer.Style.BACK_HOLSTER));
        TrinketRendererRegistry.registerRenderer(ModItems.HIP_SCABBARD,
                new ScabbardRenderer(ScabbardRenderer.Style.HIP));

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("scabbards", "scabbards"));

        KeyMapping key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.scabbards.scabbard_key", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                ClientPlayNetworking.send(ScabbardKeyPayload.INSTANCE);
            }
        });
    }
}
