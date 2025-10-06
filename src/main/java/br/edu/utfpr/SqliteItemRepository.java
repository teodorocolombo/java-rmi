package br.edu.utfpr;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class SqliteItemRepository extends UnicastRemoteObject implements ItemRepository {

    private static final String DB_URL = "jdbc:sqlite:database.sqlite3";

    private static final String INIT_DB_SQL = """
            CREATE TABLE IF NOT EXISTS items
             (
                id             TEXT PRIMARY KEY,
                name           TEXT NOT NULL,
                proteins       REAL,
                carbohydrates  REAL,
                total_calories REAL,
                total_fats     REAL
             );
            """;

    private static final String INSERT_SQL = """
            INSERT OR REPLACE INTO
            items (id, name, proteins, carbohydrates, total_calories, total_fats)
            VALUES(?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_SQL = """
            SELECT *
            FROM items
            WHERE id = ?
            """;

    private static final String UPDATE_SQL = """
            UPDATE items
            SET name = ?, proteins = ?, carbohydrates = ?, total_calories = ?, total_fats = ?
            WHERE id = ?
            """;

    private static final String DELETE_SQL = """
            DELETE
            FROM items
            WHERE id = ?
            """;

    public SqliteItemRepository() throws RemoteException {
        super();
        initializeDatabase();
    }

    public void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
                Statement stmt = conn.createStatement()) {
            stmt.execute(INIT_DB_SQL);
            System.out.println("DB: Database and table initialized successfully.");
        } catch (SQLException e) {
            System.err.println("DB Error (Initialization): " + e.getMessage());
        }
    }

    @Override
    public void insert(Item item) throws RemoteException {
        try (Connection conn = DriverManager.getConnection(DB_URL);
                PreparedStatement pstmt = conn.prepareStatement(INSERT_SQL)) {
            pstmt.setString(1, item.id());
            pstmt.setString(2, item.name());
            pstmt.setFloat(3, item.proteins());
            pstmt.setFloat(4, item.carbohydrates());
            pstmt.setFloat(5, item.totalCalories());
            pstmt.setFloat(6, item.totalFats());
            pstmt.executeUpdate();
            System.out.printf("DB: Successfully inserted/replaced item with id: %s%n", item.id());
        } catch (SQLException e) {
            System.err.println("DB Error (Insert): " + e.getMessage());
        }
    }

    @Override
    public Item read(String id) throws RemoteException {

        try (Connection conn = DriverManager.getConnection(DB_URL);
                PreparedStatement pstmt = conn.prepareStatement(SELECT_SQL)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Item item = new Item(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getFloat("total_calories"),
                        rs.getFloat("carbohydrates"),
                        rs.getFloat("proteins"),
                        rs.getFloat("total_fats"));
                return item;
            }
        } catch (SQLException e) {
            System.err.println("DB Error (Read): " + e.getMessage());
        }
        return null;
    }

    @Override
    public int update(Item item) throws RemoteException {
        try (Connection conn = DriverManager.getConnection(DB_URL);
                PreparedStatement pstmt = conn.prepareStatement(UPDATE_SQL)) {
            pstmt.setString(1, item.name());
            pstmt.setFloat(2, item.proteins());
            pstmt.setFloat(3, item.carbohydrates());
            pstmt.setFloat(4, item.totalCalories());
            pstmt.setFloat(5, item.totalFats());
            pstmt.setString(6, item.id());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.printf("DB: Successfully updated item id: %s%n", item.id());
                return 200;
            } else {
                System.out.printf("DB Warning: Update did not affect any rows for item id: %s%n", item.id());
                return 404;
            }
        } catch (SQLException e) {
            System.err.println("DB Error (Update): " + e.getMessage());
            return 500;
        }
    }

    @Override
    public Item delete(String id) throws RemoteException {
        Item item = read(id);
        try (Connection conn = DriverManager.getConnection(DB_URL);
                PreparedStatement pstmt = conn.prepareStatement(DELETE_SQL)) {
            pstmt.setString(1, id);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.printf("DB: Successfully deleted item with id: %s%n", id);
                return item;
            } else {
                System.out.printf("DB Warning: Delete did not affect any rows for item id: %s%n", id);
                return null;
            }
        } catch (SQLException e) {
            System.err.println("DB Error (Delete): " + e.getMessage());
            return null;
        }
    }
}
