package io.github.amileblanc.scabbardsport.item;

import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import io.github.amileblanc.scabbardsport.component.DisplacedItem;
import io.github.amileblanc.scabbardsport.component.ModDataComponents;
import io.github.amileblanc.scabbardsport.component.StoredItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class ScabbardItem extends Item implements TrinketCallback {

    private static final int MAX_WORN = 2;

    private final TagKey<Item> accepted;

    public ScabbardItem(Properties properties, TagKey<Item> accepted) {
        super(properties);
        this.accepted = accepted;
    }

    private boolean accepts(ItemStack stack) {
        return !stack.isEmpty() && stack.is(accepted);
    }

    public boolean canSheathe(ItemStack scabbard, ItemStack held) {
        return scabbard.get(ModDataComponents.STORED_ITEM) == null && accepts(held);
    }

    //Right-click while holding it to equip
    @Override
    public boolean canEquipFromUse(ItemStack stack, LivingEntity entity) {
        return true;
    }

    //No more than MAX_WORN scabbards, whatever their type
    @Override
    public boolean canEquip(ItemStack stack, TrinketSlotAccess target, LivingEntity entity) {
        long others = worn(entity).stream()
                .filter(slot -> !slot.slotType().getId().equals(target.slotType().getId())
                        || slot.index() != target.index())
                .count();
        return others < MAX_WORN;
    }

    //Equipped scabbards: back slots first, then hip
    public static List<TrinketSlotAccess> worn(LivingEntity entity) {
        return TrinketsApi.getAttachment(entity)
                .equipped(stack -> stack.getItem() instanceof ScabbardItem, false)
                .stream()
                .filter(slot -> !slot.cosmetic())
                .sorted(Comparator.comparing((TrinketSlotAccess slot) -> slot.slotType().getId())
                        .thenComparingInt(TrinketSlotAccess::index))
                .toList();
    }

    //Draw the stored item into the given inventory slot (hotbar or offhand)
    public static void draw(ServerPlayer player, ItemStack scabbard, int handSlot) {
        StoredItem stored = scabbard.get(ModDataComponents.STORED_ITEM);
        if (stored == null) {return;}

        Inventory inventory = player.getInventory();
        ItemStack held = inventory.getItem(handSlot);
        ItemStack sword = stored.stack().copy();
        scabbard.remove(ModDataComponents.STORED_ITEM);
        scabbard.remove(ModDataComponents.DISPLACED_ITEM);

        int freeSlot = held.isEmpty() ? -1 : inventory.getFreeSlot();
        if (freeSlot != -1) { //move the held item away and remember it
            scabbard.set(ModDataComponents.DISPLACED_ITEM,
                    new DisplacedItem(handSlot, freeSlot, held.getItem()));
            inventory.setItem(freeSlot, held);
        }

        inventory.setItem(handSlot, sword);

        if (!held.isEmpty() && freeSlot == -1) { //no empty slot: merge or drop
            inventory.placeItemBackInInventory(held, Prediction.SERVER_ONLY);
        }

        playWorldSound(player, SoundEvents.BUNDLE_REMOVE_ONE);
    }

    //Put the item in the given inventory slot into the scabbard
    public static void sheathe(ServerPlayer player, ItemStack scabbard, int handSlot) {
        Inventory inventory = player.getInventory();
        scabbard.set(ModDataComponents.STORED_ITEM, new StoredItem(inventory.getItem(handSlot).copy()));
        inventory.setItem(handSlot, ItemStack.EMPTY);

        playWorldSound(player, SoundEvents.BUNDLE_INSERT);
    }

    public static void restoreDisplacedItem(Inventory inventory, ItemStack scabbard) {
        DisplacedItem displaced = scabbard.get(ModDataComponents.DISPLACED_ITEM);
        if (displaced == null) {return;}

        scabbard.remove(ModDataComponents.DISPLACED_ITEM);
        ItemStack moved = inventory.getItem(displaced.movedToSlot());

        //only if it's still where we left it, and the original slot is free
        if (!moved.is(displaced.item()) || !inventory.getItem(displaced.originalSlot()).isEmpty()) {return;}

        inventory.setItem(displaced.movedToSlot(), ItemStack.EMPTY);
        inventory.setItem(displaced.originalSlot(), moved);
    }

    //Right-clicking with this on another inventory slot
    @Override
    public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction action, Player player) {
        if (self.getCount() != 1 || action != ClickAction.SECONDARY) {return false;}

        StoredItem stored = self.get(ModDataComponents.STORED_ITEM);
        ItemStack target = slot.getItem();

        if (stored == null) {
            if (!accepts(target)) {return false;}

            ItemStack taken = slot.safeTake(1, 1, player);
            if (!taken.isEmpty()) {
                self.set(ModDataComponents.STORED_ITEM, new StoredItem(taken.copy()));
                self.remove(ModDataComponents.DISPLACED_ITEM);
                playClickSound(player, SoundEvents.BUNDLE_INSERT);
            }
            return true;
        }

        if (!target.isEmpty()) {return false;}

        ItemStack remainder = slot.safeInsert(stored.stack().copy());
        if (remainder.isEmpty()) {
            self.remove(ModDataComponents.STORED_ITEM);
        } else {
            self.set(ModDataComponents.STORED_ITEM, new StoredItem(remainder.copy()));
        }
        playClickSound(player, SoundEvents.BUNDLE_REMOVE_ONE);
        return true;
    }

    //Right-clicking with another item on this
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess carried) {
        if (self.getCount() != 1 || other.getCount() != 1 || action != ClickAction.SECONDARY
                || !accepts(other) || self.get(ModDataComponents.STORED_ITEM) != null) {
            return false;
        }

        self.set(ModDataComponents.STORED_ITEM, new StoredItem(other.copy()));
        self.remove(ModDataComponents.DISPLACED_ITEM);
        carried.set(ItemStack.EMPTY);
        playClickSound(player, SoundEvents.BUNDLE_INSERT);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> components, TooltipFlag flag) {
        StoredItem stored = stack.get(ModDataComponents.STORED_ITEM);
        if (stored == null) {return;}

        components.accept(Component.empty());
        components.accept(Component.translatable("tooltip.scabbards.stored_sword").withStyle(ChatFormatting.GOLD));
        for (Component line : stored.stack().getTooltipLines(context, null, flag)) {
            components.accept(Component.literal("  ").append(line));
        }
    }

    private static void playWorldSound(ServerPlayer player, SoundEvent sound) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void playClickSound(Entity entity, SoundEvent sound) {
        entity.playSound(sound, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
    }
}
