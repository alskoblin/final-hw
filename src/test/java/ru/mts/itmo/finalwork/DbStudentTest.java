package ru.mts.itmo.finalwork;
import java.sql.SQLException;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@Tag("assignment")
class DbStudentTest {
    @Test @Tag("db") @DisplayName("DB01: Создайте заказ и проверьте его через прямой SELECT: owner/title/quantity/total_rub/status.")
    void DB01_savedOrderHasExpectedColumns() throws Exception {
        try (var t = new TestSupport()) {
            var created = t.request("POST", "/api/orders", "alice", """
                    {"title":" Книга ","quantity":3}
                    """);
            assertEquals(201, created.statusCode());
            var order = App.JSON.readTree(created.body());
            try (var db = t.app.database().connection();
                 var query = db.prepareStatement("SELECT owner,title,quantity,total_rub,status FROM orders WHERE id=?")) {
                query.setString(1, order.required("id").textValue());
                try (var row = query.executeQuery()) {
                    assertTrue(row.next());
                    assertEquals("alice", row.getString("owner"));
                    assertEquals("Книга", row.getString("title"));
                    assertEquals(3, row.getInt("quantity"));
                    assertEquals(2700, row.getInt("total_rub"));
                    assertEquals("NEW", row.getString("status"));
                }
            }
        }
    }

    @Test @Tag("db") @DisplayName("DB02: Через прямой INSERT попытайтесь записать quantity=0: SQLState 23513. Проверьте отсутствие строки.")
    void DB02_databaseRejectsInvalidQuantity() throws Exception {
        try (var t = new TestSupport()) {
            try (var db = t.app.database().connection();
                 var insert = db.prepareStatement("""
                         INSERT INTO orders(id,owner,title,quantity,total_rub,status)
                         VALUES (?, 'alice', 'Книга', 0, 1000, 'NEW')
                         """);
                 var count = db.prepareStatement("SELECT COUNT(*) FROM orders")) {
                insert.setString(1, java.util.UUID.randomUUID().toString());
                assertEquals("23513", assertThrows(SQLException.class, insert::executeUpdate).getSQLState());
                try (var row = count.executeQuery()) {
                    assertTrue(row.next());
                    assertEquals(0, row.getInt(1));
                }
            }
        }
    }

}
