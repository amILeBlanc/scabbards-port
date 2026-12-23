package io.github.amileblanc.scabbardsport.component;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public record StoredItem(ItemStack stack) {

    public static final Codec<StoredItem> CODEC =
            ItemStack.CODEC.xmap(
                    StoredItem::new,
                    StoredItem::stack
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, StoredItem> STREAM_CODEC =
            StreamCodec.composite(
                    ItemStack.STREAM_CODEC,
                    StoredItem::stack,
                    StoredItem::new
            );

    @Override
    public int hashCode() {
        return ItemStack.hashItemAndComponents(stack) * 31 + stack.getCount();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StoredItem other)) return false;
        return ItemStack.matches(stack, other.stack);
    }
}