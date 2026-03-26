package ru.samanas.university;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseService {

    private static final int OPERATION_DEPOSIT = 1;
    private static final int OPERATION_WITHDRAW = 2;

    // Загружаем настройки из файла
    private static final String URL = ConfigLoader.getDbUrl();
    private static final String USER = ConfigLoader.getDbUser();
    private static final String PASSWORD = ConfigLoader.getDbPassword();

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public double getBalance(int userId) {
        String sql = "SELECT balance FROM users WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("balance");
            } else {
                throw new RuntimeException("User not found");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void putMoney(int userId, double amount) {
        if (amount <= 0) {
            throw new RuntimeException("Amount must be positive");
        }

        String updateSql = "UPDATE users SET balance = balance + ? WHERE id = ?";
        String insertSql = "INSERT INTO operations (user_id, operation_type, amount) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setDouble(1, amount);
                updateStmt.setInt(2, userId);
                int updatedRows = updateStmt.executeUpdate();

                if (updatedRows == 0) {
                    throw new RuntimeException("User not found");
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, OPERATION_DEPOSIT);
                insertStmt.setDouble(3, amount);
                insertStmt.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }
            throw new RuntimeException(e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    public void takeMoney(int userId, double amount) {
        if (amount <= 0) {
            throw new RuntimeException("Amount must be positive");
        }

        double currentBalance = getBalance(userId);
        if (currentBalance < amount) {
            throw new RuntimeException("Insufficient funds");
        }

        String updateSql = "UPDATE users SET balance = balance - ? WHERE id = ?";
        String insertSql = "INSERT INTO operations (user_id, operation_type, amount) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setDouble(1, amount);
                updateStmt.setInt(2, userId);
                int updatedRows = updateStmt.executeUpdate();

                if (updatedRows == 0) {
                    throw new RuntimeException("User not found");
                }
            }

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, OPERATION_WITHDRAW);
                insertStmt.setDouble(3, amount);
                insertStmt.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }
            throw new RuntimeException(e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    public List<Operation> getOperationList(int userId, LocalDateTime startDate, LocalDateTime endDate) {
        List<Operation> operations = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT id, user_id, operation_type, amount, created_at FROM operations WHERE user_id = ?"
        );

        if (startDate != null) {
            sql.append(" AND created_at >= ?");
        }
        if (endDate != null) {
            sql.append(" AND created_at <= ?");
        }

        sql.append(" ORDER BY created_at DESC");

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            stmt.setInt(paramIndex++, userId);

            if (startDate != null) {
                stmt.setTimestamp(paramIndex++, Timestamp.valueOf(startDate));
            }
            if (endDate != null) {
                stmt.setTimestamp(paramIndex++, Timestamp.valueOf(endDate));
            }

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Operation op = new Operation();
                op.setId(rs.getInt("id"));
                op.setUserId(rs.getInt("user_id"));
                op.setOperationType(rs.getInt("operation_type"));
                op.setAmount(rs.getDouble("amount"));
                op.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                operations.add(op);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return operations;
    }
}