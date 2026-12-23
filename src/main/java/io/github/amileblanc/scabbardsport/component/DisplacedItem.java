package io.github.amileblanc.scabbardsport.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

//Saves the item that was moved out of the way when unsheathing
public record DisplacedItem(int originalSlot, int movedToSlot, Item item) {

    public static final Codec<DisplacedItem> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("original_slot").forGetter(DisplacedItem::originalSlot),
            Codec.INT.fieldOf("moved_to_slot").forGetter(DisplacedItem::movedToSlot),
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(DisplacedItem::item)
    ).apply(instance, DisplacedItem::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, DisplacedItem> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DisplacedItem::originalSlot,
            ByteBufCodecs.VAR_INT, DisplacedItem::movedToSlot,
            ByteBufCodecs.registry(Registries.ITEM), DisplacedItem::item,
            DisplacedItem::new
    );
}