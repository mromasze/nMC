package pl.mromasze.prism.trade.server.database;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import pl.mromasze.prism.trade.server.AuthPlugin;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

public class DatabaseManager {

    private final AuthPlugin plugin;
    private Connection connection;
    private final String jdbcUrl;

    public DatabaseManager(AuthPlugin plugin) {
        this.plugin = plugin;
        File dbFile = new File(plugin.getDataFolder(), "database.db");
        this.jdbcUrl = "jdbc:sqlite:" + dbFile.getAbsolutePath();
    }

    public void init() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC Driver not found", e);
        }

        this.connection = DriverManager.getConnection(jdbcUrl);
        
        try (Statement statement = connection.createStatement()) {
            statement.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "uuid VARCHAR(36) PRIMARY KEY, " +
                    "username VARCHAR(16) NOT NULL, " +
                    "password_hash VARCHAR(255) NOT NULL, " +
                    "ip VARCHAR(45) NOT NULL, " +
                    "reg_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            statement.execute("CREATE TABLE IF NOT EXISTS homes (" +
                    "uuid VARCHAR(36) NOT NULL, " +
                    "name VARCHAR(32) NOT NULL, " +
                    "world VARCHAR(64) NOT NULL, " +
                    "x DOUBLE NOT NULL, " +
                    "y DOUBLE NOT NULL, " +
                    "z DOUBLE NOT NULL, " +
                    "yaw FLOAT NOT NULL, " +
                    "pitch FLOAT NOT NULL, " +
                    "PRIMARY KEY (uuid, name))");

            statement.execute("CREATE TABLE IF NOT EXISTS chest_access (" +
                    "world VARCHAR(64) NOT NULL, " +
                    "x INT NOT NULL, " +
                    "y INT NOT NULL, " +
                    "z INT NOT NULL, " +
                    "player_uuid VARCHAR(36) NOT NULL, " +
                    "PRIMARY KEY (world, x, y, z, player_uuid))");
        }
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                plugin.getLogger().log(Level.SEVERE, "Error closing database connection", e);
            }
        }
    }
    
    private void checkConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
             this.connection = DriverManager.getConnection(jdbcUrl);
        }
    }

    // --- Helpers ---

    public UUID getUUID(String username) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement("SELECT uuid FROM users WHERE LOWER(username) = LOWER(?)")) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return UUID.fromString(rs.getString("uuid"));
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error getting UUID", e);
        }
        return null;
    }
    
    public String getUsername(UUID uuid) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement("SELECT username FROM users WHERE uuid = ?")) {
                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("username");
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error getting username", e);
        }
        return null;
    }

    // --- Auth ---

    public boolean isRegistered(UUID uuid) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement("SELECT 1 FROM users WHERE uuid = ?")) {
                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error checking registration status", e);
            return false;
        }
    }

    public void registerUser(UUID uuid, String username, String password, String ip) {
        try {
            checkConnection();
            String hash = BCrypt.withDefaults().hashToString(12, password.toCharArray());
            try (PreparedStatement ps = connection.prepareStatement("INSERT INTO users (uuid, username, password_hash, ip) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, uuid.toString());
                ps.setString(2, username);
                ps.setString(3, hash);
                ps.setString(4, ip);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error registering user", e);
        }
    }

    public boolean checkPassword(UUID uuid, String password) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement("SELECT password_hash FROM users WHERE uuid = ?")) {
                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String storedHash = rs.getString("password_hash");
                        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), storedHash);
                        return result.verified;
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error checking password", e);
        }
        return false;
    }

    // --- Chest Protection ---

    public void addChestOwner(Location loc, UUID uuid) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT OR IGNORE INTO chest_access (world, x, y, z, player_uuid) VALUES (?, ?, ?, ?, ?)")) {
                ps.setString(1, loc.getWorld().getName());
                ps.setInt(2, loc.getBlockX());
                ps.setInt(3, loc.getBlockY());
                ps.setInt(4, loc.getBlockZ());
                ps.setString(5, uuid.toString());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error adding chest owner", e);
        }
    }

    public void removeChestOwner(Location loc, UUID uuid) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM chest_access WHERE world = ? AND x = ? AND y = ? AND z = ? AND player_uuid = ?")) {
                ps.setString(1, loc.getWorld().getName());
                ps.setInt(2, loc.getBlockX());
                ps.setInt(3, loc.getBlockY());
                ps.setInt(4, loc.getBlockZ());
                ps.setString(5, uuid.toString());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error removing chest owner", e);
        }
    }

    public void deleteChestProtection(Location loc) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM chest_access WHERE world = ? AND x = ? AND y = ? AND z = ?")) {
                ps.setString(1, loc.getWorld().getName());
                ps.setInt(2, loc.getBlockX());
                ps.setInt(3, loc.getBlockY());
                ps.setInt(4, loc.getBlockZ());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error deleting chest protection", e);
        }
    }

    public List<UUID> getChestOwners(Location loc) {
        List<UUID> owners = new ArrayList<>();
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT player_uuid FROM chest_access WHERE world = ? AND x = ? AND y = ? AND z = ?")) {
                ps.setString(1, loc.getWorld().getName());
                ps.setInt(2, loc.getBlockX());
                ps.setInt(3, loc.getBlockY());
                ps.setInt(4, loc.getBlockZ());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        owners.add(UUID.fromString(rs.getString("player_uuid")));
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error getting chest owners", e);
        }
        return owners;
    }

    // --- Homes ---

    public void setHome(UUID uuid, String name, Location loc) {
        try {
            checkConnection();
            // Upsert equivalent for SQLite can be REPLACE INTO or INSERT OR REPLACE
            try (PreparedStatement ps = connection.prepareStatement(
                    "INSERT OR REPLACE INTO homes (uuid, name, world, x, y, z, yaw, pitch) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, uuid.toString());
                ps.setString(2, name);
                ps.setString(3, loc.getWorld().getName());
                ps.setDouble(4, loc.getX());
                ps.setDouble(5, loc.getY());
                ps.setDouble(6, loc.getZ());
                ps.setFloat(7, loc.getYaw());
                ps.setFloat(8, loc.getPitch());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error setting home", e);
        }
    }

    public Location getHome(UUID uuid, String name) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement("SELECT world, x, y, z, yaw, pitch FROM homes WHERE uuid = ? AND name = ?")) {
                ps.setString(1, uuid.toString());
                ps.setString(2, name);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String worldName = rs.getString("world");
                        World world = Bukkit.getWorld(worldName);
                        if (world == null) return null; // World not loaded/exists
                        return new Location(world, rs.getDouble("x"), rs.getDouble("y"), rs.getDouble("z"), rs.getFloat("yaw"), rs.getFloat("pitch"));
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error getting home", e);
        }
        return null;
    }

    public int getHomeCount(UUID uuid) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM homes WHERE uuid = ?")) {
                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error getting home count", e);
        }
        return 0;
    }
    
    public List<String> getHomeNames(UUID uuid) {
        List<String> names = new ArrayList<>();
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement("SELECT name FROM homes WHERE uuid = ?")) {
                ps.setString(1, uuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        names.add(rs.getString("name"));
                    }
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error getting home names", e);
        }
        return names;
    }

    public boolean deleteHome(UUID uuid, String name) {
        try {
            checkConnection();
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM homes WHERE uuid = ? AND name = ?")) {
                ps.setString(1, uuid.toString());
                ps.setString(2, name);
                int rows = ps.executeUpdate();
                return rows > 0;
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.SEVERE, "Error deleting home", e);
        }
        return false;
    }
}