package ru.samanas.university;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DatabaseServiceTest {

    private DatabaseService databaseService;

    @BeforeEach
    void setUp() {
        databaseService = new DatabaseService();

        // Очищаем и подготавливаем тестовые данные
        try (var conn = databaseService.getConnection();
             var stmt = conn.createStatement()) {

            // Удаляем тестовые операции
            stmt.execute("DELETE FROM operations WHERE user_id = 1");
            // Сбрасываем баланс
            stmt.execute("UPDATE users SET balance = 100.00 WHERE id = 1");

            // Если пользователя нет, создаём
            int updated = stmt.executeUpdate("UPDATE users SET balance = 100.00 WHERE id = 1");
            if (updated == 0) {
                stmt.execute("INSERT INTO users (id, balance) VALUES (1, 100.00)");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @AfterEach
    void tearDown() {
        // Очищаем тестовые данные после каждого теста
        try (var conn = databaseService.getConnection();
             var stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM operations WHERE user_id = 1");
            stmt.execute("UPDATE users SET balance = 100.00 WHERE id = 1");
        } catch (Exception e) {
            // Игнорируем
        }
    }

    @Test
    void testGetBalance() {
        double balance = databaseService.getBalance(1);
        assertEquals(100.00, balance, 0.01);
    }

    @Test
    void testPutMoney() {
        databaseService.putMoney(1, 50.00);
        double balance = databaseService.getBalance(1);
        assertEquals(150.00, balance, 0.01);
    }

    @Test
    void testTakeMoney() {
        databaseService.takeMoney(1, 30.00);
        double balance = databaseService.getBalance(1);
        assertEquals(70.00, balance, 0.01);
    }

    @Test
    void testTakeMoneyInsufficientFunds() {
        Exception exception = assertThrows(RuntimeException.class, () -> {
            databaseService.takeMoney(1, 200.00);
        });
        assertTrue(exception.getMessage().contains("Insufficient") ||
                exception.getMessage().contains("funds"));
    }

    @Test
    void testGetOperationList() {
        databaseService.putMoney(1, 50.00);
        databaseService.takeMoney(1, 20.00);

        var operations = databaseService.getOperationList(1, null, null);
        assertEquals(2, operations.size());

        boolean hasDeposit = operations.stream().anyMatch(o -> o.getOperationType() == 1);
        boolean hasWithdraw = operations.stream().anyMatch(o -> o.getOperationType() == 2);
        assertTrue(hasDeposit);
        assertTrue(hasWithdraw);
    }
}