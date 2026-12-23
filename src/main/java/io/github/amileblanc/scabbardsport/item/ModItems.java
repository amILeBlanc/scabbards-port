package io.github.amileblanc.scabbardsport.item;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class ModItems {
    // What the weapon holster accepts (data/scabbards/tags/item/tools.json)
    private static final TagKey<Item> TOOLS = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("scabbards", "tools"));

    public static final Item SCABBARD = register("scabbard", ItemTags.SWORDS);
    public static final Item HIP_SCABBARD = register("hip_scabbard", ItemTags.SWORDS);
    public static final Item WEAPON_HOLSTER = register("weapon_holster", TOOLS);

    private static Item register(String name, TagKey<Item> accepted) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("scabbards", name));
        Item item = new ScabbardItem(new Item.Properties().stacksTo(1).setId(key), accepted);
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> {
            output.accept(SCABBARD);
            output.accept(WEAPON_HOLSTER);
            output.accept(HIP_SCABBARD);
        });
    }
}
