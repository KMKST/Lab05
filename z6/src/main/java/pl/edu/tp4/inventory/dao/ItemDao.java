package pl.edu.tp4.inventory.dao;

import pl.edu.tp4.inventory.model.Item;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ItemDao {

    private final String jdbcUrl;

    public ItemDao() {
        this("jdbc:sqlite:inventory.db");
    }

    public ItemDao(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    public void initDatabase() throws SQLException {
        String createSql = """
                CREATE TABLE IF NOT EXISTS items (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL CHECK(length(trim(name)) > 0 AND length(name) <= 100),
                    price REAL NOT NULL CHECK(price > 0),
                    quantity INTEGER NOT NULL CHECK(quantity >= 0)
                );
                """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createSql);
            seedIfEmpty(conn);
        }
    }

    private void seedIfEmpty(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM items")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        String insertSql = "INSERT INTO items (name, price, quantity) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            addSample(ps, "Klawiatura mechaniczna", 299.99, 12);
            addSample(ps, "Mysz bezprzewodowa", 149.50, 20);
            addSample(ps, "Monitor 27 cali", 1099.00, 5);
            ps.executeBatch();
        }
    }

    private void addSample(PreparedStatement ps, String name, double price, int qty) throws SQLException {
        ps.setString(1, name);
        ps.setDouble(2, price);
        ps.setInt(3, qty);
        ps.addBatch();
    }

    public List<Item> findAll() throws SQLException {
        String sql = "SELECT id, name, price, quantity FROM items ORDER BY id";
        List<Item> list = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Item(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity")
                ));
            }
        }
        return list;
    }

    public void save(Item item) throws SQLException {
        if (item.getId() == null) {
            String sql = "INSERT INTO items (name, price, quantity) VALUES (?, ?, ?)";
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, item.getName());
                ps.setDouble(2, item.getPrice());
                ps.setInt(3, item.getQuantity());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        item.setId(keys.getInt(1));
                    }
                }
            }
        } else {
            String sql = "UPDATE items SET name = ?, price = ?, quantity = ? WHERE id = ?";
            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, item.getName());
                ps.setDouble(2, item.getPrice());
                ps.setInt(3, item.getQuantity());
                ps.setInt(4, item.getId());
                ps.executeUpdate();
            }
        }
    }

    public void deleteById(int id) throws SQLException {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
