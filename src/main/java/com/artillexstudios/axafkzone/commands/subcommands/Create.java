package com.artillexstudios.axafkzone.commands.subcommands;

import com.artillexstudios.axafkzone.utils.FileUtils;
import com.artillexstudios.axafkzone.zones.Zone;
import com.artillexstudios.axafkzone.zones.ZoneManager;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.entity.Player;

import java.util.Collections;

import static com.artillexstudios.axafkzone.AxAFKZone.MESSAGEUTILS;

public enum Create {
    INSTANCE;

    public void execute(Player sender, String name, String regionId) {
        Zone zone = ZoneManager.getZoneByName(name);
        if (zone != null) {
            MESSAGEUTILS.sendLang(sender, "zone.already-exists", Collections.singletonMap("%name%", name));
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

        FileUtils.create(name, sender.getWorld(), regionId);
        MESSAGEUTILS.sendLang(sender, "zone.created", Collections.singletonMap("%name%", name));
    }
}
