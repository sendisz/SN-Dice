package me.sendisz.sndice.managers.region;

import me.sendisz.sndice.SNDice;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class RegionManager {

    private static boolean regionEnabled;
    private static Location pos1;
    private static Location pos2;

    public static void loadFromConfig() {
        var cfg = SNDice.getPlugin().getConfig();

        regionEnabled = cfg.getBoolean("options.region.enabled", false);

        if (!regionEnabled) return;

        try {
            String[] p1 = cfg.getString("options.region.pos1").split(";");
            String[] p2 = cfg.getString("options.region.pos2").split(";");

            World world = Bukkit.getWorld(p1[0]);
            if (world == null) throw new IllegalArgumentException("Invalid world name in region config.");

            pos1 = new Location(world,
                    Double.parseDouble(p1[1]),
                    Double.parseDouble(p1[2]),
                    Double.parseDouble(p1[3])
            );
            pos2 = new Location(world,
                    Double.parseDouble(p2[1]),
                    Double.parseDouble(p2[2]),
                    Double.parseDouble(p2[3])
            );
        } catch (Exception e) {
            SNDice.getPlugin().getLogger().warning("Failed to load region bounds: " + e.getMessage());
            regionEnabled = false;
        }
    }

    public static boolean isInsideRegion(Player player) {
        if (!regionEnabled || pos1 == null || pos2 == null) return true;

        Location loc = player.getLocation();
        if (!loc.getWorld().equals(pos1.getWorld())) return false;

        double xMin = Math.min(pos1.getX(), pos2.getX());
        double yMin = Math.min(pos1.getY(), pos2.getY());
        double zMin = Math.min(pos1.getZ(), pos2.getZ());

        double xMax = Math.max(pos1.getX(), pos2.getX());
        double yMax = Math.max(pos1.getY(), pos2.getY());
        double zMax = Math.max(pos1.getZ(), pos2.getZ());

        return loc.getX() >= xMin && loc.getX() <= xMax &&
                loc.getY() >= yMin && loc.getY() <= yMax &&
                loc.getZ() >= zMin && loc.getZ() <= zMax;
    }

    public static boolean isRegionEnabled() {
        return regionEnabled;
    }
}
