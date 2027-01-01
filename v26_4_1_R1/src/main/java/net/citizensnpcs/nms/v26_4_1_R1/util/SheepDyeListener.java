package net.citizensnpcs.nms.v26_4_1_R1.util;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.SheepDyeWoolEvent;
import org.bukkit.plugin.Plugin;

import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.npc.ai.NPCHolder;
import net.citizensnpcs.trait.WoolColor;

final class SheepDyeListener implements Listener {
    @EventHandler
    public void onSheepDye(SheepDyeWoolEvent event) {
        if (event.getEntity() instanceof NPCHolder holder) {
            NPC npc = holder.getNPC();
            if (npc != null && npc.hasTrait(WoolColor.class))
                event.setCancelled(true);
        }
    }

    static boolean registerIfNeeded() {
        // Paper shares the inherited EntityDyeEvent handler list. Spigot registers the trait itself.
        try {
            if (SheepDyeWoolEvent.class.getMethod("getHandlerList").getDeclaringClass() == SheepDyeWoolEvent.class)
                return false;
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
        Plugin plugin = CitizensAPI.getPlugin();
        for (var listener : SheepDyeWoolEvent.getHandlerList().getRegisteredListeners()) {
            if (listener.getPlugin() == plugin && listener.getListener() instanceof SheepDyeListener)
                return true;
        }
        Bukkit.getPluginManager().registerEvents(new SheepDyeListener(), plugin);
        return true;
    }
}
