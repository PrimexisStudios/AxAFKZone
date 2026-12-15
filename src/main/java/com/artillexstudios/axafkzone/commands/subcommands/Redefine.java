package com.artillexstudios.axafkzone.commands.subcommands;

import com.artillexstudios.axafkzone.selection.Region;
import com.artillexstudios.axafkzone.zones.Zone;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.entity.Player;

import java.util.Collections;

import static com.artillexstudios.axafkzone.AxAFKZone.MESSAGEUTILS;

public enum Redefine {
    INSTANCE;

    public void execute(Player sender, Zone zone, String regionId) {
        if (regionId == null || regionId.isBlank()) {
            MESSAGEUTILS.sendLang(sender, "zone.invalid-region", Collections.singletonMap("%region%", ""));
            return;
        }

        RegionManager regionManager = WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(sender.getWorld()));

        ProtectedRegion wgRegion = regionManager != null ? regionManager.getRegion(regionId) : null;
        if (wgRegion == null) {
            MESSAGEUTILS.sendLang(sender, "zone.region-not-found", Collections.singletonMap("%region%", regionId));
            return;
        }

        zone.setRegion(new Region(regionId, sender.getWorld(), zone));
        MESSAGEUTILS.sendLang(sender, "zone.redefined", Collections.singletonMap("%name%", zone.getName()));
    }
}
