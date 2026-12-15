package com.artillexstudios.axafkzone.selection;

import com.artillexstudios.axafkzone.zones.Zone;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Esta clase ahora funciona como un puente entre las {@Zone} y las regiones de WorldGuard.
 * Esto permite que el plugin funcione con WorldGuard y sus regiones, así como con las zonas
 * definidas por el plugin.
 */
public class Region {
    private final static WorldGuard wg = WorldGuard.getInstance();

    private final String regionId;
    private World world;
    private final Zone zone;
    private Location center;

    private ProtectedRegion wgRegion;

    public Region(@NotNull String regionId, @NotNull World world, @NotNull Zone zone) {
        this.regionId = regionId;
        this.world = world;
        this.zone = zone;

        recalculateCenter();
        resolveWGRegion();
    }

    public void recalculateCenter() {
        if(world == null) return;

        Optional<ProtectedRegion> wgRegionOpt = retrieveWGRegion();
        if(wgRegionOpt.isEmpty()) {
            Bukkit.getLogger().warning("Cannot recalculate center: Region with ID " + regionId + " not found in WorldGuard for world " + world.getName());
            return;
        }

        ProtectedRegion wgRegion = wgRegionOpt.get();
        int centerX = (wgRegion.getMinimumPoint().x() + wgRegion.getMaximumPoint().x()) / 2;
        int centerY = (wgRegion.getMinimumPoint().y() + wgRegion.getMaximumPoint().y()) / 2;
        int centerZ = (wgRegion.getMinimumPoint().z() + wgRegion.getMaximumPoint().z()) / 2;

        this.center = new Location(world, centerX, centerY, centerZ);
    }

    public Optional<ProtectedRegion> retrieveWGRegion() {
        if(world == null) return Optional.empty();

        com.sk89q.worldedit.world.World wgWorld = BukkitAdapter.adapt(world);
        RegionManager regionManager = wg.getPlatform().getRegionContainer()
                .get(wgWorld);

        if(regionManager == null) return Optional.empty();

        ProtectedRegion region = regionManager.getRegion(regionId);

        if(region == null) {
            Bukkit.getLogger().warning("Region with ID " + regionId + " not found in WorldGuard for world " + world.getName());
        }

        return Optional.ofNullable(region);
    }

    public Set<Player> getPlayersInZone() {
        if(world == null) return new HashSet<>();

        Set<Player> playersInZone = new HashSet<>();
        String permission = zone.getSettings().getString("permission");
        for (Player player : Bukkit.getOnlinePlayers()) {
            if(!player.getWorld().equals(world)) continue;
            if(player.isDead()) continue;
            if (!permission.isBlank() && !player.hasPermission(permission)) continue;

            final Location playerLoc = player.getLocation();

            if(contains(playerLoc)) {
                playersInZone.add(player);
            }
        }

        return playersInZone;
    }

    public boolean contains(@NotNull Location loc) {
        if (world == null || loc.getWorld() == null || !loc.getWorld().equals(world)) {
            return false;
        }

        ProtectedRegion wgRegion = this.wgRegion;

        if (wgRegion == null) {
            return false;
        }

        return wgRegion.contains(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
    }

    private void resolveWGRegion() {
        if(world == null) return;

        Optional<ProtectedRegion> wgRegionOpt = retrieveWGRegion();
        if(wgRegionOpt.isEmpty()) {
            Bukkit.getLogger().warning("Cannot resolve WGRegion: Region with ID " + regionId + " not found in WorldGuard for world " + world.getName());
            return;
        }

        this.wgRegion = wgRegionOpt.get();
    }

    public void refreshRegion(){
        resolveWGRegion();
        recalculateCenter();
    }

    public String getRegionId(){
        return regionId;
    }

    public long getCenterX() {
        return center.getBlockX();
    }

    public long getCenterY() {
        return center.getBlockY();
    }

    public long getCenterZ() {
        return center.getBlockZ();
    }

    @NotNull
    public Location getCenter() {
        if(center == null) {
            recalculateCenter();
        }

        return center;
    }

    @Nullable
    public World getWorld() {
        return world;
    }

    public void setWorld(World world) {
        this.world = world;
    }
}
