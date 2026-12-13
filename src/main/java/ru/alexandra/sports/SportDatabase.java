package ru.alexandra.sports;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class SportDatabase implements AutoCloseable {
    private static final String NORMALIZED_REGION =
            "CASE WHEN r.name IN ('г. Москва', 'Москва', 'Московская область') " +
            "THEN 'Москва и Московская область' ELSE r.name END";
    private final Connection connection;

    public SportDatabase(String databaseFile) throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Не найден драйвер SQLite JDBC", ex);
        }
        connection = java.sql.DriverManager.getConnection("jdbc:sqlite:" + databaseFile);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
    }

    public void recreateSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP VIEW IF EXISTS sport_object_counts_by_region");
            statement.executeUpdate("DROP TABLE IF EXISTS sport_objects");
            statement.executeUpdate("DROP TABLE IF EXISTS object_types");
            statement.executeUpdate("DROP TABLE IF EXISTS regions");
            statement.executeUpdate("CREATE TABLE regions (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE)");
            statement.executeUpdate("CREATE TABLE object_types (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE)");
            statement.executeUpdate("CREATE TABLE sport_objects (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, source_id INTEGER NOT NULL UNIQUE, name TEXT NOT NULL, " +
                    "region_id INTEGER NOT NULL REFERENCES regions(id), municipality TEXT NOT NULL, " +
                    "object_type_id INTEGER NOT NULL REFERENCES object_types(id), address TEXT NOT NULL, " +
                    "capacity INTEGER NOT NULL CHECK (capacity >= 0))");
            statement.executeUpdate("CREATE INDEX idx_sport_objects_region ON sport_objects(region_id)");
            statement.executeUpdate("CREATE VIEW sport_object_counts_by_region AS " +
                    "SELECT " + NORMALIZED_REGION + " AS region, COUNT(*) AS object_count " +
                    "FROM sport_objects so JOIN regions r ON r.id = so.region_id " +
                    "GROUP BY " + NORMALIZED_REGION);
        }
    }

    public void importObjects(List<SportObject> objects) throws SQLException {
        connection.setAutoCommit(false);
        try (PreparedStatement region = connection.prepareStatement("INSERT OR IGNORE INTO regions(name) VALUES (?)");
             PreparedStatement type = connection.prepareStatement("INSERT OR IGNORE INTO object_types(name) VALUES (?)");
             PreparedStatement insert = connection.prepareStatement("INSERT INTO sport_objects(source_id,name,region_id,municipality,object_type_id,address,capacity) VALUES (?,?,?,?,?,?,?)")) {
            for (SportObject object : objects) {
                region.setString(1, object.getRegion());
                region.executeUpdate();
                type.setString(1, object.getObjectType());
                type.executeUpdate();
                insert.setInt(1, object.getSourceId());
                insert.setString(2, object.getName());
                insert.setInt(3, findId("regions", object.getRegion()));
                insert.setString(4, object.getMunicipality());
                insert.setInt(5, findId("object_types", object.getObjectType()));
                insert.setString(6, object.getAddress());
                insert.setInt(7, object.getCapacity());
                insert.addBatch();
            }
            insert.executeBatch();
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<RegionCount> countsByRegion() throws SQLException {
        List<RegionCount> result = new ArrayList<RegionCount>();
        String sql = "SELECT region, object_count FROM sport_object_counts_by_region ORDER BY region";
        try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) result.add(new RegionCount(rs.getString(1), rs.getInt(2)));
        }
        return result;
    }

    public double averageObjectsPerRegion() throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT AVG(object_count) FROM sport_object_counts_by_region")) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    public List<RegionCount> topRegions(int limit) throws SQLException {
        List<RegionCount> result = new ArrayList<RegionCount>();
        String sql = "SELECT region, object_count FROM sport_object_counts_by_region " +
                "ORDER BY object_count DESC, region LIMIT " + Math.max(0, limit);
        try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) result.add(new RegionCount(rs.getString(1), rs.getInt(2)));
        }
        return result;
    }

    public int countObjects() throws SQLException {
        try (Statement statement = connection.createStatement(); ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM sport_objects")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private int findId(String table, String name) throws SQLException {
        String sql = "SELECT id FROM " + table + " WHERE name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) throw new SQLException("Не найдено значение справочника: " + name);
                return rs.getInt(1);
            }
        }
    }

    @Override
    public void close() throws SQLException { connection.close(); }
}
