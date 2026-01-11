package pl.mromasze.prism.trade.server.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import java.lang.management.OperatingSystemMXBean;
import java.text.DecimalFormat;

public class ServerStatusCommand implements CommandExecutor {

    private final DecimalFormat df = new DecimalFormat("0.00");

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long allocatedMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = allocatedMemory - freeMemory;

        double usedMemMb = usedMemory / 1048576.0;
        double maxMemMb = maxMemory / 1048576.0;
        double memPercent = (double) usedMemory / maxMemory * 100;

        // CPU Usage
        OperatingSystemMXBean osBean = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
        // Note: getSystemLoadAverage is often available, but process load requires com.sun... which we try to avoid if possible or cast.
        // For standard MXBean, getSystemLoadAverage returns load for last minute. 
        // For actual CPU % we typically need com.sun.management.OperatingSystemMXBean.
        
        double cpuLoad = -1;
        try {
             if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                 cpuLoad = ((com.sun.management.OperatingSystemMXBean) osBean).getCpuLoad() * 100;
             } else {
                 cpuLoad = osBean.getSystemLoadAverage(); // Fallback
             }
        } catch (Exception e) {
            // Ignore
        }

        sender.sendMessage(Component.text("----- Server Status -----", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("RAM Usage: ", NamedTextColor.GRAY)
                .append(Component.text(df.format(usedMemMb) + "MB / " + df.format(maxMemMb) + "MB (" + df.format(memPercent) + "%)", 
                        getPingColor(memPercent))));
        
        if (cpuLoad >= 0) {
            sender.sendMessage(Component.text("CPU Load: ", NamedTextColor.GRAY)
                    .append(Component.text(df.format(cpuLoad) + "%", getPingColor(cpuLoad))));
        } else {
            sender.sendMessage(Component.text("CPU Load: ", NamedTextColor.GRAY)
                    .append(Component.text("N/A", NamedTextColor.RED)));
        }
        
        return true;
    }

    private NamedTextColor getPingColor(double val) {
        if (val < 50) return NamedTextColor.GREEN;
        if (val < 80) return NamedTextColor.YELLOW;
        return NamedTextColor.RED;
    }
}
