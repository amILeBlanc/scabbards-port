package io.github.amileblanc.scabbardsport.network;

import eu.pb4.trinkets.api.TrinketSlotAccess;
import io.github.amileblanc.scabbardsport.component.DisplacedItem;
import io.github.amileblanc.scabbardsport.component.ModDataComponents;
import io.github.amileblanc.scabbardsport.item.ScabbardItem;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ModNetworking {
    public static void initialize() {
        PayloadTypeRegistry.serverboundPlay().register(ScabbardKeyPayload.TYPE, ScabbardKeyPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ScabbardKeyPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (player.isSpectator()) {return;}

            useScabbards(player);
        });
    }

    //Sheathe whatever can be sheathed; if nothing can, draw. The offhand is only used with two scabbards.
    private static void useScabbards(ServerPlayer player) {
        List<ItemStack> worn = ScabbardItem.worn(player).stream().map(TrinketSlotAccess::get).toList();
        if (worn.isEmpty()) {return;}

        Inventory inventory = player.getInventory();
        int mainSlot = inventory.getSelectedSlot();
        int offSlot = Inventory.SLOT_OFFHAND;
        boolean dual = worn.size() >= 2;

        if (sheathe(player, worn, mainSlot, offSlot, dual)) {return;}

        List<ItemStack> full = worn.stream()
                .filter(stack -> stack.has(ModDataComponents.STORED_ITEM))
                .toList();
        if (!full.isEmpty()) {ScabbardItem.draw(player, full.get(0), mainSlot);}
        if (dual && full.size() > 1) {ScabbardItem.draw(player, full.get(1), offSlot);}
    }

    //Picks the pairing of hands and empty scabbards that sheathes the most items
    private static boolean sheathe(ServerPlayer player, List<ItemStack> worn, int mainSlot, int offSlot, boolean dual) {
        Inventory inventory = player.getInventory();
        ItemStack main = inventory.getItem(mainSlot);
        ItemStack off = inventory.getItem(offSlot);

        //null means "leave this hand alone"
        List<ItemStack> options = new ArrayList<>(worn);
        options.add(null);

        ItemStack forMain = null;
        ItemStack forOff = null;
        int best = 0;

        for (ItemStack a : options) {
            for (ItemStack b : options) {
                if (a != null && a == b) {continue;}
                if (a != null && !canSheathe(a, main)) {continue;}
                if (b != null && (!dual || !canSheathe(b, off))) {continue;}

                int score = score(a, false) + score(b, true);
                if (score > best) {
                    best = score;
                    forMain = a;
                    forOff = b;
                }
            }
        }

        if (best == 0) {return false;}

        if (forMain != null) {ScabbardItem.sheathe(player, forMain, mainSlot);}
        if (forOff != null) {ScabbardItem.sheathe(player, forOff, offSlot);}

        //bring moved items back only once both hands are free
        if (forMain != null) {ScabbardItem.restoreDisplacedItem(inventory, forMain);}
        if (forOff != null) {ScabbardItem.restoreDisplacedItem(inventory, forOff);}
        return true;
    }

    private static boolean canSheathe(ItemStack scabbard, ItemStack held) {
        return ((ScabbardItem) scabbard.getItem()).canSheathe(scabbard, held);
    }

    //Sheathing matters most; then putting a sword back where it was drawn from
    private static int score(ItemStack scabbard, boolean offhand) {
        if (scabbard == null) {return 0;}

        DisplacedItem displaced = scabbard.get(ModDataComponents.DISPLACED_ITEM);
        if (displaced == null) {return 11;}

        return (displaced.originalSlot() == Inventory.SLOT_OFFHAND) == offhand ? 12 : 10;
    }
}
