package io.github.amileblanc.scabbardsport.component;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class ModDataComponents {
    public static final DataComponentType<StoredItem> STORED_ITEM = register("stored_item",
            DataComponentType.<StoredItem>builder()
                    .persistent(StoredItem.CODEC)
                    .networkSynchronized(StoredItem.STREAM_CODEC)
                    .build());

    public static final DataComponentType<DisplacedItem> DISPLACED_ITEM = register("displaced_item",
            DataComponentType.<DisplacedItem>builder()
                    .persistent(DisplacedItem.CODEC)
                    .networkSynchronized(DisplacedItem.STREAM_CODEC)
                    .build());

    private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                Identifier.fromNamespaceAndPath("scabbards", name), type);
    }

    public static void initialize() {} // calling this loads the class
}